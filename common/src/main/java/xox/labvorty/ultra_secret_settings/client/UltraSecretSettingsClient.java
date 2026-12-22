package xox.labvorty.ultra_secret_settings.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderStack;
import xox.labvorty.ultra_secret_settings.gui.ShaderSettingsScreen;

public final class UltraSecretSettingsClient {
    public static final KeyMapping OPEN_MENU = new KeyMapping("key.ultra_secret_settings.open", InputConstants.Type.KEYSYM, InputConstants.KEY_F8, "key.categories.ultra_secret_settings");

    public static void init() {
        BuiltinShaders.register();
    }

    public static void tick(Minecraft minecraft) {
        ShaderStack.initialize();

        while (OPEN_MENU.consumeClick()) {
            if (minecraft.screen == null && minecraft.level != null) {
                minecraft.setScreen(new ShaderSettingsScreen(null));
            }
        }
    }
}
