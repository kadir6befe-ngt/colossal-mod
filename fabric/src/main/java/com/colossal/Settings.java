package com.colossal;

import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Settings {
    public static boolean health = true, fps = true, coords = false;
    public static float handX = 0f, handY = 0f, handZ = 0f;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("colossal.properties");
    }

    public static void load() {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file())) {
            p.load(in);
            health = Boolean.parseBoolean(p.getProperty("health", "true"));
            fps = Boolean.parseBoolean(p.getProperty("fps", "true"));
            coords = Boolean.parseBoolean(p.getProperty("coords", "false"));
            handX = Float.parseFloat(p.getProperty("handX", "0"));
            handY = Float.parseFloat(p.getProperty("handY", "0"));
            handZ = Float.parseFloat(p.getProperty("handZ", "0"));
        } catch (Exception ignored) {
            // ilk acilis: varsayilanlar
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("health", String.valueOf(health));
        p.setProperty("fps", String.valueOf(fps));
        p.setProperty("coords", String.valueOf(coords));
        p.setProperty("handX", String.valueOf(handX));
        p.setProperty("handY", String.valueOf(handY));
        p.setProperty("handZ", String.valueOf(handZ));
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "Colossal Launcher");
        } catch (Exception ignored) {
            // kaydedilemezse oyun devam etsin
        }
    }
}
