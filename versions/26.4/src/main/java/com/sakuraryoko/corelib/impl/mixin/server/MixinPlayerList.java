/*
 * This file is part of the Core Lib API project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026  Sakura Ryoko and contributors
 *
 * Core Lib API is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Core Lib API is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Core Lib API.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.sakuraryoko.corelib.impl.mixin.server;

import java.net.SocketAddress;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
//#if MC >= 12002
import net.minecraft.server.network.CommonListenerCookie;
//#else
//#endif
//#if MC >= 12110
import net.minecraft.server.players.NameAndId;
//#else
//#endif
import net.minecraft.server.players.PlayerList;
//#if MC >= 12101
import net.minecraft.world.entity.Entity;
//#elseif MC >= 11902
//$$ import net.minecraft.world.entity.player.ProfilePublicKey;
//#else
//$$ import net.minecraft.world.level.dimension.DimensionType;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sakuraryoko.corelib.impl.Reference;
import com.sakuraryoko.corelib.impl.events.players.PlayerEventsManager;
import com.sakuraryoko.corelib.impl.network.announcer.CoreServiceHandler;

@Mixin(PlayerList.class)
public abstract class MixinPlayerList
{
    public MixinPlayerList()
    {
        super();
    }

    @Inject(method = "canPlayerLogin", at = @At("RETURN"))
    private void corelib$canPlayerLogin(SocketAddress address, NameAndId nameAndId, CallbackInfoReturnable<Component> cir)
	{
		((PlayerEventsManager) PlayerEventsManager.getInstance()).onConnection(address, new GameProfile(nameAndId.id(), nameAndId.name()), cir.getReturnValue());
    }

    @Inject(method = "placeNewPlayer", at = @At("HEAD"))
    private void corelib$onPlaceNewPlayerPre(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci)
    {
        ((PlayerEventsManager) PlayerEventsManager.getInstance()).onPlayerJoinPre(player, connection);
    }

    @Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void corelib$onPlaceNewPlayerPost(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci)
    {
        ((PlayerEventsManager) PlayerEventsManager.getInstance()).onPlayerJoinPost(player, connection);
        this.sendAnnouncerPacket(connection, player);
    }

    @Unique
    private void sendAnnouncerPacket(Connection connection, ServerPlayer serverPlayer)
    {
        if (Reference.EXPERIMENTAL)
        {
            CoreServiceHandler.getInstance().sendAsS2CPayload(CoreServiceHandler.getInstance().createHelloPacket(), connection);
        }
    }

    // respawnPlayer
    @Inject(method = "respawn", at = @At("RETURN"))
    private void corelib$onRespawn(ServerPlayer serverPlayer, boolean keepAllPlayerData, Entity.RemovalReason removalReason, CallbackInfoReturnable<ServerPlayer> cir)
    {
        // serverPlayer = oldObject
        ((PlayerEventsManager) PlayerEventsManager.getInstance()).onPlayerRespawn(cir.getReturnValue());
    }

    // remove
    @Inject(method = "remove", at = @At("HEAD"))
    private void corelib$onRemove(ServerPlayer player, CallbackInfo ci)
    {
        ((PlayerEventsManager) PlayerEventsManager.getInstance()).onPlayerLeave(player);
    }

    // disconnectAllPlayers
    @Inject(method = "removeAllForShutdown", at = @At("HEAD"))
    private void corelib$onRemoveAll(CallbackInfo ci)
    {
        ((PlayerEventsManager) PlayerEventsManager.getInstance()).onDisconnectAll();
    }

    @Inject(method = "setViewDistance", at = @At("HEAD"))
    private void corelib$onSetViewDistance(int viewDistance, CallbackInfo ci)
    {
        ((PlayerEventsManager) PlayerEventsManager.getInstance()).onSetViewDistance(viewDistance);
        // Under 1.17, simulationDistance and viewDistance is basically the same (aka watchDistance)
        //#if MC >= 11904
        //#else
        //$$ ((PlayerEventsManager) PlayerEventsManager.getInstance()).onSetSimulationDistance(viewDistance);
        //#endif
    }

    //#if MC >= 11904
    @Inject(method = "setSimulationDistance", at = @At("HEAD"))
    private void corelib$onSetSimulationDistance(int simulationDistance, CallbackInfo ci)
    {
        ((PlayerEventsManager) PlayerEventsManager.getInstance()).onSetSimulationDistance(simulationDistance);
    }
    //#endif
}
