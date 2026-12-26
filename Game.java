package sk.giveaway;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;

/** Vsetky druhy giveawayov a ich animacie. */
public enum Game {
    WHEEL("Spin the Wheel", 16),
    STAND("Last to Stand", 24),
    HORSE("Horse Racing", 8),
    BOAT("Boat Racing", 8),
    COIN("Coin Flip", 2),
    DICE("Dice Duel", 16),
    BUTTON("The Button", 24),
    CHEST("Pick a Chest", 12);

    public final String title;
    public final int max;
    private static final int[] COLORS = {0xFFFFD700, 0xFFFF5555, 0xFF55FF55, 0xFF55AAFF, 0xFFFF55FF, 0xFFFFFFFF};

    Game(String title, int max) { this.title = title; this.max = max; }

    public void render(GuiGraphicsExtractor g, Font font, int cx, int cy, float t, List<String> f, int win) {
        int n = Math.max(1, f.size());
        int winner = Math.max(0, win);
        switch (this) {
            case WHEEL -> {
                double eased = 1 - Math.pow(1 - t, 3);
                int active = (int) Math.floor(eased * (n * 6 + winner)) % n;
                int r = Math.max(50, cy - 55);
                for (int i = 0; i < n; i++) {
                    double a = 2 * Math.PI * i / n - Math.PI / 2;
                    int x = cx + (int) (Math.cos(a) * r * 1.6), y = cy + (int) (Math.sin(a) * r);
                    int w = font.width(f.get(i)) / 2 + 6;
                    pot(g, font, f.get(i), x - w, y - 4, w * 2, 16, i == active ? 0xFFE0A000 : 0xAA333355);
                }
                g.centeredText(font, f.get(active), cx, cy, 0xFFFFFF55);
            }
            case STAND -> {
                List<Integer> order = new ArrayList<>();
                for (int i = 0; i < n; i++) if (i != winner) order.add(i);
                int out = (int) Math.floor(t * order.size());
                for (int i = 0; i < n; i++) {
                    boolean dead = order.subList(0, out).contains(i);
                    int x = cx - 155 + (i % 3) * 105, y = 32 + (i / 3) * 18;
                    pot(g, font, dead ? "x " + f.get(i) : f.get(i), x, y, 100, 15,
                            dead ? 0xAA661111 : 0xAA116611);
                }
            }
            case HORSE, BOAT -> {
                boolean boat = this == BOAT;
                int left = cx - 150, right = cx + 150;
                for (int i = 0; i < n; i++) {
                    int y = 28 + i * 20;
                    double end = i == winner ? 1 : 0.72 + (i * 7 % n) * 0.2 / n;
                    double p = end * t + Math.sin(t * 12 + i * 2) * 0.07 * Math.sin(Math.PI * t);
                    p = Math.max(0, Math.min(i == winner ? 1 : 0.96, p));
                    int x = left + (int) (p * 286);
                    g.fill(left, y, right, y + 17, boat ? 0xAA1D4E89 : 0xAA5A3D1E);
                    g.fill(right - 2, y, right, y + 17, 0xFFFFFFFF);
                    if (boat) {
                        g.fill(x, y + 9, x + 14, y + 14, 0xFFB5763A);
                        g.fill(x + 6, y + 2, x + 8, y + 9, 0xFFFFFFFF);
                    } else {
                        g.fill(x, y + 6, x + 10, y + 12, 0xFFC68642);
                        g.fill(x + 9, y + 2, x + 13, y + 8, 0xFFC68642);
                        g.fill(x + 1, y + 12, x + 3, y + 16, 0xFF3B2410);
                        g.fill(x + 8, y + 12, x + 10, y + 16, 0xFF3B2410);
                    }
                    g.text(font, f.get(i), left + 18, y + 1, 0xFFFFFFFF);
                }
            }
            case COIN -> {
                String a = f.get(0), b = n > 1 ? f.get(1) : "-";
                int r = 46, y = cy - 40;
                int spins = 5;
                boolean faceA = (t < 1 ? Math.floor(t * spins * 2) % 2 == 0 : winner == 0);
                g.fill(cx - r, y, cx + r, y + r * 2, 0xFFB8860B);
                g.fill(cx - r + 4, y + 4, cx + r - 4, y + r * 2 - 4, 0xFFFFD700);
                g.centeredText(font, faceA ? "A" : "B", cx, y + r - 12, 0xFF7A4B00);
                g.centeredText(font, faceA ? a : b, cx, y + r * 2 + 14, 0xFFFFFFFF);
                g.centeredText(font, (faceA ? b : a) + " - druha strana", cx, y + r * 2 + 30, 0xFF888888);
            }
            case DICE -> {
                int cell = Math.max(22, Math.min(40, 150 / (int) Math.sqrt(n)));
                int cols = Math.max(1, Math.min(6, (int) Math.ceil(Math.sqrt(n))));
                for (int i = 0; i < n; i++) {
                    int x = cx - cols * cell / 2 + (i % cols) * cell;
                    int y = 30 + (i / cols) * cell;
                    boolean hot = t > 0.4 && i == winner;
                    int face = 1 + Helper.pick(6, i * 31L + (long) (t * 8));
                    die(g, font, x, y, cell - 4, face, hot ? 0xFFFFFFFF : 0xFFDDDDDD);
                    if (hot) g.text(font, f.get(i), x, y + cell, 0xFFFFD700);
                }
            }
            case BUTTON -> {
                int r = 34;
                boolean pressed = t > 0.55;
                int bx = cx - r, by = cy - r - 10;
                g.fill(bx - 6, by + r * 2 - 6, bx + r * 2 + 6, by + r * 2 + 6, 0xFF333333);
                g.fill(bx, pressed ? by + 5 : by, bx + r * 2, by + r * 2, pressed ? 0xFF88CC44 : 0xFFCC3333);
                g.centeredText(font, pressed ? "STLACENE" : "STLAC!", cx, by + r - 4, 0xFFFFFFFF);
                int alive = (int) Math.round(n * (1 - t));
                g.centeredText(font, "Zostava: " + Math.max(1, alive) + " / " + n, cx, by + r * 2 + 20, 0xFFFFFFFF);
                for (int i = 0; i < n; i++) {
                    boolean out = i >= Math.max(1, alive);
                    Helper.head(g, f.get(i), cx - 150 + (i % 12) * 25, by + r * 2 + 38 + (i / 12) * 24, 16);
                    if (out && t > 0.55) g.fill(cx - 150 + (i % 12) * 25, by + r * 2 + 38 + (i / 12) * 24,
                            cx - 150 + (i % 12) * 25 + 16, by + r * 2 + 54 + (i / 12) * 24, 0x99FF0000);
                }
            }
            case CHEST -> {
                int k = Math.min(3, n);
                int spot = Helper.pick(k, Winner.seed);
                for (int i = 0; i < k; i++) {
                    int x = cx - 160 + i * 115, y = cy - 30;
                    boolean open = t > 0.7 && i == spot;
                    g.fill(x, y + 14, x + 100, y + 60, 0xFF6B4A16);
                    g.fill(x, open ? y - 12 : y, x + 100, y + 16, 0xFF8B6231);
                    g.fill(x + 44, y + 6, x + 56, y + 22, 0xFFFFD700);
                    g.centeredText(font, open ? "PRAZDNE" : "CHEST " + (i + 1), x + 50, y + 32, 0xFFFFFFFF);
                }
                if (t > 0.7) g.centeredText(font, "Vyherca: " + f.get(winner), cx, cy + 44, 0xFFFFD700);
            }
        }
    }

