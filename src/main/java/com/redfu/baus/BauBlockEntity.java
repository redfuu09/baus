package com.redfu.baus;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class BauBlockEntity extends BlockEntity implements WorldlyContainer, ExtendedMenuProvider<Integer>, net.minecraft.world.level.block.entity.LidBlockEntity {
    private final ItemStack[] items;

    public BauBlockEntity(BlockPos pos, BlockState state) {
        super(BausMod.CHEST_TYPE, pos, state);
        items = new ItemStack[size()];
        for (int i = 0; i < items.length; i++) items[i] = ItemStack.EMPTY;
    }

    public int tier() {
        return getBlockState().getBlock() instanceof BauBlock bau ? bau.tier : 0;
    }

    public int size() {
        return BausMod.COLS[tier()] * BausMod.ROWS[tier()];
    }

    @Override public int getContainerSize() { return items.length; }
    @Override public boolean isEmpty() {
        for (ItemStack stack : items) if (!stack.isEmpty()) return false;
        return true;
    }
    @Override public ItemStack getItem(int slot) { return items[slot]; }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack result = items[slot].split(amount);
        if (items[slot].isEmpty()) items[slot] = ItemStack.EMPTY;
        setChanged();
        return result;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) {
        ItemStack result = items[slot];
        items[slot] = ItemStack.EMPTY;
        return result;
    }
    @Override public void setItem(int slot, ItemStack stack) {
        items[slot] = stack;
        setChanged();
    }
    @Override public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }
    @Override public void clearContent() {
        for (int i = 0; i < items.length; i++) items[i] = ItemStack.EMPTY;
    }
    @Override public int[] getSlotsForFace(Direction face) {
        int[] slots = new int[items.length];
        for (int i = 0; i < slots.length; i++) slots[i] = i;
        return slots;
    }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction face) { return true; }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction face) { return true; }

    public BauBlockEntity partner() {
        if (level == null) return null;
        Direction facing = getBlockState().getValue(BauBlock.FACING);
        for (Direction dir : new Direction[]{facing.getClockWise(), facing.getCounterClockWise()}) {
            BlockPos otherPos = worldPosition.relative(dir);
            if (level.getBlockEntity(otherPos) instanceof BauBlockEntity other
                    && other.tier() == tier()
                    && other.getBlockState().getValue(BauBlock.FACING) == facing) {
                return other;
            }
        }
        return null;
    }

    private int openers = 0;

    @Override public void startOpen(ContainerUser user) {
        if (level != null && !level.isClientSide()) {
            openers++;
            if (openers == 1) {
                if (tier() == 6 && level instanceof net.minecraft.server.level.ServerLevel server) {
                    server.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                            worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5,
                            30, 0.4, 0.3, 0.4, 0.05);
                    server.sendParticles(net.minecraft.core.particles.ParticleTypes.ENCHANT,
                            worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5,
                            20, 0.4, 0.3, 0.4, 0.1);
                }
                if (tier() == 6) level.playSound(null, worldPosition, BausMod.CELESTIAL_OPEN,
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.7f, 1.0f);
                level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.CHEST_OPEN,
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.5f,
                        level.getRandom().nextFloat() * 0.1f + 0.9f);
            }
            setOpen(true);
            BauBlockEntity partner = partner();
            if (partner != null) partner.setOpen(true);
        }
    }

    @Override public void stopOpen(ContainerUser user) {
        if (level != null && !level.isClientSide()) {
            openers = Math.max(0, openers - 1);
            if (openers == 0) {
                level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.CHEST_CLOSE,
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.5f,
                        level.getRandom().nextFloat() * 0.1f + 0.9f);
                setOpen(false);
                BauBlockEntity partner = partner();
                if (partner != null && partner.openers == 0) partner.setOpen(false);
            }
        }
    }

    private float openness = 0.0f;
    private float prevOpenness = 0.0f;

    @Override
    public float getOpenNess(float partialTick) {
        return prevOpenness + (openness - prevOpenness) * partialTick;
    }

    public void clientTick() {
        prevOpenness = openness;
        boolean open = getBlockState().getValue(BauBlock.OPEN);
        if (!open) {
            BauBlockEntity partner = partner();
            if (partner != null) open = partner.getBlockState().getValue(BauBlock.OPEN);
        }
        if (open && openness < 1.0f) openness = Math.min(1.0f, openness + 0.1f);
        if (!open && openness > 0.0f) openness = Math.max(0.0f, openness - 0.1f);
    }

    public void tick(net.minecraft.world.level.Level level, BlockPos pos,
                     net.minecraft.world.level.block.state.BlockState state) {
        int stage = state.getValue(BauBlock.OPEN_STAGE);
        boolean open = state.getValue(BauBlock.OPEN);
        int target = open ? 2 : 0;
        if (stage != target) {
            int next = stage + Integer.signum(target - stage);
            level.setBlock(pos, state.setValue(BauBlock.OPEN_STAGE, next), 3);
        }
    }

    public void setOpen(boolean open) {
        if (level != null && getBlockState().getValue(BauBlock.OPEN) != open) {
            level.setBlock(worldPosition, getBlockState().setValue(BauBlock.OPEN, open), 3);
        }
    }

    @Override public Integer getScreenOpeningData(ServerPlayer player) {
        return tier() + (partner() != null ? 16 : 0);
    }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new BauMenu(id, inventory, this, partner(), tier());
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        for (int i = 0; i < items.length; i++) {
            out.store("item" + i, ItemStack.OPTIONAL_CODEC, items[i]);
        }
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        for (int i = 0; i < items.length; i++) {
            items[i] = in.read("item" + i, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        }
    }
}
