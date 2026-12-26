package entox.auction;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** Drawing helpers: rounded shapes, scaled text, floating item. */
public class Fx {
    public static void round(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 3, y, x + w - 3, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        g.fill(x, y + 3, x + w, y + h - 3, color);
        g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        g.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    public static void text(GuiGraphicsExtractor g, Font font, String s, int x, int y, float scale, int color) {
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate((float) x, (float) y);
        pose.scale(scale, scale);
        g.text(font, s, 0, 0, color);
        pose.popMatrix();
    }

    /** Item that hovers up and down with a pulsing glow and orbiting sparks. */
    public static void floating(GuiGraphicsExtractor g, ItemStack item, int cx, int cy, float scale, int accent) {
        long t = System.currentTimeMillis();
        int rgb = accent & 0x00FFFFFF;
        int r = (int) (8 * scale + 2 * Math.sin(t / 250.0));
        round(g, cx - r - 4, cy - r - 4, 2 * r + 8, 2 * r + 8, 0x22000000 | rgb);
        round(g, cx - r, cy - r, 2 * r, 2 * r, 0x44000000 | rgb);
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate((float) cx, (float) (cy + Math.sin(t / 350.0) * 2.5 * scale));
        pose.scale(scale, scale);
        g.item(item, -8, -8);
        pose.popMatrix();
        for (int i = 0; i < 5; i++) {
            double angle = t / 600.0 + i * Math.PI * 2 / 5;
            int x = cx + (int) (Math.cos(angle) * (r + 3));
            int y = cy + (int) (Math.sin(angle) * (r + 3) * 0.6);
            g.fill(x, y, x + 2, y + 2, i % 2 == 0 ? 0xFFFFFFFF : accent);
        }
    }

    /** Big card: what is being offered, leader and time bar. */
    public static void showcase(GuiGraphicsExtractor g, Font font, int x, int y, int w) {
        Config c = AuctionMod.config;
        int accent = c.accentColor();
        round(g, x, y, w, 64, accent);
        round(g, x + 1, y + 1, w - 2, 62, 0xF012121C);
        floating(g, Auction.item, x + 33, y + 31, 2.5f, accent);
        int tx = x + 66, tw = w - 74;
        g.text(font, Auction.giveaway ? "GIVEAWAY" : "JETZT IN DER AUKTION", tx, y + 6, accent);
        String name = Auction.amount + "x " + Auction.item.getHoverName().getString();
        text(g, font, font.plainSubstrByWidth(name, (int) (tw / 1.4f)), tx, y + 18, 1.4f, 0xFFFFFFFF);
        String info;
        if (Auction.revealing()) info = "Ziehung: " + Auction.spinName;
        else if (Auction.giveaway) info = Auction.entrants.size() + " Teilnehmer";
        else if (Auction.ranking().isEmpty()) info = "Ab " + c.money(c.minBid);
        else info = "Vorne: " + Auction.ranking().get(0).getKey() + " " + c.money(Auction.ranking().get(0).getValue());
        g.text(font, font.plainSubstrByWidth(info, tw), tx, y + 34, 0xFFCCCCCC);
        int left = Auction.secondsLeft();
        String time = left / 60 + ":" + String.format("%02d", left % 60);
        int bar = tw - font.width(time) - 6;
        float part = Math.min(1f, Math.max(0f, (Auction.endsAt - System.currentTimeMillis()) / (Math.max(5, c.duration) * 1000f)));
        round(g, tx, y + 49, bar, 7, 0xFF303040);
        if (Auction.running && part * bar >= 6) round(g, tx, y + 49, (int) (bar * part), 7, left <= 10 ? 0xFFFF4444 : accent);
        g.text(font, time, tx + bar + 6, y + 49, left <= 10 && System.currentTimeMillis() / 300 % 2 == 0 ? 0xFFFF4444 : 0xFFFFFFFF);
    }
}
