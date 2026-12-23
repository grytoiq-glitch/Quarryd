package radatiz.arwik.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.render.FramePass;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.memory.ObjectAllocator;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.module.impl.render.NoRender;
import radatiz.arwik.module.impl.render.ShaderEsp;
import radatiz.arwik.module.impl.render.ShaderSky;
import radatiz.arwik.module.impl.render.worldtweaks.WeatherBlizzardPass;
import radatiz.arwik.module.impl.render.worldtweaks.WeatherGlossPass;
import radatiz.arwik.module.impl.render.worldtweaks.WeatherSkyPass;
import radatiz.arwik.module.impl.render.worldtweaks.WeatherTerrainDepth;
import radatiz.arwik.module.impl.render.worldtweaks.WorldGradePass;
import radatiz.arwik.module.impl.render.worldtweaks.WorldWeather;
import radatiz.arwik.utils.render.ShaderSkyRenderer;
import radatiz.arwik.utils.render.zenith.ZenithFrustumCapture;

@Environment(EnvType.CLIENT)
@Mixin({WorldRenderer.class})
public class WorldRendererMixin {
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   @Final
   private DefaultFramebufferSet framebufferSet;
   @Shadow
   @Nullable
   private Framebuffer entityOutlineFramebuffer;
   @Unique
   private static final Matrix4f nightshift$worldMatrix = new Matrix4f();

