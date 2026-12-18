package ru.lt.ltdessentials.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.server.MinecraftServer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class EssentialsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public int maxHomes = 5;
    public int tpaTimeoutSeconds = 60;
    public boolean tpaEnabled = true;

    public static EssentialsConfig load(MinecraftServer server) {
        Path path = server.getServerDirectory().resolve("config/ltdessentials.json");
        try {
            Files.createDirectories(path.getParent());
            if (Files.exists(path)) {
                EssentialsConfig c = GSON.fromJson(Files.readString(path), EssentialsConfig.class);
                return c == null ? new EssentialsConfig() : c;
            }
            EssentialsConfig c = new EssentialsConfig();
            Files.writeString(path, GSON.toJson(c));
            return c;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load LT Essentials config", e);
        }
    }
}
