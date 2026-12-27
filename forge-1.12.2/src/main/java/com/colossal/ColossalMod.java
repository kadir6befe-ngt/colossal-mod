package com.colossal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.EnumHand;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "colossal", name = "Colossal Launcher", version = "1.0", clientSideOnly = true,
        acceptableRemoteVersions = "*")
public class ColossalMod {
    static KeyBinding menuKey;
    static boolean health = true, fps = true, coords = false;
    static float handX, handY, handZ;
    private static Configuration config;
    private boolean mainMoved;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        config = new Configuration(event.getSuggestedConfigurationFile());
        health = config.get("general", "health", true).getBoolean();
        fps = config.get("general", "fps", true).getBoolean();
        coords = config.get("general", "coords", false).getBoolean();
        handX = (float) config.get("general", "handX", 0.0).getDouble();
        handY = (float) config.get("general", "handY", 0.0).getDouble();
        handZ = (float) config.get("general", "handZ", 0.0).getDouble();
        menuKey = new KeyBinding("Colossal menü", Keyboard.KEY_RSHIFT, "Colossal Launcher");
        ClientRegistry.registerKeyBinding(menuKey);
        MinecraftForge.EVENT_BUS.register(this);
    }

    static void save() {
        config.get("general", "health", true).set(health);
        config.get("general", "fps", true).set(fps);
        config.get("general", "coords", false).set(coords);
        config.get("general", "handX", 0.0).set((double) handX);
        config.get("general", "handY", 0.0).set((double) handY);
        config.get("general", "handZ", 0.0).set((double) handZ);
        config.save();
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (menuKey.isPressed() && mc.currentScreen == null) {
            mc.displayGuiScreen(new MenuScreen());
        }
    }

    @SubscribeEvent
    public void onHud(RenderGameOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.getType() != RenderGameOverlayEvent.ElementType.TEXT || mc.player == null) {
            return;
        }
        int y = 6;
        if (health) {
            float hp = mc.player.getHealth();
            float max = Math.max(1f, mc.player.getMaxHealth());
            int width = (int) (100 * Math.min(1f, hp / max));
            Gui.drawRect(6, y, 108, y + 14, 0xC0000000);
            Gui.drawRect(7, y + 1, 7 + width, y + 13, hp / max > 0.35f ? 0xFFE8860C : 0xFFD33A3A);
            mc.fontRenderer.drawStringWithShadow((int) Math.ceil(hp) + " / " + (int) max, 36, y + 3, 0xFFFFFF);
            y += 18;
        }
        if (fps) {
            mc.fontRenderer.drawStringWithShadow("FPS " + Minecraft.getDebugFPS(), 8, y, 0xFFB627);
            y += 12;
        }
        if (coords) {
            String text = "X " + (int) Math.floor(mc.player.posX) + "  Y " + (int) Math.floor(mc.player.posY)
                    + "  Z " + (int) Math.floor(mc.player.posZ);
            mc.fontRenderer.drawStringWithShadow(text, 8, y, 0xFFFFFF);
        }
    }

    @SubscribeEvent
    public void onHand(RenderSpecificHandEvent event) {
        // Once ana el cizilir; yan el icin yalnizca sag/sol yonunu ters ceviriyoruz.
        if (event.getHand() == EnumHand.MAIN_HAND) {
            GlStateManager.translate(handX, handY, handZ);
            mainMoved = true;
        } else if (mainMoved) {
            GlStateManager.translate(-2 * handX, 0f, 0f);
            mainMoved = false;
        } else {
            GlStateManager.translate(-handX, handY, handZ);
        }
    }
}
