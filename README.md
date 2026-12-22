# Ultra Secret Settings

Ultra Secret Settings brings back Minecraft's Super Secret Settings with a wider selection of post-processing effects, customizable shader parameters and the ability to combine multiple effects. It also introduces Shader Glass, allowing you to apply effects to specific parts of your world.

## Features

### Layered Shader Effects

Create your own visual effects by combining any number of shader layers. Each layer can be configured, reordered, enabled, disabled or removed independently.

You can use the same shader multiple times with different settings, and your configuration is saved between game sessions.

### Shader Glass

Shader Glass is an invisible block that applies a post-processing effect to the scene viewed through it, allowing you to create windows with unique visual effects.

Right-click Shader Glass with a **Shader Wrench** to select a shader and configure its properties. Each block has its own configuration.

Shader Glass allows light to pass through and remains visible as a marker when post-processing effects are disabled. Unconfigured blocks also display a marker while you hold Shader Glass.

### Shader Customization

Many built-in shaders offer editable parameters, such as saturation, distortion, blur radius and color settings. Changes to global shader effects are previewed in-game.

You can disable all Ultra Secret Settings post-processing effects through VortyLib's client configuration.

## Getting Started

1. Install Ultra Secret Settings and [VortyLib](https://github.com/Vortianski/VortyLib) for your version of Minecraft and mod loader.
2. Enter a world and press **F8** to open Ultra Secret Settings.
3. Select **Add Effect** to add a shader.
4. Use **Configure** to adjust its properties, **Up** and **Down** to change its rendering order, and **Remove** to remove it.

The keybind can be changed in Minecraft's Controls settings.

### Using Shader Glass

1. Craft Shader Glass using one Glass block and one Amethyst Shard.
2. Craft a Shader Wrench using two Iron Ingots and one Amethyst Shard.
3. Place Shader Glass and right-click it with the Shader Wrench.
4. Select an effect, adjust its parameters and apply the configuration.

Each Shader Glass block supports one shader effect. Its configuration is stored in the world and synchronized in multiplayer.

## Supported Shaders

Ultra Secret Settings includes 29 built-in shader effects.

| Shader | Source |
| --- | --- |
| 8-bit | Modified vanilla |
| Anti-aliasing | Vanilla |
| Art | Vanilla |
| ASCII | Souper Secret Settings port |
| Blobs | Vanilla |
| Blobs 2 | Vanilla |
| Blur | Vanilla |
| Bumpy | Vanilla |
| CRT / Scan Pincushion | Vanilla |
| Crystal | Souper Secret Settings port |
| Deconverge | Vanilla |
| Desaturate | Vanilla |
| Deuteranopia | Custom |
| Flip | Vanilla |
| FXAA | Vanilla |
| Harsh Dither | Souper Secret Settings port |
| Kaleidoscope | Custom |
| Minecraft 3D | Custom |
| Notch | Adapted vanilla |
| Pencil | Vanilla |
| Phosphor | Vanilla |
| Protanopia | Custom |
| Saturate | Vanilla |
| Sobel | Vanilla |
| Split Tone | Origin not documented |
| Terminal | Modified vanilla |
| Tritanopia | Custom |
| VHS | Custom |
| Wobble | Vanilla |

## Developer API

Other mods can register custom post-processing effects through the Shader Registry. A shader definition can specify a display name, post-processing resource location and configurable uniform parameters.

Supported parameter types include floats, integers, booleans, 2D/3D/4D vectors and 3x3/4x4 matrices. Registered effects can be used as global shader layers or on Shader Glass.

For example, register a shader during client initialization:

```java
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderDefinition;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderParameter;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderRegistry;

public static void registerShaders() {
    ShaderRegistry.register(
            ShaderDefinition.builder(
                            ResourceLocation.fromNamespaceAndPath("examplemod", "example"),
                            ResourceLocation.fromNamespaceAndPath("examplemod", "shaders/post/example.json")
                    )
                    .name(Component.literal("Example Shader"))
                    .parameter(ShaderParameter.floating(
                            "Strength",
                            Component.literal("Strength"),
                            0.5F,
                            0.0F,
                            1.0F
                    ))
                    .build()
    );
}
```

The example assumes that the referenced post-processing shader exists and exposes a float uniform named `Strength`.

Resource packs can override existing shader resources. Registering new effects and their parameters requires Java code.

## Supported Versions

| Mod Loader | Minecraft Version |
| --- | --- |
| Fabric | 1.21.1 |
| NeoForge | 1.21.1 |

**Required dependency:** [VortyLib](https://modrinth.com/mod/vortylib).

For Fabric, install Fabric API as well.

Unlike older versions, Ultra Secret Settings 1.3 adds blocks and items. Install the mod and its dependencies on both the client and the server for multiplayer.

## Links

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/ultra-secret-settings)
- [Modrinth](https://modrinth.com/project/ultra-secret-settings)
- [GitHub](https://github.com/Vortianski/Ultra-Secret-Settings)
- [Report an issue](https://github.com/Vortianski/Ultra-Secret-Settings/issues)

## Contact

- [Discord server](https://discord.com/invite/ZesGqhGnAN)
- Discord: @vortyyy
- [Telegram](https://t.me/vortianskii)
