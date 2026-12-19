package com.redfu.baus.client;

import com.redfu.baus.BauMenu;
import com.redfu.baus.BausMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BauScreen extends AbstractContainerScreen<BauMenu> {
    public BauScreen(BauMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title,
                menu.cols * 18 + 16,
                18 + menu.rows * 18 + 14 + 76 + 7);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF12162A);
        graphics.fill(x, y, x + imageWidth, y + 1, 0xFFFFCD3C);
        graphics.fill(x, y, x + 1, y + imageHeight, 0xFFFFCD3C);
        graphics.fill(x, y + imageHeight - 1, x + imageWidth, y + imageHeight, 0xFFFFCD3C);
        graphics.fill(x + imageWidth - 1, y, x + imageWidth, y + imageHeight, 0xFFFFCD3C);
        for (int row = 0; row < menu.rows; row++)
            for (int col = 0; col < menu.cols; col++)
                slot(graphics, x + 8 + col * 18, y + 18 + row * 18);
        int invX = x + 8 + (menu.cols - 9) * 9;
        int invY = y + 18 + menu.rows * 18 + 14;
        for (int row = 0; row < 4; row++)
            for (int col = 0; col < 9; col++)
                slot(graphics, invX + col * 18, invY + row * 18 + (row == 3 ? 4 : 0));
        super.extractContents(graphics, mouseX, mouseY, partialTick);
    }

    private void slot(GuiGraphicsExtractor graphics, int sx, int sy) {
        graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF788CBE);
        graphics.fill(sx, sy, sx + 16, sy + 16, 0xFF262C42);
    }
}
