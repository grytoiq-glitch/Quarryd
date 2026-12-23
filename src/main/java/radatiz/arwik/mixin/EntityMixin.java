package radatiz.arwik.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.TravelPostEvent;
import radatiz.arwik.module.impl.combat.HitBoxes;
import radatiz.arwik.module.impl.player.NoPush;
import radatiz.arwik.module.impl.render.ShaderEsp;
import radatiz.arwik.module.impl.render.worldtweaks.RealRainGradientExt;
import radatiz.arwik.module.impl.render.worldtweaks.WorldWeather;
import radatiz.arwik.utils.annotation.IMinecraft;

@Environment(EnvType.CLIENT)
@Mixin({Entity.class})
public class EntityMixin implements IMinecraft {
   @ModifyExpressionValue(
      method = {"move"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/Entity;isLogicalSideForUpdatingMovement()Z",
         ordinal = 1
      )}
   )
   public boolean fixFalldistanceValue(boolean original) {
      return (Object)this == mc.player ? true : original;
   }

   @Inject(
      method = {"getTargetingMargin"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void client$getTargetingMargin(CallbackInfoReturnable<Float> cir) {
      Entity self = (Entity)(Object)this;
      if (self instanceof PlayerEntity) {
         if (HitBoxes.get().isEnabled()) {
            if (!(self instanceof PlayerEntity player && Client.get().friendManager().isFriend(player.getName().getString()))) {
               float base = (Float)cir.getReturnValue();
               float extra = HitBoxes.get().size.getValue();
               cir.setReturnValue(base + extra);
            }
         }
      }
   }

   @Inject(
      method = {"isGlowing"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void espMarkGlowing(CallbackInfoReturnable<Boolean> cir) {
      if (!(Boolean)cir.getReturnValue()) {
         ShaderEsp esp = ShaderEsp.getInstance();
         if (esp != null && esp.isEnabled() && ShaderEsp.isEspTarget((Entity)(Object)this)) {
            cir.setReturnValue(true);
         }
      }
   }

   @Inject(
      method = {"getTeamColorValue"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void espFriendTeamColor(CallbackInfoReturnable<Integer> cir) {
      ShaderEsp esp = ShaderEsp.getInstance();
      if (esp != null && esp.isEnabled()) {
         Entity self = (Entity)(Object)this;
         if (self instanceof PlayerEntity p) {
            if (Client.get().friendManager().isFriend(p.getName().getString())) {
               cir.setReturnValue(5635925);
            }
         }
      }
   }

   @Inject(
      method = {"pushAwayFrom"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onPushAwayFrom(Entity entity, CallbackInfo ci) {
      Entity self = (Entity)(Object)this;
      if (self instanceof ClientPlayerEntity) {
         NoPush noPush = NoPush.get();
         if (noPush != null && noPush.isEnabled()) {
            if (entity instanceof PlayerEntity && noPush.entity.getValue()) {
               ci.cancel();
            } else if (entity instanceof LivingEntity && !(entity instanceof PlayerEntity) && noPush.entity.getValue()) {
               ci.cancel();
            }
         }
      }
   }

   @Inject(
      method = {"isBeingRainedOn"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void nightshift$realRainCheck(CallbackInfoReturnable<Boolean> cir) {
      Entity self = (Entity)(Object)this;
      if (self.getEntityWorld() instanceof ClientWorld && RealRainGradientExt.shouldOverrideRainCheck()) {
         cir.setReturnValue(RealRainGradientExt.isEntityBeingRainedOn(self));
      }
   }

   @Inject(
      method = {"playStepSound"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void nightshift$weatherStep(BlockPos pos, BlockState state, CallbackInfo ci) {
      if (WorldWeather.INSTANCE.onEntityStep((Entity)(Object)this, state)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"updateVelocity"},
      at = {@At("TAIL")}
   )
   private void zenith$movePost(float speed, Vec3d movementInput, CallbackInfo ci) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client != null && client.player != null && (Object)this == client.player) {
         new TravelPostEvent(speed, movementInput).hook();
      }
   }
}
