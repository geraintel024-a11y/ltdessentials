package ru.lt.ltdessentials.command;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.server.MinecraftServer;
import ru.lt.ltdessentials.data.PlayerDataStore;
import java.nio.file.Files;
import java.nio.file.Path;

final class SpawnStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private SpawnStore() {}
    static Path path(MinecraftServer server) { return server.getServerDirectory().resolve("config/ltdessentials-spawn.json"); }
    static PlayerDataStore.Position get(MinecraftServer server) {
        try {
            Path p=path(server); if(!Files.exists(p))return null;
            return GSON.fromJson(Files.readString(p),PlayerDataStore.Position.class);
        } catch(Exception e){throw new IllegalStateException("Cannot read spawn",e);}
    }
    static void set(MinecraftServer server,PlayerDataStore.Position pos) {
        try { Path p=path(server);Files.createDirectories(p.getParent());Files.writeString(p,GSON.toJson(pos)); }
        catch(Exception e){throw new IllegalStateException("Cannot save spawn",e);}
    }
}
