package com.redfu.baus;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BauMenu extends AbstractContainerMenu {
    public final int cols;
    public final int rows;
    public final int chestSlots;
    private final Container container;
    private final Container partner;

    public BauMenu(int id, Inventory inventory, Integer data) {
        this(id, inventory,
                new SimpleContainer(BausMod.COLS[data % 16] * BausMod.ROWS[data % 16]),
                data >= 16 ? new SimpleContainer(BausMod.COLS[data % 16] * BausMod.ROWS[data % 16]) : null,
                data % 16);
    }

    public BauMenu(int id, Inventory inventory, Container container, Container partner, int tier) {
        super(BausMod.CHEST_MENU, id);
        this.container = container;
        this.partner = partner;
        container.startOpen(inventory.player);
        if (partner != null) partner.startOpen(inventory.player);
        this.cols = BausMod.COLS[tier];
        int baseRows = BausMod.ROWS[tier];
        this.rows = partner != null ? baseRows * 2 : baseRows;
        this.chestSlots = cols * rows;
        for (int row = 0; row < baseRows; row++) {
            for (int col = 0; col < cols; col++) {
                addSlot(new Slot(container, col + row * cols, 8 + col * 18, 18 + row * 18));
            }
        }
        if (partner != null) {
            for (int row = 0; row < baseRows; row++) {
                for (int col = 0; col < cols; col++) {
                    addSlot(new Slot(partner, col + row * cols, 8 + col * 18,
                            18 + (baseRows + row) * 18));
                }
            }
        }
        int invX = 8 + (cols - 9) * 9;
        addStandardInventorySlots(inventory, invX, 18 + rows * 18 + 14);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < chestSlots) {
                if (!moveItemStackTo(stack, chestSlots, chestSlots + 36, true)) return ItemStack.EMPTY;
            } else {
                if (!moveItemStackTo(stack, 0, chestSlots, false)) return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
        if (partner != null) partner.stopOpen(player);
    }

    @Override
    public boolean stillValid(Player player) { return true; }
}
