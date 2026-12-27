package com.colossal;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ColossalMod implements ClientModInitializer {
    public static KeyBinding menuKey;
    private static int frames, shownFps;
    private static long lastSecond;

    @Override
    public void onInitializeClient() {
        Settings.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Colossal menü", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "Colossal Launcher"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new MenuScreen());
                }
            }
        });
        HudRenderCallback.EVENT.register((context, tick) -> drawHud(context));
    }

    private static void drawHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        frames++;
        long now = System.currentTimeMillis();
        if (now - lastSecond >= 1000) {
            shownFps = frames;
            frames = 0;
            lastSecond = now;
        }
        if (client.player == null || client.options.hudHidden) {
            return;
        }
        int y = 6;
        if (Settings.health) {
            float hp = client.player.getHealth();
            float max = Math.max(1f, client.player.getMaxHealth());
            int width = (int) (100 * Math.min(1f, hp / max));
            context.fill(6, y, 108, y + 14, 0xC0000000);
            context.fill(7, y + 1, 7 + width, y + 13, hp / max > 0.35f ? 0xFFE8860C : 0xFFD33A3A);
            context.drawTextWithShadow(client.textRenderer, (int) Math.ceil(hp) + " / " + (int) max, 36, y + 3,
                    0xFFFFFFFF);
            y += 18;
        }
        if (Settings.fps) {
            context.drawTextWithShadow(client.textRenderer, "FPS " + shownFps, 8, y, 0xFFFFB627);
            y += 12;
        }
        if (Settings.coords) {
            String text = "X " + (int) Math.floor(client.player.getX()) + "  Y " + (int) Math.floor(client.player.getY())
                    + "  Z " + (int) Math.floor(client.player.getZ());
            context.drawTextWithShadow(client.textRenderer, text, 8, y, 0xFFFFFFFF);
        }
    }
}
