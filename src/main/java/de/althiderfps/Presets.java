package de.althiderfps;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.server.level.ParticleStatus;

import java.util.List;
import java.util.function.Function;

/** Stellt die Grafik-Optionen von Minecraft um und kann sie zurücksetzen. */
final class Presets {
    private record Setting<T>(String name, OptionInstance<T> option, T max, T balanced, Function<String, T> parse) {
        void backup() {
            AlthiderFps.config.backup.put(name, String.valueOf(option.get()));
        }

        void restore() {
            String old = AlthiderFps.config.backup.get(name);
            if (old != null) {
                try {
                    option.set(parse.apply(old));
                } catch (IllegalArgumentException e) {
                    System.err.println("[Althider FPS] " + name + " konnte nicht zurückgesetzt werden");
                }
            }
        }
    }

    private static final int UNLIMITED = 260;

    private Presets() {
    }

    private static List<Setting<?>> settings(Options o) {
        return List.of(
                new Setting<>("framerateLimit", o.framerateLimit(), UNLIMITED, UNLIMITED, Integer::valueOf),
                new Setting<>("vsync", o.enableVsync(), false, false, Boolean::valueOf),
                new Setting<>("renderDistance", o.renderDistance(), 6, 10, Integer::valueOf),
                new Setting<>("simulationDistance", o.simulationDistance(), 5, 6, Integer::valueOf),
                new Setting<>("entityDistance", o.entityDistanceScaling(), 0.75, 1.0, Double::valueOf),
                new Setting<>("clouds", o.cloudStatus(), CloudStatus.OFF, CloudStatus.FAST, CloudStatus::valueOf),
                new Setting<>("particles", o.particles(), ParticleStatus.MINIMAL, ParticleStatus.DECREASED,
                        ParticleStatus::valueOf),
                new Setting<>("entityShadows", o.entityShadows(), false, false, Boolean::valueOf),
                new Setting<>("smoothLighting", o.ambientOcclusion(), false, true, Boolean::valueOf),
                new Setting<>("biomeBlend", o.biomeBlendRadius(), 0, 1, Integer::valueOf),
                new Setting<>("weatherRadius", o.weatherRadius(), 3, 5, Integer::valueOf),
                new Setting<>("cutoutLeaves", o.cutoutLeaves(), false, true, Boolean::valueOf),
                new Setting<>("improvedTransparency", o.improvedTransparency(), false, false, Boolean::valueOf),
                new Setting<>("vignette", o.vignette(), false, false, Boolean::valueOf),
                new Setting<>("menuBlur", o.menuBackgroundBlurriness(), 0, 2, Integer::valueOf));
    }

    static void apply(Minecraft mc, boolean maximum) {
        List<Setting<?>> all = settings(mc.options);
        if (AlthiderFps.config.backup.isEmpty()) {
            all.forEach(Setting::backup);
            AlthiderFps.config.save();
        }
        for (Setting<?> s : all) {
            set(s, maximum);
        }
        mc.options.save();
    }

    private static <T> void set(Setting<T> s, boolean maximum) {
        s.option.set(maximum ? s.max : s.balanced);
    }

    static boolean canRestore() {
        return !AlthiderFps.config.backup.isEmpty();
    }

    static void restore(Minecraft mc) {
        settings(mc.options).forEach(Setting::restore);
        AlthiderFps.config.backup.clear();
        AlthiderFps.config.save();
        mc.options.save();
    }
}
