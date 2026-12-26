package sk.giveaway;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Stav giveaway. Bezi dalej aj ked zavries GUI. */
public final class Giveaway {
    public enum Phase { SETUP, JOINING, PLAYING, DONE }

    public static final long PLAY_MS = 14000;
    public static volatile Game game = Game.WHEEL;
    public static volatile Phase phase = Phase.SETUP;
    public static volatile String channel = "", prize = "", seconds = "60", winner = "";
    public static final Set<String> players = new LinkedHashSet<>();
    public static final List<String> finalists = new ArrayList<>();
    public static volatile long endsAt, playStart;
    private static final Random RANDOM = new Random();

    public static void start() {
        int time;
        try {
            time = Integer.parseInt(seconds.trim());
        } catch (NumberFormatException e) {
            time = 60;
        }
        players.clear();
        finalists.clear();
        winner = "";
        Fx.stop();
        endsAt = System.currentTimeMillis() + Math.max(5, Math.min(time, 3600)) * 1000L;
        phase = Phase.JOINING;
    }

    public static void join(String user) {
        if (phase == Phase.JOINING) players.add(user);
    }

    public static void tick() {
        Fx.update();
        long now = System.currentTimeMillis();
        if (phase == Phase.JOINING && now >= endsAt) draw();
        if (phase == Phase.PLAYING && now - playStart >= PLAY_MS) {
            phase = Phase.DONE;
            Fx.start();
        }
    }

    /** Vyherca je nahodny; animacia ho len ukaze. */
    public static void draw() {
        if (players.isEmpty()) {
            phase = Phase.SETUP;
            return;
        }
        List<String> all = new ArrayList<>(players);
        Collections.shuffle(all, RANDOM);
        winner = all.get(0);
        finalists.clear();
        finalists.addAll(all.subList(0, Math.min(all.size(), game.max)));
        Collections.shuffle(finalists, RANDOM);
        Winner.seed = RANDOM.nextLong();
        Winner.index = finalists.indexOf(winner);
        playStart = System.currentTimeMillis();
        phase = Phase.PLAYING;
    }

    public static void reset() {
        phase = Phase.SETUP;
        players.clear();
        Fx.stop();
    }
}
