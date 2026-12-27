/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.mixin;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.wurstclient.WurstClient;
import net.wurstclient.mixinterface.IKeyMapping;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin implements IKeyMapping
{
	@Shadow
	private InputConstants.Key key;
	@Shadow
	boolean isDown;
	
	/**
	 * NeoForge makes movement keys report "not pressed" whenever a screen is
	 * open, even if their state was set to pressed. That would break InvWalk,
	 * so this restores the vanilla behavior while a screen is open.
	 */
	@Inject(method = "isDown()Z", at = @At("HEAD"), cancellable = true)
	private void onIsDown(CallbackInfoReturnable<Boolean> cir)
	{
		if(!isDown || WurstClient.MC == null || WurstClient.MC.screen == null)
			return;
		
		if(!WurstClient.INSTANCE.getHax().invWalkHack.isEnabled())
			return;
		
		if(((KeyMapping)(Object)this).getKeyModifier() == KeyModifier.NONE)
			cir.setReturnValue(true);
	}
	
	@Override
	@Unique
	@Deprecated // use IKeyMapping.isActuallyDown() instead
	public boolean wurst_isActuallyDown()
	{
		Window window = WurstClient.MC.getWindow();
		int code = key.getValue();
		
		if(key.getType() == InputConstants.Type.MOUSE)
			return GLFW.glfwGetMouseButton(window.handle(), code) == 1;
		
		return InputConstants.isKeyDown(window, code);
	}
	
	@Override
	@Unique
	@Deprecated // use IKeyMapping.resetDownState() instead
	public void wurst_resetDownState()
	{
		setDown(wurst_isActuallyDown());
	}
	
	@Override
	@Unique
	@Deprecated // use IKeyMapping.simulatePress() instead
	public void wurst_simulatePress(boolean pressed)
	{
		Minecraft mc = WurstClient.MC;
		Window window = mc.getWindow();
		int action = pressed ? 1 : 0;
		
		switch(key.getType())
		{
			case KEYSYM:
			mc.keyboardHandler.keyPress(window.handle(), action,
				new KeyEvent(key.getValue(), 0, 0));
			break;
			
			case SCANCODE:
			mc.keyboardHandler.keyPress(window.handle(), action,
				new KeyEvent(GLFW.GLFW_KEY_UNKNOWN, key.getValue(), 0));
			break;
			
			case MOUSE:
			mc.mouseHandler.onButton(window.handle(),
				new MouseButtonInfo(key.getValue(), 0), action);
			break;
			
			default:
			System.out.println("Unknown key mapping type: " + key.getType());
			break;
		}
	}
	
	@Override
	@Shadow
	public abstract void setDown(boolean pressed);
}
