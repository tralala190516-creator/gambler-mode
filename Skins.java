package sk.giveaway;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * Hlavy hracov zo skinu.
 *
 * Minecraft od 1.20.2 stahuje skiny priamo z sessionserver.mojang.com. Tento mod ide tou
 * istou cestou, aby obrazok sedel s tym, co vidis v hre. Stiahnuty skin sa ulozi do
 * .minecraft/sgiveaway/skins/<meno>.png, takze druhykrat sa uz iba nacita z disku a funguje
 * aj ked je hrac offline.
 */
public final class Skins {
    private static final ExecutorService POOL = Executors.newFixedThreadPool(3);
    private static final Map<String, Identifier> READY = new HashMap<>();
    private static final Map<String, Boolean> LOADING = new HashMap<>();

    /** Hotova hlava, null ked sa este nacitava. */
    public static Identifier get(String name) {
        String key = name.toLowerCase();
        Identifier done = READY.get(key);
        if (done != null) return done;
        if (LOADING.containsKey(key)) return null;

        Path cached = dir().resolve(key + ".png");
        if (Files.isRegularFile(cached)) {
            try {
                register(key, Files.readAllBytes(cached));
                return READY.get(key);
            } catch (IOException e) {
                // pokazeny subor, skusime ho stiahnut znova
            }
        }
        LOADING.put(key, Boolean.TRUE);
        POOL.submit(() -> {
            try {
                byte[] uuid = lookupUuid(name);
                byte[] png = uuid == null ? null : downloadSkin(uuid);
                if (png != null) {
                    Files.createDirectories(dir());
                    Files.write(cached, png);
                    Minecraft.getInstance().execute(() -> register(key, png));
                }
            } catch (Exception e) {
                // offline alebo server neodpoveda: meno zostane bez hlavy
            } finally {
                LOADING.remove(key);
            }
        });
        return null;
    }

    private static Path dir() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("sgiveaway").resolve("skins");
    }

    private static void register(String key, byte[] png) {
        try {
            NativeImage image = NativeImage.read(new ByteArrayInputStream(png));
            Identifier id = Identifier.fromNamespaceAndPath("sgiveaway", "skin/" + key);
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, image));
            READY.put(key, id);
        } catch (Exception e) {
            READY.put(key, null);
        }
    }

    private static byte[] lookupUuid(String name) throws IOException {
        HttpURLConnection c = open("https://api.mojang.com/users/profiles/minecraft/" + name);
        if (c.getResponseCode() != 200) return null;
        String body = new String(c.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        JsonObject json = JsonParser.parseString(body).getAsJsonObject();
        return Helper.hexToBytes(json.get("id").getAsString());
    }

    private static byte[] downloadSkin(byte[] uuid) throws IOException {
        HttpURLConnection c = open("https://sessionserver.mojang.com/session/minecraft/profile/"
                + Helper.bytesToHex(uuid));
        if (c.getResponseCode() != 200) return null;
        String body = new String(c.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        JsonObject json = JsonParser.parseString(body).getAsJsonObject();
        String encoded = json.getAsJsonArray("properties").get(0).getAsJsonObject().get("value").getAsString();
        String decoded = new String(java.util.Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
        String url = JsonParser.parseString(decoded).getAsJsonObject()
                .getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
        HttpURLConnection skin = open(url);
        if (skin.getResponseCode() != 200) return null;
        try (InputStream in = skin.getInputStream()) {
            return in.readAllBytes();
        }
    }

    private static HttpURLConnection open(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) URI.create(url).toURL().openConnection();
        c.setConnectTimeout(5000);
        c.setReadTimeout(5000);
        return c;
    }
}
