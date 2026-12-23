package radatiz.arwik.manager.event_impl;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import radatiz.arwik.manager.events.CancellableEvent;

@Environment(EnvType.CLIENT)
public class HandAnimationEvent extends CancellableEvent {
   public MatrixStack matrices;
   public Hand hand;
   public float swingProgress;
   public float equipProgress;
   public Arm arm;

   @Generated
   public HandAnimationEvent(MatrixStack matrices, Hand hand, float swingProgress, float equipProgress, Arm arm) {
      this.matrices = matrices;
      this.hand = hand;
      this.swingProgress = swingProgress;
      this.equipProgress = equipProgress;
      this.arm = arm;
   }

   @Generated
   public MatrixStack getMatrices() {
      return this.matrices;
   }

   @Generated
   public Hand getHand() {
      return this.hand;
   }

   @Generated
   public float getSwingProgress() {
      return this.swingProgress;
   }

   @Generated
   public float getEquipProgress() {
      return this.equipProgress;
   }

   @Generated
   public Arm getArm() {
      return this.arm;
   }

   @Generated
   public void setMatrices(MatrixStack matrices) {
      this.matrices = matrices;
   }

   @Generated
   public void setHand(Hand hand) {
      this.hand = hand;
   }

   @Generated
   public void setSwingProgress(float swingProgress) {
      this.swingProgress = swingProgress;
   }

   @Generated
   public void setEquipProgress(float equipProgress) {
      this.equipProgress = equipProgress;
   }

   @Generated
   public void setArm(Arm arm) {
      this.arm = arm;
   }
}
