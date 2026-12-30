package de.appelmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Selbst gezeichnetes Menü: Schalter, Regler und Tasten in einem Fenster. */
public class SettingsScreen extends Screen {
    private static final int W = 304;
    private static final int H = 222;
    private static final int PAD = 10;
    private static final int ROW = 28;

    private static final int BG = 0xF2101218;
    private static final int BORDER = 0xFF262A36;
    private static final int CARD = 0xFF181B24;
    private static final int CARD_HOVER = 0xFF1F2330;
    private static final int TRACK = 0xFF343948;
    private static final int ACCENT = 0xFF6C7BFF;
    private static final int TEXT = 0xFFF2F4FA;
    private static final int MUTED = 0xFF8B91A5;
    private static final int GOOD = 0xFF4ADE80;
    private static final int BAD = 0xFFF87171;

    private static final class Toggle {
        final String name;
        final String info;
        final BooleanSupplier get;
        final Runnable flip;
        final KeyMapping key;
        float anim;

        Toggle(String name, String info, BooleanSupplier get, Runnable flip, KeyMapping key) {
            this.name = name;
            this.info = info;
            this.get = get;
            this.flip = flip;
            this.key = key;
            this.anim = get.getAsBoolean() ? 1 : 0;
        }
    }

    private record Slider(String name, int min, int max, IntSupplier get, IntConsumer set) {
    }

    private final Config config = AppelModClient.config;
    private final Toggle master;
    private final List<Toggle> toggles = new ArrayList<>();
    private final List<Slider> sliders = new ArrayList<>();
    private KeyMapping listening;
    private Slider dragging;
    private long lastFrame = System.nanoTime();

    public SettingsScreen() {
        super(Component.literal("AppelMod"));
        master = new Toggle("Alles", "", () -> config.enabled, () -> config.enabled = !config.enabled, null);
        toggles.add(new Toggle("Inv-Totem", "Totem in die Offhand beim Öffnen",
                () -> config.invTotem, () -> config.invTotem = !config.invTotem, null));
        toggles.add(new Toggle("Anchor-Makro", "Setzen, aufladen, zünden",
                () -> config.anchorMacro, () -> config.anchorMacro = !config.anchorMacro,
                AppelModClient.anchorKey));
        toggles.add(new Toggle("Crystal Triple-Pop", "Hit und bis zu drei Crystals",
                () -> config.crystalMacro, () -> config.crystalMacro = !config.crystalMacro,
                AppelModClient.crystalKey));
        toggles.add(new Toggle("Cobweb-Hit", "Durch Spinnennetze treffen",
                () -> config.hitThroughCobwebs, () -> config.hitThroughCobwebs = !config.hitThroughCobwebs, null));
        sliders.add(new Slider("Pops", 1, 3, () -> config.pops, v -> config.pops = v));
        sliders.add(new Slider("Anchor", 1, 5, () -> config.anchorDelay, v -> config.anchorDelay = v));
        sliders.add(new Slider("Pause", 6, 20, () -> config.popDelay, v -> config.popDelay = v));
    }

    // ---- Positionen ----

    private int left() {
        return (this.width - W) / 2;
    }

    private int top() {
        return (this.height - H) / 2;
    }

    private int rowY(int i) {
        return top() + 38 + i * (ROW + 3);
    }

    private int sliderX(int i) {
        return left() + PAD + i * (sliderWidth() + 7);
    }

    private int sliderWidth() {
        return (W - 2 * PAD - 14) / 3;
    }

    private int sliderY() {
        return rowY(4) + 1;
    }

    private int footerY() {
        return top() + H - 21;
    }

    private String keyText(KeyMapping key) {
        return key == listening ? "..." : key.getTranslatedKeyMessage().getString();
    }

    private int keyWidth(KeyMapping key) {
        return Math.max(20, this.font.width(keyText(key)) + 10);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // ---- Zeichnen ----

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        long now = System.nanoTime();
        float step = Math.min(1F, (now - lastFrame) / 120_000_000F);
        lastFrame = now;

        int x = left();
        int y = top();
        round(g, x - 1, y - 1, W + 2, H + 2, BORDER);
        round(g, x, y, W, H, BG);

        // Kopfzeile
        round(g, x + PAD, y + 11, 3, 15, ACCENT);
        g.drawString(this.font, "AppelMod", x + PAD + 9, y + 9, TEXT, false);
        boolean ok = AppelModClient.isAllowed();
        g.drawString(this.font, ok ? "Hier freigegeben" : "Hier gesperrt", x + PAD + 9, y + 20, ok ? GOOD : BAD, false);
        String all = master.name;
        g.drawString(this.font, all, x + W - PAD - 32 - this.font.width(all), y + 14, MUTED, false);
        drawSwitch(g, master, x + W - PAD - 26, y + 11, step, true);

        // Funktionen
        for (int i = 0; i < toggles.size(); i++) {
            Toggle t = toggles.get(i);
            int ry = rowY(i);
            boolean hover = inside(mx, my, x + PAD, ry, W - 2 * PAD, ROW);
            round(g, x + PAD, ry, W - 2 * PAD, ROW, hover ? CARD_HOVER : CARD);
            g.drawString(this.font, t.name, x + PAD + 9, ry + 5, config.enabled ? TEXT : MUTED, false);
            g.drawString(this.font, t.info, x + PAD + 9, ry + 16, MUTED, false);
            drawSwitch(g, t, x + W - PAD - 34, ry + 7, step, config.enabled);
            if (t.key != null) {
                drawKey(g, t.key, x + W - PAD - 40 - keyWidth(t.key), ry + 7, mx, my);
            }
        }

        // Regler
        for (int i = 0; i < sliders.size(); i++) {
            Slider s = sliders.get(i);
            int sx = sliderX(i);
            int sy = sliderY();
            int sw = sliderWidth();
            round(g, sx, sy, sw, 32, CARD);
            g.drawString(this.font, s.name, sx + 9, sy + 6, TEXT, false);
            String value = s.get.getAsInt() + (s.name.equals("Pops") ? "x" : " T");
            g.drawString(this.font, value, sx + sw - 9 - this.font.width(value), sy + 6, MUTED, false);
            int track = sw - 18;
            int fill = Math.round(track * (s.get.getAsInt() - s.min) / (float) (s.max - s.min));
            g.fill(sx + 9, sy + 22, sx + 9 + track, sy + 24, TRACK);
            g.fill(sx + 9, sy + 22, sx + 9 + fill, sy + 24, ACCENT);
            round(g, sx + 9 + fill - 3, sy + 20, 6, 6, TEXT);
        }

        // Fußzeile
        String hint = listening == null ? "Menü-Taste" : "Taste drücken - Esc bricht ab, Entf löscht";
        g.drawString(this.font, hint, x + PAD + 2, footerY() + 3, MUTED, false);
        KeyMapping gui = AppelModClient.guiKey;
        drawKey(g, gui, x + W - PAD - keyWidth(gui), footerY(), mx, my);
    }

