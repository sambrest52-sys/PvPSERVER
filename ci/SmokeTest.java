package net.wurstclient;

import java.util.ArrayList;
import java.util.Set;

import org.spongepowered.asm.mixin.MixinEnvironment;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.world.level.GameType;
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
	
	private double startX;
	private int y;
	private double startZ;
	
	private void reset()
	{
		cmd("tp @p " + startX + " " + y + " " + startZ + " 0 5");
	}
	
	private static void cmd(String command)
	{
		var server = Minecraft.getInstance().getSingleplayerServer();
		server.execute(() -> server.getCommands().performPrefixedCommand(
			server.createCommandSourceStack(), command));
	}
	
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
			log("translation: " + WurstClient.INSTANCE
				.translate("description.wurst.hack.antiwaterpush"));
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
			Thread t = new Thread(() -> {
				for(int i = 0; i < 20 && mc.level == null; i++)
				{
					try
					{
						Thread.sleep(4000);
					}catch(InterruptedException e)
					{
						return;
					}
					mc.execute(SmokeTest::pressCreate);
				}
			});
			t.setDaemon(true);
			t.start();
		}
	}
	
	private static void pressCreate()
	{
		Minecraft mc = Minecraft.getInstance();
		if(!(mc.screen instanceof CreateWorldScreen))
			return;
		
		for(Object o : new ArrayList<Object>(mc.screen.children()))
			if(o instanceof Button b && b.getMessage().getString()
				.equals("Create New World"))
			{
				log("pressing create");
				b.onPress(null);
				return;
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
			case 60 -> {
				// LAN worlds don't pause when a screen is open
				log("in world, lan: " + mc.getSingleplayerServer()
					.publishServer(GameType.SURVIVAL, true, 25599));
			}
			case 80 -> {
				startX = Math.floor(mc.player.getX()) + 0.5;
				y = (int)Math.floor(mc.player.getY());
				startZ = Math.floor(mc.player.getZ()) + 0.5;
				reset();
				cmd("execute at @p run fill ~-6 ~ ~6 ~6 ~5 ~10 stone");
				cmd("execute at @p run fill ~-4 ~1 ~8 ~-2 ~3 ~8 diamond_ore");
				cmd("execute at @p run fill ~2 ~1 ~8 ~4 ~3 ~8 water");
			}
			case 160 -> {
				log("xray on");
				xray.setEnabled(true);
			}
			case 280 -> {
				log("xray opacity");
				xray.setEnabled(false);
				Setting s = xray.getSettings().get("opacity");
				((SliderSetting)s).setValue(0.5);
				xray.setEnabled(true);
			}
			case 400 -> {
				xray.setEnabled(false);
				cmd("execute at @p run fill ~-6 ~ ~6 ~6 ~5 ~10 air");
			}
			case 440, 540 -> {
				reset();
				cmd("execute at @p run setblock ~2 ~ ~ water");
				wurst.getHax().antiWaterPushHack.setEnabled(ticks == 540);
			}
			case 520, 620 -> {
				log("AntiWaterPush " + (ticks == 620) + ": pushed "
					+ mc.player.position().distanceTo(
						new net.minecraft.world.phys.Vec3(startX, y, startZ))
					+ " blocks, in water: " + mc.player.isInWater());
				cmd("execute at @p run fill ~-12 ~ ~-12 ~12 ~ ~12 air replace water");
				wurst.getHax().antiWaterPushHack.setEnabled(false);
			}
			case 700 -> {
				log("clickgui");
				mc.setScreen(new ClickGuiScreen(wurst.getGui()));
			}
			case 780 -> {
				log("navigator");
				mc.setScreen(new NavigatorMainScreen());
			}
			case 840 -> {
				log("options");
				mc.setScreen(new WurstOptionsScreen(null));
			}
			case 900 -> {
				log("pause");
				mc.setScreen(new PauseScreen(true));
			}
			case 920 -> {
				log("inventory");
				mc.setScreen(new InventoryScreen(mc.player));
				wurst.getHax().invWalkHack.setEnabled(true);
			}
			case 940 -> {
				IKeyMapping.get(mc.options.keyUp).setDown(true);
				log("invwalk key works: " + mc.options.keyUp.isDown());
				IKeyMapping.get(mc.options.keyUp).setDown(false);
				wurst.getHax().invWalkHack.setEnabled(false);
				mc.setScreen(null);
				queue = new ArrayList<>(wurst.getHax().getAllHax());
			}
			default -> {}
		}
		
		if(ticks <= 940 || ticks % 8 != 0)
			return;
		
		// Not toggling from inside the event, since that isn't how users do it
		new Thread(() -> mc.execute(this::nextHack)).start();
	}
	
	private void nextHack()
	{
		Minecraft mc = Minecraft.getInstance();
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
