package de.althiderfps;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    private static final int W = 280;
    private static final int H = 200;
    private static final int PAD = 10;
    private static final int BG = 0xF2101218;
    private static final int CARD = 0xFF181B24;
    private static final int HOVER = 0xFF232838;
    private static final int TRACK = 0xFF343948;
    private static final int ACCENT = 0xFF22C58B;
    private static final int TEXT = 0xFFF2F4FA;
    private static final int MUTED = 0xFF8B91A5;

    private record Row(String name, String info, BooleanSupplier on, Runnable flip) {
    }

    private final Config c = AlthiderFps.config;
    private final List<Row> rows = List.of(
            new Row("Ferne Deko ausblenden", "Items, Rahmen, Ständer ab 24 Blöcken",
                    () -> c.hideFarDecoration, () -> c.hideFarDecoration = !c.hideFarDecoration),
            new Row("Partikel komplett aus", "Auch Treffer und Tränke",
                    () -> c.noParticles, () -> c.noParticles = !c.noParticles),
            new Row("FPS anzeigen", "Oben links", () -> c.showFps, () -> c.showFps = !c.showFps),
            new Row("Ping anzeigen", "Neben den FPS", () -> c.showPing, () -> c.showPing = !c.showPing));
    private String status = "Wähle ein Profil";

    public MenuScreen() {
        super(Component.literal("Althider FPS"));
    }

    private int left() {
        return (this.width - W) / 2;
    }

    private int top() {
        return (this.height - H) / 2;
    }

    private int presetX(int i) {
        return left() + PAD + i * 88;
    }

    private int rowY(int i) {
        return top() + 64 + i * 32;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        int x = left();
        int y = top();
        round(g, x, y, W, H, BG);
        round(g, x + PAD, y + 10, 3, 15, ACCENT);
        g.drawString(this.font, "Althider FPS", x + PAD + 9, y + 9, TEXT, false);
        g.drawString(this.font, status, x + PAD + 9, y + 19, MUTED, false);
        String fps = this.minecraft.getFps() + " FPS";
        g.drawString(this.font, fps, x + W - PAD - this.font.width(fps), y + 14, ACCENT, false);

        String[] names = {"Maximal", "Ausgewogen", "Zurück"};
        for (int i = 0; i < 3; i++) {
            boolean usable = i < 2 || Presets.canRestore();
            boolean hover = usable && in(mx, my, presetX(i), y + 36, 84, 20);
            round(g, presetX(i), y + 36, 84, 20, hover ? ACCENT : i == 0 ? 0xFF17805C : TRACK);
            g.drawString(this.font, names[i], presetX(i) + (84 - this.font.width(names[i])) / 2, y + 42,
                    usable ? TEXT : MUTED, false);
        }
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            int ry = rowY(i);
            round(g, x + PAD, ry, W - 2 * PAD, 28, in(mx, my, x + PAD, ry, W - 2 * PAD, 28) ? HOVER : CARD);
            g.drawString(this.font, r.name, x + PAD + 9, ry + 5, TEXT, false);
            g.drawString(this.font, r.info, x + PAD + 9, ry + 16, MUTED, false);
            boolean on = r.on.getAsBoolean();
            int sx = x + W - PAD - 34;
            round(g, sx, ry + 7, 26, 14, on ? ACCENT : TRACK);
            round(g, sx + (on ? 14 : 2), ry + 9, 10, 10, TEXT);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        if (e.button() == 0) {
            for (int i = 0; i < 3; i++) {
                if (in(e.x(), e.y(), presetX(i), top() + 36, 84, 20)) {
                    preset(i);
                    return true;
                }
            }
            for (int i = 0; i < rows.size(); i++) {
                if (in(e.x(), e.y(), left() + PAD, rowY(i), W - 2 * PAD, 28)) {
                    rows.get(i).flip.run();
                    c.save();
                    return true;
                }
            }
        }
        return super.mouseClicked(e, doubleClick);
    }

    private void preset(int i) {
        if (i < 2) {
            Presets.apply(this.minecraft, i == 0);
            status = i == 0 ? "Maximale FPS aktiv" : "Ausgewogen aktiv";
        } else if (Presets.canRestore()) {
            Presets.restore(this.minecraft);
            status = "Alte Einstellungen zurück";
        }
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (AlthiderFps.menuKey.matches(e)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(e);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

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
}
