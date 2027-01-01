package com.combee.mute;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class CombeeMuteClient implements ClientModInitializer {

    // 기본값: 세꿀버리 소리 15%
    public static float combeeVolumeMultiplier = 0.15f;
    public static boolean includeVespiquen = true;

    @Override
    public void onInitializeClient() {
        loadConfig();
    }

    public static void loadConfig() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("combee-mute.properties");
        Properties props = new Properties();

        if (Files.exists(configPath)) {
            try (InputStream in = Files.newInputStream(configPath)) {
                props.load(in);
                combeeVolumeMultiplier = clamp(Float.parseFloat(props.getProperty("combeeVolume", "0.15")));
                includeVespiquen = Boolean.parseBoolean(props.getProperty("includeVespiquen", "true"));
            } catch (Exception ignored) {
                combeeVolumeMultiplier = 0.15f;
                includeVespiquen = true;
            }
        } else {
            saveConfig();
        }
    }

    public static void saveConfig() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("combee-mute.properties");
        Properties props = new Properties();
        props.setProperty("combeeVolume", String.valueOf(clamp(combeeVolumeMultiplier)));
        props.setProperty("includeVespiquen", String.valueOf(includeVespiquen));
        try (OutputStream out = Files.newOutputStream(configPath)) {
            props.store(out, "Combee Sound Reducer Config (0.0 = mute, 1.0 = original volume)");
        } catch (IOException ignored) {
        }
    }

    public static float clamp(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}
