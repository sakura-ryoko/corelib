/*
 * This file is part of the CoreLib project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026  Sakura Ryoko and contributors
 *
 * CoreLib is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * CoreLib is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with CoreLib.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.sakuraryoko.corelib.impl.mixin.network.s2c;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import com.sakuraryoko.corelib.impl.network.PayloadManager;

@Mixin(ClientboundCustomPayloadPacket.class)
public class MixinClientboundCustomPayloadPacket_customPayload
{
	@ModifyArgs(method = "<clinit>",
	            at = @At(value = "INVOKE",
	                        target = "Lnet/minecraft/util/Util;make(Ljava/lang/Object;Ljava/util/function/Consumer;)Ljava/lang/Object;"
	               )
	)
	@SuppressWarnings("unchecked")
	private static <T extends CustomPacketPayload.TypeAndCodec<B, P>, B extends FriendlyByteBuf, P extends CustomPacketPayload> void corelib$injectC2SPayloadTypes(Args args)
	{
		// Copy and replace if and only if not found
		ArrayList<T> list = args.get(0);
		ArrayList<T> newList = new ArrayList<>();

		List<CustomPacketPayload.TypeAndCodec<B, P>> toRegister = PayloadManager.getInstance().onRegisterS2CPayloads();
		List<CustomPacketPayload.TypeAndCodec<B, P>> notFound = new ArrayList<>(toRegister);
		boolean updated = false;

		for (T e : list)
		{
			CustomPacketPayload.Type<P> type = e.type();

			for (CustomPacketPayload.TypeAndCodec<B, P> entry : toRegister)
			{
				if (type.equals(entry.type()))
				{
					notFound.remove(entry);
				}
			}

			newList.add(e);
		}

		if (!notFound.isEmpty())
		{
			for (CustomPacketPayload.TypeAndCodec<B, P> entry : notFound)
			{
				newList.add((T) entry);
			}

			updated = true;
		}

		if (updated)
		{
			args.set(0, newList);
		}
	}
}
