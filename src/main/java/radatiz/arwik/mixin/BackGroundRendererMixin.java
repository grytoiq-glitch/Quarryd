package radatiz.arwik.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.AtmosphericFogModifier;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.render.fog.FogModifier;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radatiz.arwik.manager.event_impl.FogEvent;
import radatiz.arwik.module.impl.render.worldtweaks.FogStateCapture;
import radatiz.arwik.utils.colors.ColorUtil;

@Environment(EnvType.CLIENT)
@Mixin({FogRenderer.class})
public class BackGroundRendererMixin {
   @Unique
   private FogModifier nightshift$appliedModifier;

   @Inject(
      method = {"applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;"},
      at = {@At("HEAD")}
   )
   private void onApplyFogHead(
      Camera camera, int fogType, RenderTickCounter tickCounter, float viewDistance, ClientWorld world, CallbackInfoReturnable<Vector4f> cir
   ) {
      this.nightshift$appliedModifier = null;
   }

   @Inject(
      method = {"applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/fog/FogModifier;applyStartEndModifier(Lnet/minecraft/client/render/fog/FogData;Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/world/ClientWorld;FLnet/minecraft/client/render/RenderTickCounter;)V"
      )}
   )
   private void captureModifier(
      Camera camera,
      int fogType,
      RenderTickCounter tickCounter,
      float viewDistance,
      ClientWorld world,
      CallbackInfoReturnable<Vector4f> cir,
      @Local FogModifier modifier
   ) {
      this.nightshift$appliedModifier = modifier;
   }

   @Inject(
      method = {"applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/render/fog/FogData;renderDistanceEnd:F",
         opcode = 181,
         shift = Shift.AFTER
      )}
   )
   private void onFogComputed(
      Camera camera,
      int fogType,
      RenderTickCounter tickCounter,
      float viewDistance,
      ClientWorld world,
      CallbackInfoReturnable<Vector4f> cir,
      @Local Vector4f fogColor,
      @Local FogData fogData
   ) {
      FogEvent event = new FogEvent();
      event.setInitialColor(pack(fogColor));
      event.setInitialDistance(fogData.renderDistanceEnd);
      event.setInitialStart(fogData.renderDistanceStart);
      event.setAtmospheric(this.nightshift$appliedModifier instanceof AtmosphericFogModifier || this.nightshift$appliedModifier == null);
      event.hook();
      if (event.isCancelled()) {
         float end = event.getDistance();
         float start = Float.isNaN(event.getRenderDistanceStart()) ? Math.min(2.0F, end * 0.25F) : Math.min(event.getRenderDistanceStart(), end);
         fogData.environmentalStart = Float.MAX_VALUE;
         fogData.environmentalEnd = Float.MAX_VALUE;
         fogData.renderDistanceStart = start;
         fogData.renderDistanceEnd = end;
         fogData.skyEnd = end;
         fogData.cloudEnd = end;
         int color = event.getColor();
         fogColor.set(ColorUtil.redf(color), ColorUtil.greenf(color), ColorUtil.bluef(color), ColorUtil.alphaf(color));
      }
   }

   @Inject(
      method = {"applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"
      )}
   )
   private void captureFogState(
      Camera camera,
      int fogType,
      RenderTickCounter tickCounter,
      float viewDistance,
      ClientWorld world,
      CallbackInfoReturnable<Vector4f> cir,
      @Local Vector4f fogColor,
      @Local FogData fogData
   ) {
      FogStateCapture.II1Il11l111II11IIl(fogColor, fogData);
   }

   private static int pack(Vector4f c) {
      return clamp255(c.w) << 24 | clamp255(c.x) << 16 | clamp255(c.y) << 8 | clamp255(c.z);
   }

   private static int clamp255(float v) {
      return Math.clamp((long)(v * 255.0F + 0.5F), 0, 255);
   }
}
