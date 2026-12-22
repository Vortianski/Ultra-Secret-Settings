package xox.labvorty.ultra_secret_settings.client.glass;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import xox.labvorty.ultra_secret_settings.UltraSecretSettingsMod;
import xox.labvorty.ultra_secret_settings.block.entity.ShaderGlassBlockEntity;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderRegistry;
import xox.labvorty.ultra_secret_settings.init.UltraSecretSettingsContent;
import xox.labvorty.vortylib.data.post.PostProcessingManager;

public final class ShaderGlassBlockEntityRenderer implements BlockEntityRenderer<ShaderGlassBlockEntity> {
    private static final ResourceLocation MARKER_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            UltraSecretSettingsMod.MOD_ID, "textures/block/shader_glass_marker.png"
    );
    private static final float MARKER_HALF_SIZE = 0.3125F;

    public ShaderGlassBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ShaderGlassBlockEntity glass, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        Minecraft minecraft = Minecraft.getInstance();

        if (shouldRenderMarker(glass, minecraft.player)) {
            renderMarker(minecraft, poseStack, buffers);
            return;
        }

        ShaderGlassRenderer.collect(glass);
    }

    private boolean shouldRenderMarker(ShaderGlassBlockEntity glass, Player player) {
        if (!PostProcessingManager.isEnabled()) {
            return true;
        }

        if (player == null) {
            return false;
        }

        Item glassItem = UltraSecretSettingsContent.SHADER_GLASS_ITEM.get();

        if (!player.getMainHandItem().is(glassItem) && !player.getOffhandItem().is(glassItem)) {
            return false;
        }

        ResourceLocation shader = glass.getData().shader();

        return shader == null || ShaderRegistry.get(shader).isEmpty();
    }

    private void renderMarker(Minecraft minecraft, PoseStack poseStack, MultiBufferSource buffers) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(minecraft.getEntityRenderDispatcher().cameraOrientation());

        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(MARKER_TEXTURE, false));
        PoseStack.Pose pose = poseStack.last();

        vertex(consumer, pose, -MARKER_HALF_SIZE, -MARKER_HALF_SIZE, 0.0F, 1.0F);
        vertex(consumer, pose, MARKER_HALF_SIZE, -MARKER_HALF_SIZE, 1.0F, 1.0F);
        vertex(consumer, pose, MARKER_HALF_SIZE, MARKER_HALF_SIZE, 1.0F, 0.0F);
        vertex(consumer, pose, -MARKER_HALF_SIZE, MARKER_HALF_SIZE, 0.0F, 0.0F);

        poseStack.popPose();
    }

    private void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float u, float v) {
        consumer.addVertex(pose.pose(), x, y, 0.0F)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
