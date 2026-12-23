package com.wereworld.mixin.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import com.wereworld.client.ClientRedMoonData;
import com.wereworld.client.RedMoonClientHandler;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.world.level.MoonPhase;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reemplaza la luna vanilla durante el evento de la Luna Roja por la textura carmesí
 * de WereWorld a 5x el tamaño visible del disco lunar vanilla.
 */
@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {

    /**
     * En red_moon.png (128x128), el disco lunar ocupa ~72% del cuadro (r=46px) con corona hasta r=63px.
     * La luna vanilla visible mide ~10 unidades de diámetro a distancia 100 (núcleo 8x8 dentro de 32x32).
     * Con scale=36.0F: 2 * 36.0 * 0.719 = 51.8 unidades => 5x el tamaño visible de la luna vanilla.
     */
    @Unique
    private static final float WEREWORLD_RED_MOON_SCALE = 36.0F;

    @Shadow
    @Final
    private RenderSystem.AutoStorageIndexBuffer quadIndices;

    @Shadow
    protected abstract Matrix4f applyCelestialBodyTransform(PoseStack poseStack, float height, float scale);

    @Unique
    private @Nullable GpuBuffer wereworld$redMoonBuffer;

    @Unique
    private @Nullable AbstractTexture wereworld$redMoonTexture;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void wereworld$preloadRedMoon(
            TextureManager textureManager,
            AtlasManager atlasManager,
            RenderTarget renderTarget,
            CallbackInfo ci
    ) {
        this.wereworld$redMoonTexture = textureManager.getTexture(RedMoonClientHandler.RED_MOON_TEXTURE);
        this.wereworld$redMoonBuffer = wereworld$buildRedMoonQuad();
    }

    @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
    private void wereworld$renderBloodMoon(
            RenderPass renderPass,
            MoonPhase moonPhase,
            float rainBrightness,
            PoseStack poseStack,
            CallbackInfo ci
    ) {
        if (!ClientRedMoonData.isRedMoonActive) {
            return;
        }
        if (this.wereworld$redMoonTexture == null || this.wereworld$redMoonBuffer == null) {
            return;
        }

        Matrix4f modelViewMatrix = this.applyCelestialBodyTransform(poseStack, 100.0F, WEREWORLD_RED_MOON_SCALE);
        float alpha = Math.max(0.35F, rainBrightness);
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms()
                .writeTransform(modelViewMatrix, new Vector4f(1.0F, 1.0F, 1.0F, alpha));

        renderPass.pushDebugGroup(() -> "WereWorld Red Moon");
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.END_SKY));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        renderPass.setUniform("Sampler0", this.wereworld$redMoonTexture.getTextureView(), this.wereworld$redMoonTexture.getSampler());
        renderPass.setVertexBuffer(0, this.wereworld$redMoonBuffer.slice());
        renderPass.setIndexBuffer(this.quadIndices.getBuffer(6), this.quadIndices.type());
        renderPass.drawIndexed(6, 1, 0, 0, 0);
        renderPass.popDebugGroup();

        ci.cancel();
    }

    @Inject(method = "close", at = @At("TAIL"))
    private void wereworld$closeRedMoonBuffer(CallbackInfo ci) {
        if (this.wereworld$redMoonBuffer != null) {
            this.wereworld$redMoonBuffer.close();
            this.wereworld$redMoonBuffer = null;
        }
    }

    @Unique
    private static GpuBuffer wereworld$buildRedMoonQuad() {
        VertexFormat format = DefaultVertexFormat.POSITION_TEX_COLOR;
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(4 * format.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, format);
            bufferBuilder.addVertex(-1.0F, 0.0F, -1.0F).setUv(1.0F, 1.0F).setColor(0xFFFFFFFF);
            bufferBuilder.addVertex(1.0F, 0.0F, -1.0F).setUv(0.0F, 1.0F).setColor(0xFFFFFFFF);
            bufferBuilder.addVertex(1.0F, 0.0F, 1.0F).setUv(0.0F, 0.0F).setColor(0xFFFFFFFF);
            bufferBuilder.addVertex(-1.0F, 0.0F, 1.0F).setUv(1.0F, 0.0F).setColor(0xFFFFFFFF);

            try (MeshData mesh = bufferBuilder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(() -> "WereWorld Red Moon quad", 32, mesh.vertexBuffer());
            }
        }
    }
}
