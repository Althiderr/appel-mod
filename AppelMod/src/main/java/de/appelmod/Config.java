package de.appelmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("appelmod.json");

    public boolean enabled = true;
    public boolean invTotem = true;
    public boolean anchorMacro = true;
    public boolean crystalMacro = true;
    public boolean hitThroughCobwebs = true;
    /** Ticks zwischen den Anchor-Schritten (20 Ticks = 1 Sekunde). */
    public int anchorDelay = 1;
    /** Anzahl der Crystals pro Tastendruck: 2 = Doppel-Pop, 3 = Triple-Pop. */
    public int pops = 3;
    /** Ticks zwischen den Crystals. Nach einem Treffer ist man rund 10 Ticks geschützt. */
    public int popDelay = 10;

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) {
                    return c;
                }
            }
        } catch (Exception e) {
            System.err.println("[AppelMod] Config konnte nicht gelesen werden: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("[AppelMod] Config konnte nicht gespeichert werden: " + e);
        }
    }
}
