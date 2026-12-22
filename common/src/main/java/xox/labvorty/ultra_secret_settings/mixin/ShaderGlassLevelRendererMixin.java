package xox.labvorty.ultra_secret_settings.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xox.labvorty.ultra_secret_settings.client.glass.ShaderGlassRenderer;

@Mixin(LevelRenderer.class)
public abstract class ShaderGlassLevelRendererMixin {
    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void ultraSecretSettings$beginGlass(
            DeltaTracker tracker,
            boolean renderBlockOutline,
            Camera camera,
            GameRenderer renderer,
            LightTexture lightTexture,
            Matrix4f viewMatrix,
            Matrix4f projectionMatrix,
            CallbackInfo callbackInfo
    ) {
        ShaderGlassRenderer.begin(camera.getPosition(), viewMatrix, projectionMatrix);
    }

    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void ultraSecretSettings$finishGlass(
            DeltaTracker tracker,
            boolean renderBlockOutline,
            Camera camera,
            GameRenderer renderer,
            LightTexture lightTexture,
            Matrix4f viewMatrix,
            Matrix4f projectionMatrix,
            CallbackInfo callbackInfo
    ) {
        ShaderGlassRenderer.finish(tracker.getGameTimeDeltaPartialTick(true));
    }
}
