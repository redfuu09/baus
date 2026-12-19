package com.redfu.baus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.redfu.baus.BauBlock;
import com.redfu.baus.BauBlockEntity;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class BauChestRenderer implements BlockEntityRenderer<BauBlockEntity, BauChestRenderer.State> {
    private static final String[] TIERS = {"stone", "copper", "iron", "gold", "diamond", "netherite", "celestial"};
    private final SpriteGetter sprites;
    private final MultiblockChestResources<ChestModel> models;

    public BauChestRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
        this.models = ChestRenderer.LAYERS.map(layer -> new ChestModel(context.bakeLayer(layer)));
    }

    public static class State extends ChestRenderState {
        public int tier;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BauBlockEntity entity, State state, float partialTicks,
                                   Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTicks, cameraPosition, breakProgress);
        BlockState blockState = entity.getBlockState();
        state.facing = blockState.getValue(BauBlock.FACING);
        state.type = !blockState.getValue(BauBlock.PAIRED) ? ChestType.SINGLE
                : blockState.getValue(BauBlock.LEFT) ? ChestType.LEFT : ChestType.RIGHT;
        state.open = entity.getOpenNess(partialTicks);
        state.tier = entity.tier();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(ChestRenderer.modelTransformation(state.facing));
        float open = 1.0f - state.open;
        open = 1.0f - open * open * open;
        ChestModel model = models.select(state.type);
SpriteId sprite = spriteFor(state.tier, state.type);
        collector.submitModel(model, open, poseStack, state.lightCoords,
                OverlayTexture.NO_OVERLAY, -1, sprite, sprites, 0);
        if (state.breakProgress != null) {
            collector.order(1).submitCrumblingOverlay(model, open, poseStack,
                    sprite.renderType(model.renderType()), state.lightCoords,
                    OverlayTexture.NO_OVERLAY, -1, state.breakProgress);
        }
        poseStack.popPose();
    }

    static SpriteId spriteFor(int tier, ChestType type) {
        String suffix = switch (type) {
            case SINGLE -> "";
            case LEFT -> "_left";
            case RIGHT -> "_right";
        };
        return new SpriteId(Sheets.CHEST_SHEET,
                Identifier.fromNamespaceAndPath("baus", "entity/chest/" + TIERS[tier] + suffix));
    }
}
