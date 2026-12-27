/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.util;

import java.util.ArrayList;
import java.util.function.BiConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

/**
 * Replaces Fabric API's {@code ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE}.
 * Fired by {@code MinecraftMixin}.
 */
public enum LevelChangeListeners
{
	;
	
	private static final ArrayList<BiConsumer<Minecraft, ClientLevel>> LISTENERS =
		new ArrayList<>();
	
	public static void register(BiConsumer<Minecraft, ClientLevel> listener)
	{
		LISTENERS.add(listener);
	}
	
	public static void fire(Minecraft mc, ClientLevel level)
	{
		LISTENERS.forEach(listener -> listener.accept(mc, level));
	}
}
