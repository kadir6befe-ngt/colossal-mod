package com.colossal;

import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class MenuScreen extends GuiScreen {
    private static final int W = 240, H = 204, ROW = 24;

    private String[] labels() {
        return new String[] {
            "Can barı: " + onOff(ColossalMod.health),
            "FPS göstergesi: " + onOff(ColossalMod.fps),
            "Koordinat: " + onOff(ColossalMod.coords),
            "El sağ/sol: " + number(ColossalMod.handX),
            "El yukarı/aşağı: " + number(ColossalMod.handY),
            "El uzaklığı: " + number(ColossalMod.handZ),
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
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int x = (width - W) / 2, y = (height - H) / 2;
        drawRect(0, 0, width, height, 0x80000000);
        drawRect(x, y, x + W, y + H, 0xF008080A);
        drawRect(x, y, x + W, y + 2, 0xFFFFB627);
        drawCenteredString(fontRenderer, "★ COLOSSAL LAUNCHER ★", width / 2, y + 12, 0xFFB627);
        String[] labels = labels();
        for (int i = 0; i < labels.length; i++) {
            int ry = y + 30 + i * ROW;
            boolean hover = mouseX >= x + 10 && mouseX < x + W - 10 && mouseY >= ry && mouseY < ry + 20;
            drawRect(x + 10, ry, x + W - 10, ry + 20, hover ? 0xFF3A2C12 : 0xFF1A1A1E);
            drawCenteredString(fontRenderer, labels[i], width / 2, ry + 6, 0xFFFFFF);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        int x = (width - W) / 2, y = (height - H) / 2;
        int offset = mouseY - y - 30;
        if (offset < 0 || offset / ROW >= 7 || offset % ROW >= 20 || mouseX < x + 10 || mouseX >= x + W - 10) {
            return;
        }
        float step = button == 1 ? -0.05f : 0.05f;
        switch (offset / ROW) {
            case 0: ColossalMod.health = !ColossalMod.health; break;
            case 1: ColossalMod.fps = !ColossalMod.fps; break;
            case 2: ColossalMod.coords = !ColossalMod.coords; break;
            case 3: ColossalMod.handX = clamp(ColossalMod.handX + step); break;
            case 4: ColossalMod.handY = clamp(ColossalMod.handY + step); break;
            case 5: ColossalMod.handZ = clamp(ColossalMod.handZ + step); break;
            default: ColossalMod.handX = ColossalMod.handY = ColossalMod.handZ = 0f;
        }
    }

    private static float clamp(float v) {
        return Math.max(-0.5f, Math.min(0.5f, v));
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == ColossalMod.menuKey.getKeyCode()) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void onGuiClosed() {
        ColossalMod.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
