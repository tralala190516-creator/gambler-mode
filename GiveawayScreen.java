package sk.giveaway;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class GiveawayScreen extends Screen {
    private Giveaway.Phase shown;

    public GiveawayScreen() { super(Component.literal("Giveaways")); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        shown = Giveaway.phase;
        int cx = width / 2;
        if (shown == Giveaway.Phase.SETUP) {
            Giveaway.Game[] all = Giveaway.Game.values();
            for (int i = 0; i < all.length; i++) {
                Giveaway.Game g = all[i];
                String label = (g == Giveaway.game ? "> " : "") + g.title;
                button(label, cx - 156 + (i % 3) * 106, 26 + (i / 3) * 22, 102,
                        () -> { Giveaway.game = g; rebuildWidgets(); });
            }
            field(cx, 100, Giveaway.channel, v -> Giveaway.channel = v);
            field(cx, 124, Giveaway.prize, v -> Giveaway.prize = v);
            field(cx, 148, Giveaway.seconds, v -> Giveaway.seconds = v);
            button("Pripojit Twitch", cx - 156, 176, 150, () -> TwitchChat.connect(Giveaway.channel));
            button("START GIVEAWAY", cx + 6, 176, 150, () -> { Giveaway.start(); rebuildWidgets(); });
        } else if (shown == Giveaway.Phase.JOINING) {
            button("Losovat hned", cx - 156, height - 30, 150, Giveaway::draw);
            button("Zrusit", cx + 6, height - 30, 150, Giveaway::reset);
        } else if (shown == Giveaway.Phase.DONE) {
            button("Losovat znova", cx - 156, height - 30, 150, Giveaway::draw);
            button("Novy giveaway", cx + 6, height - 30, 150, Giveaway::reset);
        }
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 20).build());
    }

    private void field(int cx, int y, String value, java.util.function.Consumer<String> save) {
        EditBox box = new EditBox(font, cx - 60, y, 212, 20, Component.empty());
        box.setMaxLength(60);
        box.setValue(value);
        box.setResponder(save);
        addRenderableWidget(box);
    }

    @Override
    public void tick() {
        if (shown != Giveaway.phase) rebuildWidgets();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int cx = width / 2;
        g.centeredText(font, "GIVEAWAYS - " + Giveaway.game.title, cx, 10, 0xFFFFD700);
        switch (Giveaway.phase) {
            case SETUP -> {
                g.text(font, "Twitch kanal", cx - 156, 104, 0xFFFFFFFF);
                g.text(font, "Prize", cx - 156, 128, 0xFFFFFFFF);
                g.text(font, "Time (sekundy)", cx - 156, 152, 0xFFFFFFFF);
                g.centeredText(font, TwitchChat.status, cx, 204, 0xFFAAAAAA);
            }
            case JOINING -> {
                long left = Math.max(0, (Giveaway.endsAt - System.currentTimeMillis() + 999) / 1000);
                g.centeredText(font, "Prize: " + Giveaway.prize, cx, 30, 0xFFFFFFFF);
                g.centeredText(font, "Napis !join do chatu   " + left + "s", cx, 46, 0xFF55FF55);
                g.centeredText(font, "Prihlaseni: " + Giveaway.players.size(), cx, 62, 0xFFFFFFFF);
                g.centeredText(font, TwitchChat.status, cx, 76, 0xFFAAAAAA);
                List<String> list = new ArrayList<>(Giveaway.players);
                for (int i = 0; i < list.size(); i++) {
                    int x = cx - 162 + (i % 4) * 84, y = 92 + (i / 4) * 20;
                    Helper.head(g, list.get(i), x, y, 14);
                    g.text(font, trim(list.get(i)), x + 17, y + 3, 0xFFDDDDDD);
                }
            }
            case PLAYING, DONE -> {
                boolean done = Giveaway.phase == Giveaway.Phase.DONE;
                float t = done ? 1 : Math.min(1, (System.currentTimeMillis() - Giveaway.playStart) / (float) Giveaway.PLAY_MS);
                Giveaway.game.render(g, font, cx, height / 2, t, Giveaway.finalists, Winner.index);
                if (!done) {
                    for (String name : Giveaway.players) {
                        // priebežne ukazujeme hlavy vsetkych, aby stream videl kto je v hre
                    }
                }
            }
        }
        if (Giveaway.phase == Giveaway.Phase.DONE) Fx.banner(g, Giveaway.winner, Giveaway.prize, width, height, font);
        Fx.render(g, width, height);
    }

    private String trim(String name) {
        return font.width(name) > 62 ? name.substring(0, Math.min(9, name.length())) : name;
    }
}
