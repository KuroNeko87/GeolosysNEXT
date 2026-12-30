package com.oitsjustjose.geolosys.client.render;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.oitsjustjose.geolosys.common.config.ClientConfig;
import com.oitsjustjose.geolosys.common.items.ProPickItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;

public class ProPickOverlay {
    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) {
            return;
        }

        if (mc.player.getMainHandItem().getItem() instanceof ProPickItem || mc.player.getOffhandItem().getItem() instanceof ProPickItem) {
            int level = (int) (mc.player.level().getSeaLevel() - mc.player.getY());
            graphics.drawString(mc.font, getCompForLevel(mc.player, level), ClientConfig.PROPICK_HUD_X.get(), ClientConfig.PROPICK_HUD_Y.get(), 0xFFFFFFFF, false);
        }
    }

    private static MutableComponent getCompForLevel(LocalPlayer player, int level) {
        TranslatableContents contents;
        var levelArgs = new Object[]{Math.abs(level)};
        if (level < 0) {
            contents = new TranslatableContents("geolosys.pro_pick.depth.above", "", levelArgs);
        } else if (level == 0) {
            contents = new TranslatableContents("geolosys.pro_pick.depth.at", "", new Object[]{});
        } else {
            contents = new TranslatableContents("geolosys.pro_pick.depth.below", "", levelArgs);
        }

        try {
            return contents.resolve(null, player, 0);
        } catch (CommandSyntaxException e) {
            return Component.empty().append(e.getMessage());
        }
    }
}
