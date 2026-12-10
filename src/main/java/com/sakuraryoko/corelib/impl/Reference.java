/*
 * This file is part of the CoreLib project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2024  Sakura Ryoko and contributors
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
import java.nio.file.Paths;
import org.jetbrains.annotations.ApiStatus;

import net.minecraft.SharedConstants;

@ApiStatus.Internal
public class Reference
{
    public static final String MOD_ID = "core-lib-api";
	public static final String MC_VERSION = getMcVersion();

	private static final boolean LOCAL_DEBUG = false;
	public static final boolean EXPERIMENTAL = false;

	public static boolean RUNNING_IN_IDE = isRunningInIde();
    public static boolean DEBUG = isDebug();
	public static boolean ANSI_COLOR = isAnsiColor();

	public static Path ROOT_DIR = getRootDir();
	public static Path CONFIG_DIR = getConfigDir();

	/**
	 * Use jvmArg {@code -Dcore-lib-api.debug.mode=true} or the
	 * Environment Variable: {@code CORE-LIB-API_DEBUG_MODE=true}
	 * to enable Debug Mode.
	 * @return -
	 */
	@ApiStatus.Internal
	private static boolean propertyCheck()
	{
		final String override = System.getProperty(MOD_ID+".debug.mode");
		final String envOverride = System.getenv(MOD_ID.toUpperCase()+"_DEBUG_MODE");

		if (override != null) { return Boolean.parseBoolean(override); }
		if (envOverride != null) { return Boolean.parseBoolean(envOverride); }

		return false;
	}

	@ApiStatus.Internal
	private static boolean isDebug()
	{
		return (propertyCheck() || LOCAL_DEBUG || EXPERIMENTAL);
	}

	@ApiStatus.Internal
	private static boolean isAnsiColor()
	{
		return (RUNNING_IN_IDE && DEBUG);
	}

	@ApiStatus.Internal
	private static String getMcVersion()
	{
		String result = FabricReference.getModVersionString("minecraft");

		if (result != null && !result.isEmpty() && !result.equalsIgnoreCase("?"))
		{
			return result;
		}

		//#if MC >= 12106
		//$$ return SharedConstants.getCurrentVersion().name();
		//#else
		return SharedConstants.getCurrentVersion().getName();
		//#endif
	}

	@ApiStatus.Internal
	private static boolean isRunningInIde()
	{
		if (Boolean.getBoolean("fabric.development")) { return true; }

		// Try other ways also
		String sunCmd = System.getProperty("sun.java.command", "").toLowerCase();
		String classPath = System.getProperty("java.class.path", "").toLowerCase();

		if (System.getProperty("idea.active") != null || classPath.contains("idea_rt.jar") ||
				sunCmd.contains("net.fabricmc.devlaunchinjector") || sunCmd.contains("com.intellij"))
		{
			return true;
		}

		if (System.getProperty("eclipse.launcher") != null || classPath.contains("eclipse"))
		{
			return true;
		}

		for (StackTraceElement ele : Thread.currentThread().getStackTrace())
		{
			String className = ele.getClassName();

			if (className.startsWith("net.fabricmc.devlaunchinjector.") || className.startsWith("com.intellij.rt."))
			{
				return true;
			}
		}

		return false;
	}

	@ApiStatus.Internal
	private static Path getRootDir()
	{
		return Paths.get(".").toAbsolutePath().normalize();
	}

	@ApiStatus.Internal
	private static Path getConfigDir()
	{
		return getRootDir().resolve("config").normalize();
	}
}
