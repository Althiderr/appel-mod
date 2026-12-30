package de.althiderfps;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("althiderfps.json");

    public boolean showFps = true;
    public boolean showPing = true;
    public boolean hideFarDecoration = true;
    public boolean noParticles = false;
    /** Grafik-Einstellungen, wie sie vor dem ersten Profil waren. */
    public Map<String, String> backup = new LinkedHashMap<>();

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) {
                    if (c.backup == null) {
                        c.backup = new LinkedHashMap<>();
                    }
                    return c;
                }
            }
        } catch (Exception e) {
            System.err.println("[Althider FPS] Config konnte nicht gelesen werden: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("[Althider FPS] Config konnte nicht gespeichert werden: " + e);
        }
    }
}
