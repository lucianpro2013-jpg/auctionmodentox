package entox.auction;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static final int[] COLORS = {0xFFFFAA00, 0xFFFF5555, 0xFF55FF55, 0xFF55FFFF, 0xFF5599FF, 0xFFAA55FF, 0xFFFF55CC, 0xFFFFFFFF};
    public static final String[] COLOR_NAMES = {"Gold", "Rot", "Grün", "Türkis", "Blau", "Lila", "Pink", "Weiß"};
    public static final int[] BACKGROUNDS = {0x101018, 0x1A0F24, 0x0B1A2A, 0x102014, 0x240E0E, 0x000000};
    public static final String[] BG_NAMES = {"Nacht", "Violett", "Marine", "Wald", "Weinrot", "Schwarz"};

    public int accent = 0, background = 0, opacity = 90;
    public int duration = 120, antiSnipe = 10, hudCorner = 1, leaderboardSize = 8;
    public long minBid = 1000, buyNow = 0;
    public boolean hud = true, sounds = true, announce = true, announceLeader = true, countdown = true;
    public String currency = "$", title = "ENTOX AUCTION", prefix = "[Auktion]";
    public String pattern = "^(?<name>\\.?[A-Za-z0-9_]{3,16}) (?:paid you|hat dir) \\$?(?<amount>[0-9][0-9.,]*[kKmMbB]?)\\$?(?: gezahlt| bezahlt| überwiesen)?\\.?$";
    public String keyword = "!join";
    public int winners = 1, reminder = 30;
    public boolean banner = true, tutorialDone = false;
    public String dmPattern = "^(?=(?:From|Von) |\\[?\\.?\\w+ ?(?:->|→|➡)|\\.?\\w+ (?:whispers|flüstert))(?:(?:From|Von) (?:\\[[^\\]]*\\] ?)?|\\[)?(?<name>\\.?[A-Za-z0-9_]{3,16})(?: whispers to you| flüstert dir(?: zu)?| ?(?:->|→|➡) ?(?:[Mm]e|[Yy]ou|[Dd]ir|[Mm]ir|[Dd]u|MIR|DIR))?\\]?\\s*:?\\s*(?<text>.+)$";
    public String refundCommand = "pay {name} {amount}";

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("entoxauction.json");
    }

    public static Config load() {
        try {
            Config c = new GsonBuilder().create().fromJson(Files.readString(file()), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) { }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int accentColor() { return COLORS[Math.floorMod(accent, COLORS.length)]; }
    public int backgroundColor() { return (opacity * 255 / 100) << 24 | BACKGROUNDS[Math.floorMod(background, BACKGROUNDS.length)]; }
    public String money(long v) { return String.format(java.util.Locale.GERMANY, "%,d", v) + currency; }
}
