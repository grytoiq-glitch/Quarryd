package radatiz.arwik.module.impl.combat.aura.rotation;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.impl.combat.AttackAura;
import radatiz.arwik.module.impl.combat.aura.RotationAura;
import radatiz.arwik.utils.aura.UAttack;
import radatiz.arwik.utils.aura.UBoxPoints;
import radatiz.arwik.utils.math.MathUtil;

@Environment(EnvType.CLIENT)
public class FunTimeRotation implements RotationAura {
   public long jitterSwitchTime = ThreadLocalRandom.current().nextLong(1000L, 2001L);
   public long nextJitterSwitch = System.currentTimeMillis() + this.jitterSwitchTime;
   public int currentJitterPreset = 0;
   public int nextJitterPreset = 1;
   public long speedSwitchTime = ThreadLocalRandom.current().nextLong(2000L, 4001L);
   public long nextSpeedSwitch = System.currentTimeMillis() + this.speedSwitchTime;
   public int currentSpeedPreset = 0;
   public int nextSpeedPreset = 1;
   public static final long JITTER_SWITCH_TIME = 1000L;
   public float lastYawJitter;
   public float lastPitchJitter;
   public static final long SPEED_SWITCH_TIME = 2500L;
   public float lastYawSpeed;
   public float lastPitchSpeed;
   public final FunTimeRotation.JitterPreset[] jitterPresets = new FunTimeRotation.JitterPreset[]{new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.cos(t / 90.0) * 12.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.sin(t / 90.0) * 16.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.sin(t / 70.0) * 12.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.cos(t / 80.0) * 11.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.sin(t / 65.0) * 14.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.sin(t / 90.0) * 10.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.cos(t / 70.0) * 12.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.sin(t / 111.0) * 13.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.sin(t / 66.0) * 12.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.cos(t / 66.0) * 12.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.sin(t / 125.0) * 13.5);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.cos(t / 135.0) * 13.5);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.sin(t / 90.0) * 12.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.cos(t / 70.0) * 7.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.sin(t / 240.0) * 14.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.cos(t / 240.0) * 14.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.cos(t / 133.0) * 11.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.sin(t / 142.0) * 11.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.sin(t / 35.0) * 8.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.cos(t / 110.0) * 18.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.cos(t / 130.0 + 0.8) * 20.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.sin(t / 95.0) * 8.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.sin(t / 65.0 + 2.1) * 16.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.cos(t / 45.0) * 14.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.cos(t / 42.0) * 9.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.sin(t / 38.0) * 17.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.sin(t / 160.0) * 22.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.cos(t / 140.0) * 5.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.cos(t / 48.0 + 1.2) * 13.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.sin(t / 68.0 + 0.4) * 15.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.sin(t / 28.0) * 10.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.cos(t / 85.0) * 20.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.cos(t / 100.0) * 7.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.sin(t / 55.0) * 22.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.sin(t / 52.0 + 2.7) * 17.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.cos(t / 92.0 + 1.3) * 11.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.cos(t / 74.0) * 14.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.sin(t / 33.0) * 13.0);
      }
   }, new FunTimeRotation.JitterPreset() {
      @Override
      public float getYaw(long t) {
         return (float)(Math.sin(t / 115.0 + 0.5) * 19.0);
      }

      @Override
      public float getPitch(long t) {
         return (float)(Math.cos(t / 58.0 + 2.4) * 16.0);
      }
   }};
   public final FunTimeRotation.SpeedPreset[] speedPresets = new FunTimeRotation.SpeedPreset[]{new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 40.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 12.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 55.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 15.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 30.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 10.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 48.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 18.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 60.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 14.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 35.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 16.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 50.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 13.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 44.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 17.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 58.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 11.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 32.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 19.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 46.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 12.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 53.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 15.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 37.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 18.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 42.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 13.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 57.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 16.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 34.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 11.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 49.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 20.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 62.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 14.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 39.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 17.0F;
      }
   }, new FunTimeRotation.SpeedPreset() {
      @Override
      public float getYawSpeed() {
         return 52.0F;
      }

      @Override
      public float getPitchSpeed() {
         return 12.0F;
      }
   }};

   @Override
   public void onRotation(AttackAura aura, LivingEntity target, float[] ranges, boolean canAttack) {
      if (!mc.player.isSubmergedInWater()) {
         Vec3d vec = UBoxPoints.getBestVector3dOnEntityBox(target.getBoundingBox()).subtract(mc.player.getEyePos()).normalize();
         float rawYaw = (float)Math.toDegrees(Math.atan2(-vec.x, vec.z));
         float rawPitch = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec.y, Math.hypot(vec.x, vec.z))), -90.0, 90.0);
         float randomBoga = (float)(
            MathUtil.randomLerp(-1.0F, 1.0F) * MathUtil.random(-1.0, 1.0) * MathUtil.randomInt(-2, 2)
               * ThreadLocalRandom.current().nextDouble(-4.3535F, 3.3553F)
         );
         long currentTime = System.currentTimeMillis();
         int presetIndex = (int)(currentTime / 1000L % this.jitterPresets.length);
         if (currentTime >= this.nextJitterSwitch) {
            this.currentJitterPreset = this.nextJitterPreset;
            this.nextJitterPreset = ThreadLocalRandom.current().nextInt(this.jitterPresets.length);

            while (this.nextJitterPreset == this.currentJitterPreset) {
               this.nextJitterPreset = ThreadLocalRandom.current().nextInt(this.jitterPresets.length);
            }

            this.jitterSwitchTime = ThreadLocalRandom.current().nextLong(1000L, 2001L);
            this.nextJitterSwitch = currentTime + this.jitterSwitchTime;
         }

         FunTimeRotation.JitterPreset currentPreset = this.jitterPresets[this.currentJitterPreset];
         FunTimeRotation.JitterPreset nextPreset = this.jitterPresets[this.nextJitterPreset];
         float blend = 1.0F - (float)(this.nextJitterSwitch - currentTime) / (float)this.jitterSwitchTime;
         blend = MathHelper.clamp(blend, 0.0F, 1.0F);
         blend = blend * blend * (3.0F - 2.0F * blend);
         blend = blend * blend * (3.0F - 2.0F * blend);
         float currentYaw = currentPreset.getYaw(currentTime);
         float nextYaw = nextPreset.getYaw(currentTime);
         float currentPitch = currentPreset.getPitch(currentTime);
         float nextPitch = nextPreset.getPitch(currentTime);
         float yawJitter = MathHelper.lerp(blend, currentYaw, nextYaw);
         float pitchJitter = MathHelper.lerp(blend, currentPitch, nextPitch);
         this.lastYawJitter = this.lastYawJitter + (yawJitter - this.lastYawJitter) * 0.6F;
         this.lastPitchJitter = this.lastPitchJitter + (pitchJitter - this.lastPitchJitter) * 0.6F;
         yawJitter = this.lastYawJitter;
         pitchJitter = this.lastPitchJitter;
         canAttack = UAttack.shouldAttack(target, false, true, true, (long)(-MathUtil.random(150.0, 250.0)), ranges);
         long speedTime = System.currentTimeMillis();
         if (speedTime >= this.nextSpeedSwitch) {
            this.currentSpeedPreset = this.nextSpeedPreset;
            this.nextSpeedPreset = ThreadLocalRandom.current().nextInt(this.speedPresets.length);

            while (this.nextSpeedPreset == this.currentSpeedPreset) {
               this.nextSpeedPreset = ThreadLocalRandom.current().nextInt(this.speedPresets.length);
            }

            this.speedSwitchTime = ThreadLocalRandom.current().nextLong(2000L, 4001L);
            this.nextSpeedSwitch = speedTime + this.speedSwitchTime;
         }

         FunTimeRotation.SpeedPreset currentSpeed = this.speedPresets[this.currentSpeedPreset];
         FunTimeRotation.SpeedPreset nextSpeed = this.speedPresets[this.nextSpeedPreset];
         float speedBlend = 1.0F - (float)(this.nextSpeedSwitch - speedTime) / (float)this.speedSwitchTime;
         speedBlend = MathHelper.clamp(speedBlend, 0.0F, 1.0F);
         speedBlend = speedBlend * speedBlend * (3.0F - 2.0F * speedBlend);
         speedBlend = speedBlend * speedBlend * (3.0F - 2.0F * speedBlend);
         float targetYawSpeed = MathHelper.lerp(speedBlend, currentSpeed.getYawSpeed(), nextSpeed.getYawSpeed());
         float targetPitchSpeed = MathHelper.lerp(speedBlend, currentSpeed.getPitchSpeed(), nextSpeed.getPitchSpeed());
         this.lastYawSpeed = this.lastYawSpeed + (targetYawSpeed - this.lastYawSpeed) * 0.5F;
         this.lastPitchSpeed = this.lastPitchSpeed + (targetPitchSpeed - this.lastPitchSpeed) * 0.5F;
         float speed = this.lastYawSpeed + MathUtil.randomLerp(-2.5F, 2.5F);
         float speed2 = this.lastPitchSpeed + MathUtil.randomLerp(-1.0F, 1.0F);
         if (aura.pitchFlickActive) {
            if (System.currentTimeMillis() > aura.pitchFlickEndTime) {
               aura.pitchFlickActive = false;
            } else {
               AttackAura.lastYaw = AttackAura.lastYaw + MathUtil.random(-60.0, 60.0);
            }
         }

         if (canAttack) {
            if (!aura.pitchFlickActive) {
               AttackAura.lastPitch = rawPitch;
            }

            if (!aura.pitchFlickActive) {
               AttackAura.lastYaw = rawYaw;
            }
         }

         if (aura.justAttacked && System.currentTimeMillis() >= aura.attackFlickAt) {
            aura.justAttacked = false;
         }

         RotationProcess.update(
            new Rotation(AttackAura.lastYaw + yawJitter, AttackAura.lastPitch + pitchJitter),
            speed,
            speed2,
            MathUtil.randomLerp(10.124812F, 20.412842F),
            MathUtil.randomLerp(10.124812F, 20.412842F),
            0,
            1,
            false
         );
      }
   }

   @Environment(EnvType.CLIENT)
   public interface JitterPreset {
      float getYaw(long var1);

      float getPitch(long var1);
   }

   @Environment(EnvType.CLIENT)
   public interface SpeedPreset {
      float getYawSpeed();

      float getPitchSpeed();
   }
}
