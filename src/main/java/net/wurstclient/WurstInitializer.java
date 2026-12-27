/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/**
 * NeoForge entry point.
 *
 * <p>
 * NeoForge constructs mods before the {@code Minecraft} instance exists, but
 * Wurst needs that instance when it starts. So unlike on Fabric, nothing
 * happens in the constructor. {@link #initialize()} is called from
 * {@code MinecraftMixin} instead, at about the same time that Fabric would run
 * its "main" entrypoint.
 */
@Mod(value = "wurst", dist = Dist.CLIENT)
public final class WurstInitializer
{
	private static boolean initialized;
	
	public static void initialize()
	{
		if(initialized)
			throw new RuntimeException(
				"WurstInitializer.initialize() ran twice!");
		
		WurstClient.INSTANCE.initialize();
		initialized = true;
	}
}
