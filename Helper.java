package sk.giveaway;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** Male pomocky, aby hlavny kod zostal citatelny. */
public final class Helper {
    private Helper() { }

    private static final int FACE = 8;
    private static final int HAT = 40;

    /** Hlava hraca (tvár + druha vrstva) alebo farebny stvorec, ked skin este nemame. */
    public static void head(GuiGraphicsExtractor g, String name, int x, int y, int size) {
        Identifier skin = Skins.get(name);
        if (skin == null) {
            g.fill(x, y, x + size, y + size, colorFor(name));
            return;
        }
        g.blitSprite(skin, FACE, FACE, 0, 8, 8, x, y, size, size);
        g.blitSprite(skin, FACE, FACE, HAT, 8, 8, x, y, size, size);
    }

    public static int colorFor(String name) {
        int h = Math.abs(name.hashCode());
        int r = 70 + (h & 0x7F);
        int gr = 70 + ((h >> 8) & 0x7F);
        int b = 70 + ((h >> 16) & 0x7F);
        return 0xFF000000 | (r << 16) | (gr << 8) | b;
    }

    public static byte[] hexToBytes(String hex) {
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    public static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    /** Nahodne cislo 0..n-1; rovnaka hodnota pre rovnake semeno. */
    public static int pick(int n, long seed) {
        long x = seed * 6364136223846793005L + 1442695040888963407L;
        x ^= x >>> 33;
        x *= 0xff51afd7ed558ccdL;
        x ^= x >>> 33;
        return (int) Math.floorMod(x, n);
    }
}
