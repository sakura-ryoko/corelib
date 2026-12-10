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

package com.sakuraryoko.corelib.impl;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import org.jetbrains.annotations.ApiStatus;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;

@ApiStatus.Internal
public class FabricReference
{
	public static HashMap<String, String> ALL_MOD_VERSIONS = collectAllModIds();
	protected static final Path GAME_DIR = FabricLoader.getInstance().getGameDir();
	protected static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir();

	protected static void onInitialize()
	{
		collectAllModIds();

		if (!Reference.ROOT_DIR.equals(GAME_DIR))
		{
			Reference.ROOT_DIR = GAME_DIR;
		}

		if (!Reference.CONFIG_DIR.equals(CONFIG_DIR))
		{
			Reference.CONFIG_DIR = CONFIG_DIR;
		}
	}

	private static HashMap<String, String> collectAllModIds()
	{
		List<ModContainer> list = new ArrayList<>(FabricLoader.getInstance().getAllMods());

		return list.stream()
		           .map(ModContainer::getMetadata)
		           .collect(Collectors.toMap(ModMetadata::getId,
		                                     meta ->
				                                     meta.getVersion().getFriendlyString(),
		                                     (a, b) -> b,
		                                     HashMap::new)
		           );
	}

	public static String getModVersionString(String modId)
	{
//		for (ModContainer container : FabricLoader.getInstance().getAllMods())
//		{
//			if (container.getMetadata().getId().equals(modId))
//			{
//				return container.getMetadata().getVersion().getFriendlyString();
//			}
//		}

		if (ALL_MOD_VERSIONS.containsKey(modId))
		{
			return ALL_MOD_VERSIONS.get(modId);
		}

		return "?";
	}

}
