package entox.auction;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

/** Entox_ explains the mod, page by page. */
public class Tutorial {
    private static final String[][] PAGES = {
        {"Willkommen!", "Hi, ich bin Entox_!", "Ich zeige dir kurz, wie alles geht.", "Mit K öffnest du das Menü."},
        {"1. Item wählen", "Wähle Auktion oder Giveaway.", "Klick links ein Item an. Du kannst suchen", "oder auf dein Inventar umschalten."},
        {"2. Einstellen & Start", "Trag Anzahl und Dauer ein.", "Bei Auktionen auch Mindestgebot und", "Sofortkauf. Dann auf STARTEN."},
        {"3. Auktion", "Spieler zahlen dir mit /pay.", "Alle Zahlungen werden addiert.", "Wer die höchste Summe hat, gewinnt."},
        {"4. Giveaway", "Mitmachen ist kostenlos:", "/msg DeinName !join", "Am Ende entscheidet der Zufall."},
        {"5. Fertig!", "Den Gewinn übergibst du selbst.", "Farben, Sounds und Ansagen: Optionen.", "Mit dem ?-Knopf siehst du mich wieder."},
    };
    public static final int COUNT = PAGES.length;
    private static ItemStack head;

    private static ItemStack head() {
        if (head == null) {
            head = new ItemStack(Items.PLAYER_HEAD);
            head.set(DataComponents.PROFILE, ResolvableProfile.createUnresolved("Entox_"));
        }
        return head;
    }

    public static void draw(GuiGraphicsExtractor g, Font font, int px, int py, int pw, long since) {
        int accent = AuctionMod.config.accentColor();
        int page = AuctionScreen.page;
        String[] p = PAGES[page];
        Fx.floating(g, head(), px + 42, py + 68, 3.5f, accent);
        g.centeredText(font, "Entox_", px + 42, py + 108, accent);

        Fx.round(g, px + 84, py + 28, pw - 92, 82, accent);
        Fx.round(g, px + 85, py + 29, pw - 94, 80, 0xF01A1A26);
        g.fill(px + 78, py + 62, px + 84, py + 68, accent);
        Fx.text(g, font, p[0], px + 92, py + 36, 1.3f, accent);
        int letters = (int) ((System.currentTimeMillis() - since) / 18);
        for (int i = 1; i < p.length; i++) {
            int n = Math.max(0, Math.min(p[i].length(), letters));
            g.text(font, font.plainSubstrByWidth(p[i].substring(0, n), pw - 108), px + 92, py + 40 + i * 16, 0xFFFFFFFF);
            letters -= p[i].length();
        }
        demo(g, font, px + 8, py + 118, pw - 16, page, accent);
        for (int i = 0; i < COUNT; i++) {
            Fx.round(g, px + pw / 2 - COUNT * 6 + i * 12, py + 180, 8, 7, i == page ? accent : 0xFF404050);
        }
    }

    /** Animated example below the text. */
    private static void demo(GuiGraphicsExtractor g, Font font, int x, int y, int w, int page, int accent) {
        long t = System.currentTimeMillis();
        int cx = x + w / 2;
        Fx.round(g, x, y, w, 56, 0x66000000);
        ItemStack[] items = {new ItemStack(Items.DIAMOND), new ItemStack(Items.NETHERITE_INGOT), new ItemStack(Items.ELYTRA),
                new ItemStack(Items.TOTEM_OF_UNDYING), new ItemStack(Items.ENCHANTED_GOLDEN_APPLE)};
        int step = (int) (t / 900 % 5);
        if (page == 1) {
            for (int i = 0; i < 5; i++) {
                Fx.round(g, cx - 62 + i * 25, y + 17, 22, 22, i == step ? accent : 0x44FFFFFF);
                g.item(items[i], cx - 59 + i * 25, y + 20);
            }
        } else if (page == 2) {
            String[] rows = {"Anzahl: 1", "Dauer: 120s", "Mindestgebot: 1000"};
            for (int i = 0; i < 3; i++) g.text(font, rows[i], x + 16, y + 9 + i * 15, 0xFFCCCCCC);
            Fx.round(g, x + w - 110, y + 19, 96, 18, t / 400 % 2 == 0 ? accent : 0xFF333344);
            g.centeredText(font, "▶ STARTEN", x + w - 62, y + 24, 0xFFFFFFFF);
        } else if (page == 3) {
            long grow = t / 100 % 50 * 100;
            g.text(font, "#1  Spieler_A", x + 16, y + 14, 0xFFFFD700);
            g.text(font, AuctionMod.config.money(5000 + grow), x + w - 90, y + 14, 0xFFFFD700);
            g.text(font, "#2  Spieler_B", x + 16, y + 32, 0xFFC0C0C0);
            g.text(font, AuctionMod.config.money(4000), x + w - 90, y + 32, 0xFFC0C0C0);
        } else if (page == 4) {
            String[] names = {"Spieler_A", "Spieler_B", "Spieler_C", "Spieler_D", "Spieler_E"};
            g.centeredText(font, "Ziehung...", cx, y + 10, 0xFFAAAAAA);
            Fx.text(g, font, "» " + names[(int) (t / 150 % 5)] + " «", cx - 50, y + 27, 1.5f, accent);
        } else {
            Fx.floating(g, items[step], cx, y + 28, 2f, accent);
        }
    }
}