   @Inject(
      method = {"drawEntityOutlinesFramebuffer"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void espCancelOutlineDraw(CallbackInfo ci) {
      ShaderEsp esp = ShaderEsp.getInstance();
      if (esp != null && esp.isEnabled() && !ShaderEsp.getAllTargets().isEmpty()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"method_62215"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/SkyRendering;renderTopSky(I)V",
         shift = Shift.AFTER
      )},
      require = 0
   )
   private static void renderShaderSkyLayer(GpuBufferSlice fogBuffer, SkyRenderState skyRenderState, SkyRendering skyRendering, CallbackInfo ci) {
      ShaderSky shaderSky = ShaderSky.getInstance();
      if (shaderSky != null && shaderSky.isEnabled() && !shaderSky.mode.is("Blur")) {
         ShaderSkyRenderer.getInstance().renderCelestialShader();
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("RETURN")}
   )
   private void publishWorldRenderEvent(
      ObjectAllocator allocator,
      RenderTickCounter tickCounter,
      boolean renderBlockOutline,
      Camera camera,
      Matrix4f positionMatrix,
      Matrix4f basicProjectionMatrix,
      Matrix4f projectionMatrix,
      GpuBufferSlice fogBuffer,
      Vector4f fogColor,
      boolean renderSky,
      CallbackInfo ci
   ) {
      MatrixStack stack = new MatrixStack();
      Matrix4f basePositionMatrix = new Matrix4f(positionMatrix);
      stack.multiplyPositionMatrix(new Matrix4f(basePositionMatrix));
      new EventRender3D(stack, tickCounter.getTickProgress(true)).hook();
      ShaderEsp.getInstance().customFboReference = this.entityOutlineFramebuffer;
      if (ShaderEsp.getInstance().isEnabled()) {
         ShaderEsp.getInstance().onRender3D();
      }

      ShaderSky shaderSky = ShaderSky.getInstance();
      if (shaderSky != null && shaderSky.isEnabled()) {
         ShaderSkyRenderer.getInstance().renderSky();
      }
   }

   @Inject(
      method = {"hasBlindnessOrDarkness"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onHasBlindnessOrDarkness(Camera camera, CallbackInfoReturnable<Boolean> cir) {
      NoRender noRender = NoRender.getInstance();
      if (noRender != null && noRender.isEnabled()) {
         if (camera.getFocusedEntity() instanceof LivingEntity livingEntity) {
            boolean hasBlindness = livingEntity.hasStatusEffect(StatusEffects.BLINDNESS);
            boolean hasDarkness = livingEntity.hasStatusEffect(StatusEffects.DARKNESS);
            if (noRender.ignoreZalupa.getValue() && hasBlindness && !hasDarkness) {
               cir.setReturnValue(false);
            }

            if (noRender.ignoreZalupa.getValue() && hasDarkness && !hasBlindness) {
               cir.setReturnValue(false);
            }

            if (noRender.ignoreZalupa.getValue()) {
               cir.setReturnValue(false);
            }
         }
      }
   }

   @Inject(
      method = {"setupFrustum"},
      at = {@At("RETURN")}
   )
   private void nightshift$captureFrustum(Matrix4f projection, Matrix4f frustumMatrix, Vec3d pos, CallbackInfoReturnable<Frustum> cir) {
      ZenithFrustumCapture.II1Il11l111II11IIl((Frustum)cir.getReturnValue());
   }

   @Inject(
      method = {"pushEntityRenders"},
      at = {@At("HEAD")}
   )
   private void nightshift$captureTerrainDepth(MatrixStack stack, WorldRenderState state, OrderedRenderCommandQueue queue, CallbackInfo ci) {
      if (WeatherGlossPass.l1I1IlllIlI(this.client.gameRenderer.getCamera())) {
         WeatherTerrainDepth.IllIlIl1l111III1l1111ll11I1ll();
      }
   }

   @Inject(
      method = {"renderSky"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/FramePass;setRenderer(Ljava/lang/Runnable;)V",
         shift = Shift.AFTER
      )}
   )
   private void nightshift$renderSkyEffects(FrameGraphBuilder builder, Camera camera, GpuBufferSlice fogBuffer, CallbackInfo ci) {
      int w = this.client.getFramebuffer().textureWidth;
      int h = this.client.getFramebuffer().textureHeight;
      WeatherSkyPass.l1I1IlllIlI(builder, w, h, this.framebufferSet, camera);
   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void nightshift$captureWorldMatrix(
      ObjectAllocator allocator,
      RenderTickCounter tickCounter,
      boolean renderBlockOutline,
      Camera camera,
      Matrix4f positionMatrix,
      Matrix4f basicProjectionMatrix,
      Matrix4f projectionMatrix,
      GpuBufferSlice fogBuffer,
      Vector4f fogColor,
      boolean renderSky,
      CallbackInfo ci
   ) {
      nightshift$worldMatrix.set(positionMatrix);
   }

   @Inject(
      method = {"render"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/FrameGraphBuilder;run(Lnet/minecraft/client/util/memory/ObjectAllocator;Lnet/minecraft/client/render/FrameGraphBuilder$Profiler;)V"
      )}
   )
   private void nightshift$appendWorldTweaks(
      ObjectAllocator allocator,
      RenderTickCounter tickCounter,
      boolean renderBlockOutline,
      Camera camera,
      Matrix4f positionMatrix,
      Matrix4f basicProjectionMatrix,
      Matrix4f projectionMatrix,
      GpuBufferSlice fogBuffer,
      Vector4f fogColor,
      boolean renderSky,
      CallbackInfo ci,
      @Local FrameGraphBuilder builder
   ) {
      int w = this.client.getFramebuffer().textureWidth;
      int h = this.client.getFramebuffer().textureHeight;
      boolean gloss = WeatherGlossPass.l1I1IlllIlI(builder, w, h, this.framebufferSet, camera);
      if (!gloss) {
         WorldGradePass.II1Il11l111II11IIl(builder, w, h, this.framebufferSet, camera);
      }

      if (WorldWeather.INSTANCE.shouldRenderWorldPass()) {
         FramePass pass = builder.createPass("nightshift_weather");
         this.framebufferSet.mainFramebuffer = pass.transfer(this.framebufferSet.mainFramebuffer);
         pass.setRenderer(() -> WorldWeather.INSTANCE.renderWorldPass(nightshift$worldMatrix));
      }

      WeatherBlizzardPass.II1Il11l111II11IIl(builder, w, h, this.framebufferSet, camera);
   }

   @Inject(
      method = {"renderWeather"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void nightshift$skipVanillaWeather(FrameGraphBuilder builder, GpuBufferSlice fogBuffer, CallbackInfo ci) {
      if (WorldWeather.INSTANCE.shouldHideVanillaWeather()) {
         ci.cancel();
      }
   }
}
