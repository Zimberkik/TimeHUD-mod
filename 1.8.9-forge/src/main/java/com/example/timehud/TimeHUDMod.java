package com.example.timehud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;
import java.io.File;
import java.time.LocalTime;

@Mod(modid = "timehud", name = "Time HUD & Scoreboard Hider", version = "1.1")
public class TimeHUDMod {

    private static boolean hideScoreboard = false;
    private static KeyBinding toggleKey;
    public static Configuration config;

    public static boolean isHideScoreboard() {
        return hideScoreboard;
    }

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        File configFile = new File(event.getModConfigurationDirectory(), "TimeHUD.cfg");
        config = new Configuration(configFile);
        loadConfig();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        if (event.getSide() == Side.CLIENT) {
            MinecraftForge.EVENT_BUS.register(this);
            toggleKey = new KeyBinding("Toggle Scoreboard", Keyboard.KEY_K, "Time HUD");
            ClientRegistry.registerKeyBinding(toggleKey);
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (toggleKey != null && toggleKey.isPressed()) {
            hideScoreboard = !hideScoreboard;
            saveConfig();
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type == RenderGameOverlayEvent.ElementType.TEXT) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.thePlayer != null && !mc.gameSettings.showDebugInfo) {
                LocalTime now = LocalTime.now();
                String timeString = String.format("%02d:%02d", now.getHour(), now.getMinute());
                
                int x = 10;
                int y = 10;
                int textWidth = mc.fontRendererObj.getStringWidth(timeString);

                Gui.drawRect(x - 3, y - 2, x + textWidth + 3, y + 10, 0x90000000);
                mc.fontRendererObj.drawStringWithShadow(timeString, x, y, 0xFFFFFFFF);
            }
        }
    }

    public static void loadConfig() {
        try {
            config.load();
            hideScoreboard = config.getBoolean("hideScoreboard", "General", false, "Скрыт ли сайдбар?");
        } catch (Exception e) {
            System.err.println("[TimeHUD] Ошибка загрузки конфига!");
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    public static void saveConfig() {
        try {
            config.get("General", "hideScoreboard", false).set(hideScoreboard);
            config.save();
        } catch (Exception e) {
            System.err.println("[TimeHUD] Ошибка сохранения конфига!");
        }
    }
}