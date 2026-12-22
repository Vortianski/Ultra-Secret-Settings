package xox.labvorty.ultra_secret_settings.client.glass;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.opengl.*;
import org.slf4j.Logger;
import xox.labvorty.ultra_secret_settings.UltraSecretSettingsMod;
import xox.labvorty.ultra_secret_settings.block.entity.ShaderGlassBlockEntity;
import xox.labvorty.ultra_secret_settings.data.glass.ShaderGlassData;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderDefinition;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderParameter;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderRegistry;
import xox.labvorty.vortylib.data.post.PostProcessingEffect;
import xox.labvorty.vortylib.data.post.PostProcessingManager;
import xox.labvorty.vortylib.data.post.properties.ShaderProperty;
import xox.labvorty.vortylib.mixins.client.PostChainAccessor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;

public final class ShaderGlassRenderer {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int ZONES_PER_DRAW = 16;
    private static final int MAX_CONFIGURATIONS = 8;
    private static final int MAX_BOXES = 256;
    private static final Map<BlockPos, ShaderGlassData> VISIBLE = new LinkedHashMap<>();
    private static final Map<ShaderGlassData, CachedChain> CHAINS = new HashMap<>();
    private static final Set<ShaderGlassData> FAILURES = new HashSet<>();
    private static TextureTarget scratch;
    private static TextureTarget depthCopy;
    private static Matrix4f inverseViewProjection;
    private static Vec3 cameraPosition;
    private static boolean collecting;
    private static boolean compositeFailed;
    private static int program;
    private static int vao;
    private static int processedLocation;
    private static int depthLocation;
    private static int matrixLocation;
    private static int countLocation;
    private static int minLocation;
    private static int maxLocation;

    private ShaderGlassRenderer() {
    }

    public static void begin(Vec3 camera, Matrix4f view, Matrix4f projection) {
        VISIBLE.clear();
        collecting = PostProcessingManager.isEnabled();

        if (!collecting) {
            if (scratch != null || program != 0) {
                release();
                restoreMainTarget();
            }

            return;
        }

        cameraPosition = camera;
        inverseViewProjection = new Matrix4f(projection).mul(view).invert();
    }

    public static void collect(ShaderGlassBlockEntity glass) {
        if (collecting && glass.getData().shader() != null && !glass.isRemoved()) {
            VISIBLE.put(glass.getBlockPos().immutable(), glass.getData());
        }
    }

