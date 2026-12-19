package com.redfu.baus;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Set;

public class BausMod implements ModInitializer {
    public static net.minecraft.sounds.SoundEvent CELESTIAL_OPEN;
    public static final String MOD_ID = "baus";
    public static final Block[] CHESTS = new Block[7];
    public static final Item[] CHEST_ITEMS = new Item[7];
    public static BlockEntityType<BauBlockEntity> CHEST_TYPE;
    public static ExtendedMenuType<BauMenu, Integer> CHEST_MENU;
    public static final int[] COLS = {9, 9, 9, 12, 15, 18, 21};
    public static final int[] ROWS = {4, 5, 6, 6, 6, 6, 6};

    @Override
    public void onInitialize() {
        net.minecraft.resources.Identifier openId =
                net.minecraft.resources.Identifier.fromNamespaceAndPath("baus", "celestial_open");
        CELESTIAL_OPEN = net.minecraft.core.Registry.register(
                net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT, openId,
                net.minecraft.sounds.SoundEvent.createVariableRangeEvent(openId));
        String[] names = {"stone_chest", "copper_chest", "iron_chest", "gold_chest", "diamond_chest", "netherite_chest", "celestial_chest"};
        for (int tier = 0; tier < 7; tier++) {
            ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK,
                    Identifier.fromNamespaceAndPath(MOD_ID, names[tier]));
            Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey,
                    new BauBlock(tier, BlockBehaviour.Properties.of()
                            .setId(blockKey)
                            .strength(2.5F + tier, 6.0F + tier * 3)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()
                            .sound(SoundType.METAL)));
            CHESTS[tier] = block;
            ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(MOD_ID, names[tier]));
            CHEST_ITEMS[tier] = Registry.register(BuiltInRegistries.ITEM, itemKey,
                    new BlockItem(block, new Item.Properties().setId(itemKey)));
        }
        ResourceKey<BlockEntityType<?>> typeKey = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE,
                Identifier.fromNamespaceAndPath(MOD_ID, "bau"));
        CHEST_TYPE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, typeKey,
                new BlockEntityType<>(BauBlockEntity::new, Set.of(CHESTS)));

        ResourceKey<net.minecraft.world.inventory.MenuType<?>> menuKey = ResourceKey.create(
                Registries.MENU, Identifier.fromNamespaceAndPath(MOD_ID, "bau"));
        CHEST_MENU = Registry.register(BuiltInRegistries.MENU, menuKey,
                new ExtendedMenuType<>(BauMenu::new, ByteBufCodecs.VAR_INT));

        ResourceKey<CreativeModeTab> tabKey = ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.fromNamespaceAndPath(MOD_ID, "baus"));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, tabKey,
                FabricCreativeModeTab.builder()
                        .title(Component.translatable("itemGroup.baus"))
                        .icon(() -> new ItemStack(CHEST_ITEMS[6]))
                        .build());
        CreativeModeTabEvents.modifyOutputEvent(tabKey).register(output -> {
            for (Item item : CHEST_ITEMS) output.accept(item);
        });
    }
}
