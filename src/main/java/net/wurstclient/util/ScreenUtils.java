/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.util;

import java.util.List;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;

public enum ScreenUtils
{
	;
	
	/**
	 * Returns a snapshot of all widgets on the given screen. Replaces Fabric
	 * API's {@code Screens.getButtons()}, except that adding to this list does
	 * not add anything to the screen.
	 */
	public static List<AbstractWidget> getButtons(Screen screen)
	{
		return screen.renderables.stream()
			.filter(AbstractWidget.class::isInstance)
			.map(AbstractWidget.class::cast).toList();
	}
}
