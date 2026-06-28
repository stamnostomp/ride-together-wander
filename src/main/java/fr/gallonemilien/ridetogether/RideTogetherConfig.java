package fr.gallonemilien.ridetogether;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Simple JSON config at {@code config/ridetogether.json}, located via NeoForge's
 * {@link FMLPaths#CONFIGDIR}.
 */
public final class RideTogetherConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Whether a horse should briefly stay put after its rider dismounts (instead of wandering off immediately). */
    public boolean holdStillAfterDismount = true;

    /** How long, in seconds, the horse stays put after a dismount before it is free to wander again. */
    public double holdStillSeconds = 4.0;

    private static RideTogetherConfig INSTANCE = new RideTogetherConfig();

    public static RideTogetherConfig get() {
        return INSTANCE;
    }

    /** Configured hold duration expressed in game ticks (20 ticks per second). */
    public int holdStillTicks() {
        return (int) Math.round(Math.max(0.0, holdStillSeconds) * 20.0);
    }

    /** Loads the config from disk (creating it with defaults if absent or corrupt). */
    public static void load() {
        Path path = FMLPaths.CONFIGDIR.get().resolve(RideTogether.MOD_ID + ".json");
        RideTogetherConfig config = new RideTogetherConfig();
        try {
            if (Files.exists(path)) {
                RideTogetherConfig parsed = GSON.fromJson(Files.readString(path), RideTogetherConfig.class);
                if (parsed != null) {
                    config = parsed;
                }
            }
        } catch (Exception ignored) {
            // fall back to defaults on a missing/corrupt file
        }
        INSTANCE = config;
        save(path);
    }

    private static void save(Path path) {
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, GSON.toJson(INSTANCE));
        } catch (IOException ignored) {
            // non-fatal: keep running with the in-memory config
        }
    }
}