    public static void finish(float partialTick) {
        collecting = false;

        if (VISIBLE.isEmpty() || !PostProcessingManager.isEnabled() || compositeFailed) {
            if (VISIBLE.isEmpty() && !CHAINS.isEmpty()) {
                closeChains();
                restoreMainTarget();
            }

            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget main = minecraft.getMainRenderTarget();

        if (main.width <= 0 || main.height <= 0 || main.getDepthTextureId() <= 0) {
            return;
        }

        Map<ShaderGlassData, List<BlockPos>> groups = new LinkedHashMap<>();
        VISIBLE.entrySet().stream()
                .sorted(Comparator.comparingDouble(entry -> distance(entry.getKey())))
                .limit(MAX_BOXES)
                .forEach(entry -> {
                    ShaderGlassData data = entry.getValue();

                    if (ShaderRegistry.get(data.shader()).isEmpty()) {
                        return;
                    }

                    if (groups.containsKey(data) || groups.size() < MAX_CONFIGURATIONS) {
                        groups.computeIfAbsent(data, key -> new ArrayList<>()).add(entry.getKey());
                    }
                });

        if (groups.isEmpty()) {
            closeChains();
            main.bindWrite(true);

            return;
        }

        boolean depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean depthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        int depthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
        int blendSrcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
        int blendDstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        int blendSrcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
        int blendDstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        int equationRgb = GL11.glGetInteger(GL20.GL_BLEND_EQUATION_RGB);
        int equationAlpha = GL11.glGetInteger(GL20.GL_BLEND_EQUATION_ALPHA);
        Matrix4f textureMatrix = new Matrix4f(RenderSystem.getTextureMatrix());

        try {
            ensureResources(main);
            copy(main, depthCopy, GL11.GL_DEPTH_BUFFER_BIT);
            // Keep only currently visible configurations, including temporal histories.
            for (ShaderGlassData key : List.copyOf(CHAINS.keySet())) {
                if (!groups.containsKey(key)) {
                    closeChain(key);
                }
            }

            // Composite farther windows first, then nearer windows.
            List<Map.Entry<ShaderGlassData, List<BlockPos>>> ordered = new ArrayList<>(groups.entrySet());
            ordered.sort(Comparator.comparingDouble(
                    (Map.Entry<ShaderGlassData, List<BlockPos>> entry) -> distance(entry.getValue().getFirst())).reversed());

            for (Map.Entry<ShaderGlassData, List<BlockPos>> entry : ordered) {
                ShaderGlassData data = entry.getKey();

                if (FAILURES.contains(data)) {
                    continue;
                }

                try {
                    CachedChain cached = CHAINS.get(data);

                    if (cached == null) {
                        cached = loadChain(minecraft, data);
                        CHAINS.put(data, cached);
                    }

                    copy(main, scratch, GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
                    applyProperties(cached.effect(), cached.chain());
                    RenderSystem.disableBlend();
                    RenderSystem.disableDepthTest();
                    RenderSystem.depthMask(true);
                    RenderSystem.resetTextureMatrix();
                    cached.chain().process(partialTick);
                    composite(main, entry.getValue());
                } catch (IOException | RuntimeException exception) {
                    if (FAILURES.size() >= 128) {
                        FAILURES.clear();
                    }

                    FAILURES.add(data);
                    closeChain(data);
                    LOGGER.error("Unable to process shader glass effect {}", data.shader(), exception);
                } finally {
                    main.bindWrite(true);
                }
            }
        } catch (IOException | RuntimeException exception) {
            compositeFailed = true;
            LOGGER.error("Unable to initialize shader glass compositor", exception);
        } finally {
            main.bindWrite(true);
            RenderSystem.depthMask(depthMask);
            RenderSystem.depthFunc(depthFunc);
            RenderSystem.setTextureMatrix(textureMatrix);
            RenderSystem.blendFuncSeparate(blendSrcRgb, blendDstRgb, blendSrcAlpha, blendDstAlpha);
            GL20.glBlendEquationSeparate(equationRgb, equationAlpha);

            if (depthTest) {
                RenderSystem.enableDepthTest();
            } else {
                RenderSystem.disableDepthTest();
            }

            if (blend) {
                RenderSystem.enableBlend();
            } else {
                RenderSystem.disableBlend();
            }

            if (cull) {
                RenderSystem.enableCull();
            } else {
                RenderSystem.disableCull();
            }
        }
    }

    private static void restoreMainTarget() {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();

        if (main != null && main.frameBufferId > 0) {
            main.bindWrite(true);
        }
    }

    private static double distance(BlockPos pos) {
        return cameraPosition.distanceToSqr(pos.getCenter());
    }

    private static CachedChain loadChain(Minecraft minecraft, ShaderGlassData data) throws IOException {
        ShaderDefinition definition = ShaderRegistry.get(data.shader()).orElseThrow();
        PostProcessingEffect effect = PostProcessingEffect.builder(definition.getId(), definition.getShader()).build();

        for (ShaderParameter parameter : definition.getParameters()) {
            List<Double> value = data.values().get(parameter.getUniform());

            try {
                parameter.apply(effect, value == null ? parameter.getDefaultValue()
                        : value.stream().mapToDouble(Double::doubleValue).toArray());
            } catch (IllegalArgumentException exception) {
                parameter.apply(effect, parameter.getDefaultValue());
            }
        }

        PostChain chain = new PostChain(minecraft.getTextureManager(), minecraft.getResourceManager(), scratch, definition.getShader());

        try {
            chain.resize(scratch.width, scratch.height);

            return new CachedChain(chain, effect);
        } catch (RuntimeException exception) {
            chain.close();
            throw exception;
        }
    }

    private static void applyProperties(PostProcessingEffect effect, PostChain chain) {
        Map<String, Consumer<Uniform>> resolved = new HashMap<>();

        for (PostPass pass : ((PostChainAccessor) (Object) chain).vortylib$getPasses()) {
            for (Map.Entry<String, ShaderProperty<?>> entry : effect.getProperties().entrySet()) {
                Uniform uniform = pass.getEffect().getUniform(entry.getKey());

                if (uniform != null) {
                    resolved.computeIfAbsent(entry.getKey(), key -> entry.getValue().resolve()).accept(uniform);
                }
            }
        }
    }

    private static void ensureResources(RenderTarget main) throws IOException {
        if (scratch == null || depthCopy == null || scratch.width != main.width || scratch.height != main.height) {
            closeChains();

            if (scratch != null) {
                scratch.destroyBuffers();
            }

            if (depthCopy != null) {
                depthCopy.destroyBuffers();
            }

            scratch = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
            depthCopy = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
        }

        if (program == 0) {
            createProgram();
        }
    }

    private static void copy(RenderTarget from, RenderTarget to, int mask) {
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, from.frameBufferId);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, to.frameBufferId);
        GL30.glBlitFramebuffer(0, 0, from.width, from.height, 0, 0, to.width, to.height, mask, GL11.GL_NEAREST);
        to.bindWrite(true);
    }

    private static void composite(RenderTarget main, List<BlockPos> positions) {
        main.bindWrite(true);
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);

