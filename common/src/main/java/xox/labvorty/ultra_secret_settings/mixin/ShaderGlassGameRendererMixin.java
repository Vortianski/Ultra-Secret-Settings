package xox.labvorty.ultra_secret_settings.mixin;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xox.labvorty.ultra_secret_settings.client.glass.ShaderGlassRenderer;

@Mixin(GameRenderer.class)
public abstract class ShaderGlassGameRendererMixin {
    @Inject(method = "reloadShaders", at = @At("HEAD"))
    private void ultraSecretSettings$reloadGlass(ResourceProvider provider, CallbackInfo ci) {
        ShaderGlassRenderer.release();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void ultraSecretSettings$closeGlass(CallbackInfo ci) {
        ShaderGlassRenderer.release();
    }
}
