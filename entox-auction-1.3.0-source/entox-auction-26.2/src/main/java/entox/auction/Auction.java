package entox.auction;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Auction {
    public static ItemStack item = ItemStack.EMPTY;
    public static int amount = 1, round = 0;
    public static boolean running = false;
    public static long endsAt = 0;
    public static String winner = null;
    private static final Map<String, Long> totals = new LinkedHashMap<>();
    private static final Deque<String> outgoing = new ArrayDeque<>();
    private static long lastSend = 0, lastLeaderMsg = 0;
    private static int lastSecond = -1;
    private static long nextReminder = 0;

    public static boolean giveaway = false;
    public static final Set<String> entrants = new LinkedHashSet<>();
    public static final List<String> drawn = new ArrayList<>();
    public static long revealAt = 0, nextSpin = 0;
    public static String spinName = "";
    private static final Random random = new java.security.SecureRandom();

    public static boolean revealing() { return revealAt > 0; }

    public static void start() {
        if (revealing()) return;
        if (item.isEmpty() || running || !outgoing.isEmpty()) return;
        Config c = AuctionMod.config;
        if (giveaway) { entrants.clear(); drawn.clear(); }
        else { totals.clear(); winner = null; }
        round++;
        running = true;
        lastSecond = -1;
        endsAt = System.currentTimeMillis() + Math.max(5, c.duration) * 1000L;
        play(SoundEvents.PLAYER_LEVELUP, 1.4f);
        nextReminder = System.currentTimeMillis() + c.reminder * 1000L;
        if (giveaway) {
            announce("GIVEAWAY: " + amount + "x " + item.getHoverName().getString() + " | " + c.duration
                    + "s | " + c.winners + " Gewinner | Mitmachen (kostenlos): /msg " + Minecraft.getInstance().player.getGameProfile().name() + " " + c.keyword);
            return;
        }
        announce("Runde " + round + ": " + amount + "x " + item.getHoverName().getString()
                + " | " + c.duration + "s | Mindestgebot " + c.money(c.minBid)
                + (c.buyNow > 0 ? " | Sofortkauf " + c.money(c.buyNow) : "")
                + " | /pay " + Minecraft.getInstance().player.getGameProfile().name() + " <Betrag> (wird addiert)");
    }

    public static void finish() {
        if (!running) return;
        running = false;
        Config c = AuctionMod.config;
        if (giveaway) {
            List<String> pool = new ArrayList<>(entrants);
            Collections.shuffle(pool, random);
            drawn.clear();
            drawn.addAll(pool.subList(0, Math.min(Math.max(1, c.winners), pool.size())));
            if (drawn.isEmpty()) announce("Giveaway beendet: keine Teilnehmer.");
            else revealAt = System.currentTimeMillis() + 5000;
            return;
        }
        List<Map.Entry<String, Long>> list = ranking();
        if (!list.isEmpty() && list.get(0).getValue() >= c.minBid) {
            winner = list.get(0).getKey();
            announce(winner + " gewinnt " + amount + "x " + item.getHoverName().getString()
                    + " mit " + c.money(list.get(0).getValue()) + "!");
            play(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1f);
        } else {
            announce("Beendet: niemand hat das Mindestgebot erreicht.");
        }
    }

    public static void cancel() {
        if (!running) return;
        running = false;
        announce((giveaway ? "Giveaway" : "Auktion") + " abgebrochen.");
    }

    /** Sorted by total, highest first. Ties: whoever paid first stays ahead. */
    public static List<Map.Entry<String, Long>> ranking() {
        List<Map.Entry<String, Long>> list = new ArrayList<>(totals.entrySet());
        list.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        return list;
    }

    public static void addPayment(String name, long value) {
        if (!running || giveaway || value <= 0) return;
        Config c = AuctionMod.config;
        String before = ranking().isEmpty() ? null : ranking().get(0).getKey();
        long total = totals.merge(name, value, Long::sum);
        sound();
        if (c.buyNow > 0 && total >= c.buyNow) { finish(); return; }
        long now = System.currentTimeMillis();
        if (c.antiSnipe > 0 && endsAt - now < c.antiSnipe * 1000L) endsAt = now + c.antiSnipe * 1000L;
        String leader = ranking().get(0).getKey();
        if (c.announceLeader && !leader.equals(before) && now - lastLeaderMsg > 4000) {
            lastLeaderMsg = now;
            announce(leader + " führt mit " + c.money(ranking().get(0).getValue()));
        }
    }

    public static void join(String name) {
        if (running && giveaway && entrants.add(name)) play(SoundEvents.NOTE_BLOCK_PLING.value(), 1.2f + random.nextFloat() * 0.6f);
    }

    public static void onMessage(String raw) {
        if (!running) return;
        if (giveaway) {
            try {
                Matcher m = Pattern.compile(AuctionMod.config.dmPattern).matcher(raw.replaceAll("§.", "").trim());
                Minecraft mc = Minecraft.getInstance();
                if (m.find() && m.group("text").trim().equalsIgnoreCase(AuctionMod.config.keyword.trim())
                        && mc.player != null && !m.group("name").equalsIgnoreCase(mc.player.getGameProfile().name())) join(m.group("name"));
            } catch (Exception ignored) { }
            return;
        }
        try {
            Matcher m = Pattern.compile(AuctionMod.config.pattern).matcher(raw.replaceAll("§.", "").trim());
            if (m.find()) addPayment(m.group("name"), parse(m.group("amount")));
        } catch (Exception ignored) { }
    }

    /** Understands 1000, 1,000, 1.000, 1.5K, 2,5M */
    public static long parse(String s) {
        try {
            s = s.trim().toLowerCase(Locale.ROOT);
            long factor = 1;
            if (s.endsWith("k")) factor = 1_000L;
            else if (s.endsWith("m")) factor = 1_000_000L;
            else if (s.endsWith("b")) factor = 1_000_000_000L;
            if (factor > 1) s = s.substring(0, s.length() - 1);
            else s = s.replaceAll("[.,](?=\\d{3}(\\D|$))", "");
            return new BigDecimal(s.replace(',', '.')).multiply(BigDecimal.valueOf(factor)).longValue();
        } catch (Exception e) {
            return 0;
        }
    }

    /** Queues a refund for everyone except the winner. */
    public static void refundLosers() {
        if (running) return;
        for (Map.Entry<String, Long> e : ranking()) {
            if (e.getKey().equals(winner)) continue;
            outgoing.add("/" + AuctionMod.config.refundCommand.replace("{name}", e.getKey()).replace("{amount}", String.valueOf(e.getValue())));
            totals.remove(e.getKey());
        }
    }

    public static int secondsLeft() {
        return running ? (int) Math.max(0, (endsAt - System.currentTimeMillis() + 999) / 1000) : 0;
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null) return;
        if (revealing()) {
            long now = System.currentTimeMillis();
            if (now >= revealAt) {
                revealAt = 0;
                spinName = String.join(", ", drawn);
                announce("Gewonnen: " + spinName + " -> " + amount + "x " + item.getHoverName().getString() + "!");
                play(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1f);
            } else if (now >= nextSpin) {
                // spin gets slower towards the end
                nextSpin = now + 60 + (5000 - (revealAt - now)) / 15;
                List<String> names = new ArrayList<>(entrants);
                spinName = names.get(random.nextInt(names.size()));
                play(SoundEvents.NOTE_BLOCK_HAT.value(), 1.5f);
            }
        }
        if (running) {
            int s = secondsLeft();
            if (s != lastSecond) {
                lastSecond = s;
                if (s <= 10 && s > 0) play(SoundEvents.NOTE_BLOCK_PLING.value(), s <= 3 ? 2f : 1f);
                if (AuctionMod.config.countdown && (s == 60 || s == 30 || s == 10 || (s <= 3 && s > 0))) announce("Noch " + s + " Sekunden!");
            }
            int every = AuctionMod.config.reminder;
            if (every > 0 && s > 10 && System.currentTimeMillis() >= nextReminder) {
                nextReminder = System.currentTimeMillis() + every * 1000L;
                String me = mc.player.getGameProfile().name();
                announce("Gerade: " + amount + "x " + item.getHoverName().getString() + " | noch " + s + "s | "
                        + (giveaway ? "/msg " + me + " " + AuctionMod.config.keyword : "/pay " + me + " <Betrag>"));
            }
            if (System.currentTimeMillis() >= endsAt) finish();
        }
        // one message per 1.2 s so the server does not kick for spam
        if (!outgoing.isEmpty() && System.currentTimeMillis() - lastSend > 1200) {
            lastSend = System.currentTimeMillis();
            String msg = outgoing.poll();
            if (msg.startsWith("/")) mc.player.connection.sendCommand(msg.substring(1));
            else mc.player.connection.sendChat(msg);
        }
    }

    private static void announce(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        String msg = AuctionMod.config.prefix + " " + text;
        if (AuctionMod.config.announce) outgoing.add(msg.length() > 256 ? msg.substring(0, 256) : msg);
        else mc.player.sendSystemMessage(Component.literal(msg));
    }

    private static void sound() {
        play(SoundEvents.EXPERIENCE_ORB_PICKUP, 1f);
    }

    public static void play(net.minecraft.sounds.SoundEvent event, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (AuctionMod.config.sounds && mc.player != null) mc.player.playSound(event, 0.8f, pitch);
    }
}