    private static void pot(GuiGraphicsExtractor g, Font font, String label, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
        Helper.head(g, label, x + 2, y + 1, 13);
        g.text(font, label, x + 18, y + 4, 0xFFFFFFFF);
    }

    private static void die(GuiGraphicsExtractor g, Font font, int x, int y, int size, int face, int color) {
        g.fill(x, y, x + size, y + size, color);
        int c = 0xFF222222;
        int s = size / 6;
        int mid = x + size / 2;
        int midY = y + size / 2;
        if (face == 1 || face == 3 || face == 5) g.fill(mid - s / 2, midY - s / 2, mid + s / 2, midY + s / 2, c);
        if (face >= 2) {
            g.fill(x + s, y + s, x + s * 2, y + s * 2, c);
            g.fill(x + size - s * 2, y + size - s * 2, x + size - s, y + size - s, c);
        }
        if (face >= 4) {
            g.fill(x + size - s * 2, y + s, x + size - s, y + s * 2, c);
            g.fill(x + s, y + size - s * 2, x + s * 2, y + size - s, c);
        }
        if (face == 6) {
            g.fill(x + s, midY - s / 2, x + s * 2, midY + s / 2, c);
            g.fill(x + size - s * 2, midY - s / 2, x + size - s, midY + s / 2, c);
        }
    }
}
