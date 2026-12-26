package sk.giveaway;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Animacie nad vyhercom: konfety, zvacsenie mena a blikanie. */
public final class Fx {
    private static final long WIN_MS = 3000;
    private static final List<Confetti> CONFETTI = new ArrayList<>();
    private static long start;
    private static boolean running;
    private static final Random RANDOM = new Random();

    private static class Confetti {
        float x, y, vy, vx, spin;
        int color;
    }

    public static void stop() {
        running = false;
        CONFETTI.clear();
    }

    public static void start() {
        start = System.currentTimeMillis();
        running = true;
        CONFETTI.clear();
        for (int i = 0; i < 90; i++) {
            Confetti c = new Confetti();
            c.x = RANDOM.nextFloat();
            c.y = -RANDOM.nextFloat();
            c.vy = 0.15f + RANDOM.nextFloat() * 0.25f;
            c.vx = (RANDOM.nextFloat() - 0.5f) * 0.08f;
            c.spin = RANDOM.nextFloat() * 6.28f;
            c.color = COLORS[RANDOM.nextInt(COLORS.length)];
            CONFETTI.add(c);
        }
    }

    private static final int[] COLORS = {0xFFFFD700, 0xFFFF5555, 0xFF55FF55, 0xFF55AAFF, 0xFFFF55FF, 0xFFFFFFFF};

    public static float progress() {
        if (!running) return 0;
        return Math.min(1, (System.currentTimeMillis() - start) / (float) WIN_MS);
    }

    public static boolean active() {
        return running && progress() < 1;
    }

    public static void update() {
        if (!active()) {
            running = false;
            CONFETTI.clear();
            return;
        }
        for (Confetti c : CONFETTI) {
            c.y += c.vy * 0.02f;
            c.x += c.vx * 0.02f;
            c.spin += 0.12f;
            if (c.y > 1.1f) {
                c.y = -0.05f;
                c.x = RANDOM.nextFloat();
            }
        }
    }

    public static void render(GuiGraphicsExtractor g, int width, int height) {
        if (!active()) return;
        for (Confetti c : CONFETTI) {
            int x = (int) (c.x * width);
            int y = (int) (c.y * height);
            int w = 3 + (int) (Math.abs(Math.cos(c.spin)) * 3);
            g.fill(x, y, x + w, y + 4, c.color);
        }
    }

    /** Velke blikajuce meno vyhercu v strede. */
    public static void banner(GuiGraphicsExtractor g, String winner, String prize, int width, int height, net.minecraft.client.gui.Font font) {
        int cx = width / 2;
        int cy = height / 2;
        float p = progress();
        float scale = 1 + (float) Math.sin(Math.PI * Math.min(1, p * 2)) * 0.6f;
        int color = (System.currentTimeMillis() / 120) % 2 == 0 ? 0xFFFFD700 : 0xFFFFFFFF;

        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(scale, scale);
        g.centeredText(font, "VYHRAL: " + winner, 0, 0, color);
        g.pose().popMatrix();
        g.centeredText(font, prize, cx, cy + 24, 0xFFFFFFFF);
    }
}
