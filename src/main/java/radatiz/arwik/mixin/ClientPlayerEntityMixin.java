package radatiz.arwik.mixin;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.ActionEvent;
import radatiz.arwik.manager.event_impl.CanSprintEvent;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.event_impl.MotionEvent;
import radatiz.arwik.manager.event_impl.MoveEvent;
import radatiz.arwik.manager.event_impl.PostMotionEvent;
import radatiz.arwik.manager.event_impl.UsingItemEvent;
import radatiz.arwik.module.impl.player.LockSlot;
import radatiz.arwik.module.impl.player.NoPush;
import radatiz.arwik.utils.annotation.IMinecraft;

@Environment(EnvType.CLIENT)
@Mixin({ClientPlayerEntity.class})
public abstract class ClientPlayerEntityMixin extends AbstractClientPlayerEntity {
   @Shadow
   public float renderPitch;
   @Shadow
   public float renderYaw;
   @Shadow
   public float lastRenderPitch;
   @Shadow
   public float lastRenderYaw;

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void onTickHead(CallbackInfo ci) {
      new EventUpdate().hook();
   }

   @Shadow
   public abstract boolean isUsingItem();

   public ClientPlayerEntityMixin(ClientWorld world, GameProfile profile) {
      super(world, profile);
   }

   @Redirect(
      method = {"applyMovementSpeedFactors"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/math/Vec2f;multiply(F)Lnet/minecraft/util/math/Vec2f;",
         ordinal = 1
      )
   )
   private Vec2f cancelItemSlowdown(Vec2f vec2f, float multiplier) {
      UsingItemEvent event = new UsingItemEvent((byte)1);
      event.hook();
      return event.isCancelled() && this.isUsingItem() && !this.hasVehicle() ? vec2f.multiply(1.0F) : vec2f.multiply(multiplier);
   }

   @ModifyVariable(
      method = {"sendSprintingPacket"},
      at = @At(
         value = "STORE",
         ordinal = 0
      ),
      ordinal = 0
   )
   private boolean modifySprintingFlag(boolean flag) {
      ActionEvent actionEvent = new ActionEvent(flag);
      actionEvent.hook();
      return actionEvent.isSprintState();
   }

   @Inject(
      method = {"tickMovementInput"},
      at = {@At("TAIL")}
   )
   private void fixCameraRenderAngles(CallbackInfo ci) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.player != null && mc.player == (Object)this) {
         Camera camera = mc.gameRenderer.getCamera();
         this.renderPitch = this.lastRenderPitch + (camera.getPitch() - this.lastRenderPitch) * 0.5F;
         this.renderYaw = this.lastRenderYaw + (camera.getYaw() - this.lastRenderYaw) * 0.5F;
      }
   }

   @Inject(
      method = {"sendMovementPackets"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void preMotion(CallbackInfo ci) {
      MotionEvent event = new MotionEvent(this.getX(), this.getY(), this.getZ(), this.getYaw(1.0F), this.getPitch(1.0F), this.isOnGround());
      event.hook();
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"sendMovementPackets"},
      at = {@At("RETURN")}
   )
   private void postMotion(CallbackInfo ci) {
      new PostMotionEvent().hook();
   }

   @Inject(
      method = {"canSprint"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void zenith$canSprint(boolean allowTouchingWater, CallbackInfoReturnable<Boolean> cir) {
      CanSprintEvent event = new CanSprintEvent((Boolean)cir.getReturnValue());
      event.hook();
      cir.setReturnValue(event.isCancelled() || event.canSprint());
   }

   @Inject(
      method = {"pushOutOfBlocks"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void pushOutOfBlocks(double x, double z, CallbackInfo ci) {
      NoPush noPush = Client.get().moduleManager().get(NoPush.class);
      if (noPush.block.getValue() && noPush.isEnabled()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"dropSelectedItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onDropSelectedItem(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
      LockSlot lockSlot = Client.get().moduleManager().get(LockSlot.class);
      if (lockSlot != null && lockSlot.isEnabled()) {
         int slot = IMinecraft.mc.player.getInventory().getSelectedSlot();
         if (lockSlot.isSlotLocked(slot) || lockSlot.isDropProtected(IMinecraft.mc.player.getMainHandStack(), slot)) {
            cir.setReturnValue(false);
         }
      }
   }

   @Shadow
   protected abstract void autoJump(float var1, float var2);

   @Inject(
      method = {"move"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V"
      )},
      cancellable = true
   )
   public void onMoveHook(MovementType movementType, Vec3d movement, CallbackInfo ci) {
      MoveEvent event = new MoveEvent(movement);
      event.hook();
      double d = this.getX();
      double e = this.getZ();
      super.move(movementType, event.getMovement());
      this.autoJump((float)(this.getX() - d), (float)(this.getZ() - e));
      ci.cancel();
   }
}
