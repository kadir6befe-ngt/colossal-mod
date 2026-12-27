package com.colossal;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final int W = 240, H = 204, ROW = 24;

    public MenuScreen() {
        super(Text.literal("Colossal Launcher"));
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
    }

    private String[] labels() {
        return new String[] {
            "Can barı: " + onOff(Settings.health),
            "FPS göstergesi: " + onOff(Settings.fps),
            "Koordinat: " + onOff(Settings.coords),
            "El sağ/sol: " + number(Settings.handX),
            "El yukarı/aşağı: " + number(Settings.handY),
            "El uzaklığı: " + number(Settings.handZ),
            "Eli sıfırla",
        };
    }

    private static String onOff(boolean on) {
        return on ? "AÇIK" : "KAPALI";
    }

    private static String number(float v) {
        return Math.round(v * 20) + "   (sol tık +, sağ tık -)";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = left(), y = top();
        context.fill(0, 0, width, height, 0x80000000);
        context.fill(x, y, x + W, y + H, 0xF008080A);
        context.fill(x, y, x + W, y + 2, 0xFFFFB627);
        context.drawCenteredTextWithShadow(textRenderer, "★ COLOSSAL LAUNCHER ★", width / 2, y + 12, 0xFFFFB627);
        String[] labels = labels();
        for (int i = 0; i < labels.length; i++) {
            int ry = y + 30 + i * ROW;
            boolean hover = mouseX >= x + 10 && mouseX < x + W - 10 && mouseY >= ry && mouseY < ry + 20;
            context.fill(x + 10, ry, x + W - 10, ry + 20, hover ? 0xFF3A2C12 : 0xFF1A1A1E);
            context.drawCenteredTextWithShadow(textRenderer, labels[i], width / 2, ry + 6, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = left();
        int index = (int) Math.floor((mouseY - top() - 30) / ROW);
        boolean inRow = index >= 0 && index < 7 && (mouseY - top() - 30) - index * ROW < 20;
        if (!inRow || mouseX < x + 10 || mouseX >= x + W - 10) {
            return false;
        }
        float step = button == 1 ? -0.05f : 0.05f;
        switch (index) {
            case 0 -> Settings.health = !Settings.health;
            case 1 -> Settings.fps = !Settings.fps;
            case 2 -> Settings.coords = !Settings.coords;
            case 3 -> Settings.handX = clamp(Settings.handX + step);
            case 4 -> Settings.handY = clamp(Settings.handY + step);
            case 5 -> Settings.handZ = clamp(Settings.handZ + step);
            default -> Settings.handX = Settings.handY = Settings.handZ = 0f;
        }
        return true;
    }

    private static float clamp(float v) {
        return Math.max(-0.5f, Math.min(0.5f, v));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ColossalMod.menuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void removed() {
        Settings.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
