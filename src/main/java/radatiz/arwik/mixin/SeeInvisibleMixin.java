package radatiz.arwik.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import radatiz.arwik.module.impl.render.SeeInvisible;
import radatiz.arwik.utils.annotation.IMinecraft;

@Environment(EnvType.CLIENT)
@Mixin({LivingEntityRenderer.class})
public abstract class SeeInvisibleMixin<T extends LivingEntity, S extends LivingEntityRenderState> implements IMinecraft {
   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void seeInvisible_forceVisible(T entity, S state, float tickDelta, CallbackInfo ci) {
      if (SeeInvisible.get().isEnabled()) {
         if (entity instanceof PlayerEntity) {
            if (entity != mc.player) {
               if (entity.isInvisible()) {
                  state.invisibleToPlayer = false;
               }
            }
         }
      }
   }

   @Redirect(
      method = {"getRenderLayer"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/RenderLayers;itemEntityTranslucentCull(Lnet/minecraft/util/Identifier;)Lnet/minecraft/client/render/RenderLayer;"
      )
   )
   private RenderLayer seeInvisible_layer(Identifier texture) {
      return SeeInvisible.get().isEnabled() && (Object)this instanceof PlayerEntityRenderer
         ? RenderLayers.entityTranslucent(texture, true)
         : RenderLayers.itemEntityTranslucentCull(texture);
   }

   @ModifyArg(
      method = {"render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/math/ColorHelper;mix(II)I"
      ),
      index = 0
   )
   private int seeInvisible_mixColor(int original) {
      if (!SeeInvisible.get().isEnabled()) {
         return original;
      } else {
         return !((Object)this instanceof PlayerEntityRenderer) ? original : SeeInvisible.get().getAlpha() << 24 | 16777215;
      }
   }
}
