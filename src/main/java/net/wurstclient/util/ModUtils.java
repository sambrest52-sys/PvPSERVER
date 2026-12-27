/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.util;

import java.util.Optional;
import java.util.stream.Stream;

import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforgespi.language.IModInfo;

/**
 * Looks up installed mods. Uses the loading mod list instead of {@code ModList}
 * because the latter doesn't exist yet when mixins are being applied.
 */
public enum ModUtils
{
	;
	
	public static Stream<String> getAllModIds()
	{
		return FMLLoader.getCurrent().getLoadingModList().getMods().stream()
			.map(IModInfo::getModId);
	}
	
	public static Optional<String> getVersion(String modId)
	{
		return FMLLoader.getCurrent().getLoadingModList().getMods().stream()
			.filter(mod -> mod.getModId().equals(modId))
			.map(mod -> mod.getVersion().toString()).findFirst();
	}
}
