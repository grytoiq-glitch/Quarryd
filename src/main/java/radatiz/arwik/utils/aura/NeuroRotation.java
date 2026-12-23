package radatiz.arwik.utils.aura;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.manager.neuro.NeuroManager;
import radatiz.arwik.manager.neuro.NeuroModel;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.impl.combat.AttackAura;
import radatiz.arwik.module.impl.combat.aura.RotationAura;
import radatiz.arwik.utils.math.MathUtil;

@Environment(EnvType.CLIENT)
public class NeuroRotation implements RotationAura {
   public boolean initialized;
   public float lastCameraYaw;
   public float lastCameraPitch;
   public float prevAppliedYaw;
   public float prevAppliedPitch;
   public float lastHitX = 0.5F;
   public float lastHitY = 0.5F;
   public float lastHitZ = 0.5F;
   public float lastSmoothness = 1.0F;
   public float lastPeak = 0.0F;
   public int sinceAttack = 999;

   @Override
   public void onRotation(AttackAura aura, LivingEntity target, float[] ranges, boolean canAttack) {
      boolean attack = UAttack.shouldAttack(target, false, true, true, -100L, ranges);
      float cameraYaw = Rotation.cameraYaw();
      float cameraPitch = Rotation.cameraPitch();
      if (!this.initialized) {
         this.lastCameraYaw = cameraYaw;
         this.lastCameraPitch = cameraPitch;
         this.initialized = true;
      }

      float appliedYaw = MathHelper.wrapDegrees(cameraYaw - this.lastCameraYaw);
      float appliedPitch = cameraPitch - this.lastCameraPitch;
      Vec3d center = target.getBoundingBox().getCenter().subtract(mc.player.getEyePos());
      float centerYaw = LKzLlu2D(center);
      float centerPitch = OTlOB01GZ(center);
      float yawErr = MathHelper.wrapDegrees(centerYaw - cameraYaw);
      float pitchErr = centerPitch - cameraPitch;
      float distance = (float)mc.player.getEyePos().distanceTo(target.getBoundingBox().getCenter());
      if (aura.justAttacked) {
         aura.justAttacked = false;
         this.sinceAttack = 0;
      } else {
         this.sinceAttack = Math.min(this.sinceAttack + 1, 999);
      }

      float[] move = NeuroManager.get().nextMove(yawErr, pitchErr, Math.min(this.sinceAttack, 60));
      if (move != null) {
         float replayYaw = cameraYaw + move[0];
         float replayPitch = MathHelper.clamp(cameraPitch + move[1], -90.0F, 90.0F);
         RotationProcess.update(
            new Rotation(replayYaw, replayPitch),
            Math.max(Math.abs(move[0]), 1.0F),
            Math.max(Math.abs(move[1]), 1.0F),
            MathUtil.randomInt(900, 1424),
            MathUtil.randomInt(900, 1424),
            MathUtil.randomInt(3, 5),
            15,
            false
         );
         this.prevAppliedYaw = appliedYaw;
         this.prevAppliedPitch = appliedPitch;
         this.lastCameraYaw = cameraYaw;
         this.lastCameraPitch = cameraPitch;
      } else {
         double[] features = NeuroModel.features(
            yawErr,
            pitchErr,
            appliedYaw,
            appliedPitch,
            this.prevAppliedYaw,
            this.prevAppliedPitch,
            this.lastHitX,
            this.lastHitY,
            this.lastHitZ,
            distance,
            this.lastSmoothness,
            this.lastPeak
         );
         NeuroModel.Prediction prediction = NeuroManager.get().predictDetailed(features);
         this.lastHitX = prediction.hitX;
         this.lastHitY = prediction.hitY;
         this.lastHitZ = prediction.hitZ;
         this.lastSmoothness = prediction.smoothness;
         this.lastPeak = prediction.peak;
         Vec3d aimPoint = this.HNhdoAaH9fP(target.getBoundingBox(), prediction);
         Vec3d aim = aimPoint.subtract(mc.player.getEyePos());
         float baseYaw = LKzLlu2D(aim);
         float basePitch = OTlOB01GZ(aim);
         float aimYawDelta = MathHelper.wrapDegrees(baseYaw - cameraYaw);
         float aimPitchDelta = basePitch - cameraPitch;
         float aimError = (float)Math.hypot(aimYawDelta, aimPitchDelta);
         float styleScale = MathHelper.clamp(1.0F - aimError / 35.0F, 0.15F, 1.0F);
         float jitterScale = 1.0F + (1.0F - prediction.smoothness) * 0.9F;
         float styleYaw = (prediction.yawShake + prediction.yawLead * 0.16F + prediction.yawAccel * 0.05F) * styleScale * jitterScale;
         float stylePitch = (prediction.pitchShake + prediction.pitchLead * 0.16F + prediction.pitchAccel * 0.05F) * styleScale * jitterScale;
         float[] handJitter = NeuroManager.get().nextJitter((float)Math.hypot(appliedYaw, appliedPitch));
         float jitterYaw = MathHelper.clamp(handJitter[0], -8.0F, 8.0F);
         float jitterPitch = MathHelper.clamp(handJitter[1], -5.0F, 5.0F);
         float yaw = baseYaw + styleYaw + jitterYaw;
         float pitch = MathHelper.clamp(basePitch + stylePitch + jitterPitch, -90.0F, 90.0F);
         float yawDelta = MathHelper.wrapDegrees(yaw - cameraYaw);
         float pitchDelta = pitch - cameraPitch;
         float peakBoost = prediction.peak * 18.0F;
         float yawSpeed = MathHelper.clamp(Math.max(prediction.yawSpeed, Math.abs(aimYawDelta) * 0.6F) + peakBoost, 0.0F, 80.0F);
         float pitchSpeed = MathHelper.clamp(Math.max(prediction.pitchSpeed, Math.abs(aimPitchDelta) * 0.03F) + peakBoost * 0.4F, 0.0F, 11.0F);
         RotationProcess.update(
            new Rotation(yaw, pitch), yawSpeed, pitchSpeed, MathUtil.randomInt(900, 1424), MathUtil.randomInt(900, 1424), MathUtil.randomInt(3, 5), 15, false
         );
         this.prevAppliedYaw = appliedYaw;
         this.prevAppliedPitch = appliedPitch;
         this.lastCameraYaw = cameraYaw;
         this.lastCameraPitch = cameraPitch;
      }
   }

   public Vec3d HNhdoAaH9fP(Box box, NeuroModel.Prediction prediction) {
      return new Vec3d(
         MathHelper.lerp(prediction.hitX, box.minX, box.maxX),
         MathHelper.lerp(prediction.hitY, box.minY, box.maxY),
         MathHelper.lerp(prediction.hitZ, box.minZ, box.maxZ)
      );
   }

   public static float LKzLlu2D(Vec3d aim) {
      return (float)Math.toDegrees(Math.atan2(-aim.x, aim.z));
   }

   public static float OTlOB01GZ(Vec3d aim) {
      return (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(aim.y, Math.hypot(aim.x, aim.z))), -90.0, 90.0);
   }
}