    private void drawSwitch(GuiGraphics g, Toggle t, int x, int y, float step, boolean bright) {
        float goal = t.get.getAsBoolean() ? 1 : 0;
        t.anim += Math.max(-step, Math.min(step, goal - t.anim));
        float eased = t.anim * t.anim * (3 - 2 * t.anim);
        round(g, x, y, 26, 14, mix(TRACK, bright ? ACCENT : 0xFF4A5080, eased));
        round(g, x + 2 + Math.round(12 * eased), y + 2, 10, 10, bright ? TEXT : MUTED);
    }

    private void drawKey(GuiGraphics g, KeyMapping key, int x, int y, int mx, int my) {
        int w = keyWidth(key);
        boolean hot = key == listening || inside(mx, my, x, y, w, 14);
        round(g, x, y, w, 14, hot ? ACCENT : TRACK);
        String text = keyText(key);
        g.drawString(this.font, text, x + (w - this.font.width(text)) / 2, y + 3, TEXT, false);
    }

    /** Rechteck mit abgerundeten Ecken, ohne Überlappung (wichtig bei Transparenz). */
    private static void round(GuiGraphics g, int x, int y, int w, int h, int color) {
        if (w < 5 || h < 5) {
            g.fill(x, y, x + w, y + h, color);
            return;
        }
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    private static int mix(int a, int b, float t) {
        int result = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int ca = a >>> shift & 255;
            int cb = b >>> shift & 255;
            result |= Math.round(ca + (cb - ca) * t) << shift;
        }
        return result;
    }

    // ---- Eingaben ----

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }
        listening = null;
        int x = left();
        if (inside(mx, my, x + W - PAD - 60, top() + 7, 60, 22)) {
            flip(master);
            return true;
        }
        for (int i = 0; i < toggles.size(); i++) {
            Toggle t = toggles.get(i);
            int ry = rowY(i);
            if (t.key != null && inside(mx, my, x + W - PAD - 40 - keyWidth(t.key), ry + 7, keyWidth(t.key), 14)) {
                listening = t.key;
                return true;
            }
            if (inside(mx, my, x + PAD, ry, W - 2 * PAD, ROW)) {
                flip(t);
                return true;
            }
        }
        for (int i = 0; i < sliders.size(); i++) {
            if (inside(mx, my, sliderX(i), sliderY(), sliderWidth(), 32)) {
                dragging = sliders.get(i);
                drag(mx);
                return true;
            }
        }
        KeyMapping gui = AppelModClient.guiKey;
        if (inside(mx, my, x + W - PAD - keyWidth(gui), footerY(), keyWidth(gui), 14)) {
            listening = gui;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging != null) {
            drag(event.x());
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null) {
            dragging = null;
            config.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (listening != null) {
            if (event.key() == InputConstants.KEY_DELETE) {
                bind(InputConstants.UNKNOWN);
            } else if (event.key() != InputConstants.KEY_ESCAPE) {
                bind(InputConstants.Type.KEYSYM.getOrCreate(event.key()));
            }
            listening = null;
            return true;
        }
        if (AppelModClient.guiKey.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    private void bind(InputConstants.Key key) {
        // Die Menü-Taste darf nicht leer sein, sonst käme man nicht mehr ins Menü.
        if (listening == AppelModClient.guiKey && key == InputConstants.UNKNOWN) {
            return;
        }
        listening.setKey(key);
        KeyMapping.resetMapping();
        this.minecraft.options.save();
    }

    private void flip(Toggle t) {
        t.flip.run();
        config.save();
    }

    private void drag(double mx) {
        int start = sliderX(sliders.indexOf(dragging)) + 9;
        double part = Math.max(0, Math.min(1, (mx - start) / (sliderWidth() - 18)));
        dragging.set.accept((int) Math.round(dragging.min + part * (dragging.max - dragging.min)));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
