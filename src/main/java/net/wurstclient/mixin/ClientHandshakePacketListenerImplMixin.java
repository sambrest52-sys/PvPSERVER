/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.wurstclient.WurstClient;

@Mixin(ClientHandshakePacketListenerImpl.class)
public abstract class ClientHandshakePacketListenerImplMixin
{
	/**
	 * Replaces Fabric API's {@code ClientLoginConnectionEvents.INIT}.
	 */
	@Inject(method = "<init>", at = @At("RETURN"))
	private void onInit(CallbackInfo ci)
	{
		WurstClient.INSTANCE.getOtfs().noChatReportsOtf.onLoginStart();
	}
}
