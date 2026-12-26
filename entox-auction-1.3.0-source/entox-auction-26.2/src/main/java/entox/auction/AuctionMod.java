package entox.auction;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class AuctionMod implements ClientModInitializer {
    public static Config config;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        KeyMapping open = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.entoxauction.open", InputConstants.KEY_K, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) {
                if (mc.player != null && mc.gui.screen() == null) mc.gui.setScreen(new AuctionScreen());
            }
            Auction.tick(mc);
        });
        // system messages only, so players cannot fake a payment through normal chat
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) Auction.onMessage(message.getString());
        });
        // normal player chat only counts for giveaway entries, never for payments
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) -> {
            if (Auction.giveaway) Auction.onMessage(message.getString());
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("entoxauction", "hud"), (g, delta) -> drawHud(g));
    }

    private static void drawHud(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (!config.hud || !(Auction.running || Auction.revealing()) || mc.gui.screen() != null) return;
        if (config.banner) {
            Fx.showcase(g, mc.font, g.guiWidth() / 2 - 120, 4, 240);
            return;
        }
        var list = Auction.giveaway ? java.util.List.<java.util.Map.Entry<String, Long>>of() : Auction.ranking();
        int rows = Math.min(3, list.size());
        int w = 150, h = 34 + rows * 11;
        int x = config.hudCorner % 2 == 0 ? 4 : g.guiWidth() - w - 4;
        int y = config.hudCorner < 2 ? 4 : g.guiHeight() - h - 40;
        g.fill(x, y, x + w, y + h, config.backgroundColor());
        g.fill(x, y, x + w, y + 2, config.accentColor());
        g.item(Auction.item, x + 4, y + 8);
        g.text(mc.font, Auction.amount + "x " + mc.font.plainSubstrByWidth(Auction.item.getHoverName().getString(), 100), x + 24, y + 7, 0xFFFFFFFF);
        g.text(mc.font, Auction.revealing() ? "» " + Auction.spinName : "Noch " + Auction.secondsLeft() + "s" + (Auction.giveaway ? " | " + Auction.entrants.size() + " dabei" : ""), x + 24, y + 18, config.accentColor());
        for (int i = 0; i < rows; i++) {
            var e = list.get(i);
            g.text(mc.font, (i + 1) + ". " + e.getKey() + " " + config.money(e.getValue()), x + 4, y + 32 + i * 11, 0xFFFFFFFF);
        }
    }
}
