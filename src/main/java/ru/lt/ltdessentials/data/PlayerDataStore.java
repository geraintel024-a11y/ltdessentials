package ru.lt.ltdessentials.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.server.MinecraftServer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class PlayerDataStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path file;
    private final Map<UUID, PlayerRecord> players = new HashMap<>();

    private PlayerDataStore(Path file) { this.file = file; }

    public static PlayerDataStore load(MinecraftServer server) {
        Path file = server.getServerDirectory().resolve("config/ltdessentials-players.json");
        PlayerDataStore store = new PlayerDataStore(file);
        try {
            Files.createDirectories(file.getParent());
            if (Files.exists(file)) {
                StoreFile loaded = GSON.fromJson(Files.readString(file), StoreFile.class);
                if (loaded != null && loaded.players != null) {
                    for (PlayerRecord p : loaded.players) {
                        if (p != null && p.uuid != null) {
                            try { store.players.put(UUID.fromString(p.uuid), p); }
                            catch (IllegalArgumentException ignored) { }
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load player data", e);
        }
        return store;
    }

    public PlayerRecord get(UUID uuid) {
        return players.computeIfAbsent(uuid, id -> {
            PlayerRecord p = new PlayerRecord();
            p.uuid = id.toString();
            return p;
        });
    }

    public Collection<PlayerRecord> all() { return players.values(); }

    public void save() {
        try {
            StoreFile data = new StoreFile();
            data.players = new ArrayList<>(players.values());
            Files.writeString(file, GSON.toJson(data));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save player data", e);
        }
    }

    public static final class StoreFile { public List<PlayerRecord> players = new ArrayList<>(); }
    public static final class PlayerRecord {
        public String uuid;
        public String group = "default";
        public boolean godMode;
        public boolean flying;
        public Map<String, Home> homes = new LinkedHashMap<>();
        public Position lastPosition;
    }
    public static final class Home {
        public String dimension;
        public double x, y, z;
        public float yaw, pitch;
    }
    public static final class Position {
        public String dimension;
        public double x, y, z;
        public float yaw, pitch;
    }
}