        int oldProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int oldVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        int oldActive = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        int oldTexture0 = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL13.glActiveTexture(GL13.GL_TEXTURE1);
        int oldTexture1 = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);

        try {
            GL20.glUseProgram(program);
            GL30.glBindVertexArray(vao);
            GL13.glActiveTexture(GL13.GL_TEXTURE0);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, scratch.getColorTextureId());
            GL13.glActiveTexture(GL13.GL_TEXTURE1);
            // Never sample the main depth attachment while drawing to the main framebuffer.
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, depthCopy.getDepthTextureId());
            GL20.glUniform1i(processedLocation, 0);
            GL20.glUniform1i(depthLocation, 1);
            GL20.glUniformMatrix4fv(matrixLocation, false, inverseViewProjection.get(new float[16]));

            float[] minimum = new float[ZONES_PER_DRAW * 3];
            float[] maximum = new float[ZONES_PER_DRAW * 3];

            for (int start = 0; start < positions.size(); start += ZONES_PER_DRAW) {
                int count = Math.min(ZONES_PER_DRAW, positions.size() - start);

                for (int index = 0; index < count; index++) {
                    BlockPos pos = positions.get(start + index);
                    int base = index * 3;
                    minimum[base] = (float) (pos.getX() - cameraPosition.x);
                    minimum[base + 1] = (float) (pos.getY() - cameraPosition.y);
                    minimum[base + 2] = (float) (pos.getZ() - cameraPosition.z);
                    maximum[base] = minimum[base] + 1;
                    maximum[base + 1] = minimum[base + 1] + 1;
                    maximum[base + 2] = minimum[base + 2] + 1;
                }

                GL20.glUniform1i(countLocation, count);
                GL20.glUniform3fv(minLocation, minimum);
                GL20.glUniform3fv(maxLocation, maximum);
                GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
            }
        } finally {
            GL13.glActiveTexture(GL13.GL_TEXTURE1);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, oldTexture1);
            GL13.glActiveTexture(GL13.GL_TEXTURE0);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, oldTexture0);
            GL13.glActiveTexture(oldActive);
            GL30.glBindVertexArray(oldVao);
            GL20.glUseProgram(oldProgram);
        }
    }

    private static void createProgram() throws IOException {
        int vertex = compile(GL20.GL_VERTEX_SHADER, "glass_zone.vsh");
        int fragment = 0;
        int linked = 0;

        try {
            fragment = compile(GL20.GL_FRAGMENT_SHADER, "glass_zone.fsh");
            linked = GL20.glCreateProgram();
            GL20.glAttachShader(linked, vertex);
            GL20.glAttachShader(linked, fragment);
            GL20.glLinkProgram(linked);

            if (GL20.glGetProgrami(linked, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
                throw new IllegalStateException(GL20.glGetProgramInfoLog(linked));
            }

            program = linked;
            vao = GL30.glGenVertexArrays();
            processedLocation = GL20.glGetUniformLocation(program, "Processed");
            depthLocation = GL20.glGetUniformLocation(program, "SceneDepth");
            matrixLocation = GL20.glGetUniformLocation(program, "InvViewProj");
            countLocation = GL20.glGetUniformLocation(program, "ZoneCount");
            minLocation = GL20.glGetUniformLocation(program, "ZoneMin[0]");
            maxLocation = GL20.glGetUniformLocation(program, "ZoneMax[0]");
        } finally {
            GL20.glDeleteShader(vertex);

            if (fragment != 0) {
                GL20.glDeleteShader(fragment);
            }

            if (linked != 0 && program != linked) {
                GL20.glDeleteProgram(linked);
            }
        }
    }

    private static int compile(int type, String path) throws IOException {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(UltraSecretSettingsMod.MOD_ID, "shaders/zone/" + path);
        String source;

        try (InputStream stream = Minecraft.getInstance().getResourceManager().getResourceOrThrow(id).open()) {
            source = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }

        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);

        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            String error = GL20.glGetShaderInfoLog(shader);
            GL20.glDeleteShader(shader);
            throw new IllegalStateException(path + ": " + error);
        }

        return shader;
    }

    private static void closeChain(ShaderGlassData data) {
        CachedChain cached = CHAINS.remove(data);

        if (cached != null) {
            try {
                cached.chain().close();
            } catch (RuntimeException exception) {
                LOGGER.warn("Failed to close shader glass chain {}", data.shader(), exception);
            }
        }
    }

    private static void closeChains() {
        for (ShaderGlassData data : List.copyOf(CHAINS.keySet())) {
            closeChain(data);
        }
    }

    public static void release() {
        collecting = false;
        VISIBLE.clear();
        closeChains();
        FAILURES.clear();
        compositeFailed = false;

        if (scratch != null) {
            scratch.destroyBuffers();
            scratch = null;
        }

        if (depthCopy != null) {
            depthCopy.destroyBuffers();
            depthCopy = null;
        }

        if (program != 0) {
            GL20.glDeleteProgram(program);
            program = 0;
        }

        if (vao != 0) {
            GL30.glDeleteVertexArrays(vao);
            vao = 0;
        }
    }

    private record CachedChain(PostChain chain, PostProcessingEffect effect) {
    }
}
