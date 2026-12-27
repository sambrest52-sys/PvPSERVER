/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.mixin.antiwaterpush;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.world.entity.Entity;
import net.wurstclient.WurstClient;

@Mixin(Entity.class)
public abstract class EntityMixin
{
	/**
	 * Prevents fluid currents from pushing the local player while AntiWaterPush
	 * is enabled. NeoForge replaces vanilla's fluid pushing code with this
	 * method, which already has a parameter for turning the pushing off.
	 */
	@ModifyVariable(method = "updateFluidHeightAndDoFluidPushing(Z)V",
		at = @At("HEAD"),
		argsOnly = true)
	private boolean modifyDoFluidPushing(boolean doFluidPushing)
	{
		if((Object)this != WurstClient.MC.player)
			return doFluidPushing;
		
		return doFluidPushing
			&& !WurstClient.INSTANCE.getHax().antiWaterPushHack.isEnabled();
	}
}
