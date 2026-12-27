package net.wurstclient;

import java.util.ArrayList;
import java.util.Set;

import org.spongepowered.asm.mixin.MixinEnvironment;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.wurstclient.clickgui.screens.ClickGuiScreen;
import net.wurstclient.events.UpdateListener;
import net.wurstclient.hack.Hack;
import net.wurstclient.mixinterface.IKeyMapping;
import net.wurstclient.navigator.NavigatorMainScreen;
import net.wurstclient.options.WurstOptionsScreen;
import net.wurstclient.settings.Setting;
import net.wurstclient.settings.SliderSetting;

/** Only compiled in CI. Not part of the released jar. */
public final class SmokeTest implements UpdateListener
{
	private static final Set<String> SKIP = Set.of("Panic", "ForceOP",
		"TooManyHax", "AutoLeave", "MassTPA", "CrashChest", "Kaboom",
		"KillPotion", "TrollPotion", "ItemGenerator", "ClickGUI", "Navigator",
		"X-Ray", "AutoReconnect", "ChatTranslator");
	private static int titleTicks;
	private int ticks;
	private ArrayList<Hack> queue;
	private Hack current;
	
	private static void log(String s)
	{
		System.out.println("[SMOKE] " + s);
	}
	
	public static void onTitleTick()
	{
		titleTicks++;
		Minecraft mc = Minecraft.getInstance();
		if(titleTicks == 100)
		{
			log("title screen ok");
			try
			{
				MixinEnvironment.getCurrentEnvironment().audit();
				log("mixin audit done");
				
			}catch(Throwable t)
			{
				log("mixin audit FAILED");
				t.printStackTrace();
			}
		}
		
		if(titleTicks == 140)
		{
			log("creating world");
			WurstClient.INSTANCE.getEventManager().add(UpdateListener.class,
				new SmokeTest());
			CreateWorldScreen.testWorld(mc, () -> log("world FAILED"));
		}
	}
	
	@Override
	public void onUpdate()
	{
		ticks++;
		Minecraft mc = Minecraft.getInstance();
		WurstClient wurst = WurstClient.INSTANCE;
		Hack xray = wurst.getHax().xRayHack;
		
		switch(ticks)
		{
			case 60 -> log("in world");
			case 100 -> {
				log("xray on");
				xray.setEnabled(true);
			}
			case 200 -> {
				log("xray opacity");
				xray.setEnabled(false);
				Setting s = xray.getSettings().get("opacity");
				((SliderSetting)s).setValue(0.5);
				xray.setEnabled(true);
			}
			case 300 -> {
				xray.setEnabled(false);
				log("clickgui");
				mc.setScreen(new ClickGuiScreen(wurst.getGui()));
			}
			case 380 -> {
				log("navigator");
				mc.setScreen(new NavigatorMainScreen());
			}
			case 440 -> {
				log("options");
				mc.setScreen(new WurstOptionsScreen(null));
			}
			case 500 -> {
				log("pause");
				mc.setScreen(new PauseScreen(true));
			}
			case 520 -> {
				log("inventory");
				mc.setScreen(new InventoryScreen(mc.player));
				wurst.getHax().invWalkHack.setEnabled(true);
			}
			case 540 -> {
				IKeyMapping.get(mc.options.keyUp).setDown(true);
				log("invwalk key works: " + mc.options.keyUp.isDown());
				IKeyMapping.get(mc.options.keyUp).setDown(false);
				wurst.getHax().invWalkHack.setEnabled(false);
				mc.setScreen(null);
				queue = new ArrayList<>(wurst.getHax().getAllHax());
			}
			default -> {}
		}
		
		if(ticks <= 540 || ticks % 6 != 0)
			return;
		
		if(current != null)
			try
			{
				current.setEnabled(false);
			}catch(Throwable t)
			{
				log("disable FAILED " + current.getName());
				t.printStackTrace();
			}
		
		if(mc.screen != null)
			mc.setScreen(null);
		
		if(queue.isEmpty())
		{
			log("ALL DONE");
			mc.stop();
			return;
		}
		
		current = queue.remove(0);
		if(SKIP.contains(current.getName()))
			return;
		
		log("hack " + current.getName());
		try
		{
			current.setEnabled(true);
		}catch(Throwable t)
		{
			log("enable FAILED " + current.getName());
			t.printStackTrace();
		}
	}
}
