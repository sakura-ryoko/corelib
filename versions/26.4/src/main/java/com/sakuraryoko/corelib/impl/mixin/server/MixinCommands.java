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

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sakuraryoko.corelib.impl.commands.CommandManager;

@Mixin(Commands.class)
public class MixinCommands
{
    @Inject(method = "registerVanillaCommands",
            at = @At(value = "INVOKE",
                     target = "Lnet/minecraft/server/commands/WhitelistCommand;register(Lcom/mojang/brigadier/CommandDispatcher;)V",
                     shift = At.Shift.AFTER))
    private static void corelib$injectDedicatedCommands(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection commandSelection, CommandBuildContext context, CallbackInfo ci)
    {
        ((CommandManager) CommandManager.getInstance()).registerCommands(dispatcher, context, commandSelection);
    }

    @Inject(method = "registerVanillaCommands",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/commands/PublishCommand;register(Lcom/mojang/brigadier/CommandDispatcher;)V",
            shift = At.Shift.AFTER))
    private static void corelib$injectIntegratedCommands(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection commandSelection, CommandBuildContext context, CallbackInfo ci)
    {
        ((CommandManager) CommandManager.getInstance()).registerCommands(dispatcher, context, commandSelection);
    }
}
