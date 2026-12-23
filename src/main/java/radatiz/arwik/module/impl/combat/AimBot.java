package radatiz.arwik.module.impl.combat;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.manager.event_impl.EventLook;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.aura.GCDUtil;
import radatiz.arwik.utils.aura.RayTraceUtil;
import radatiz.arwik.utils.aura.UBoxPoints;

@ModuleInfo(
   name = "Aim Assist",
   desc = "Автоматически наводит прицел на врагов с симуляцией движений человека",
   category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AimBot extends Module {
   public ModeSetting mode = new ModeSetting(this, "Режим", "Обычный", "Нейро");
   public BooleanSetting player = new BooleanSetting(this, "Атаковать игроков", true);
   public BooleanSetting golyPlayer = new BooleanSetting(this, "Атаковать голых (без брони)", true);
   public BooleanSetting mobs = new BooleanSetting(this, "Атаковать мобов", false);
   public BooleanSetting friend = new BooleanSetting(this, "Атаковать друзей", false);
   public SliderSetting speed = new SliderSetting(this, "Плавность по горизонтали", 0.08F, 0.01F, 1.0F, 0.01F).setVisible(() -> this.mode.is("Обычный"));
   public SliderSetting speed2 = new SliderSetting(this, "Плавность по вертикали", 0.08F, 0.0F, 1.0F, 0.01F).setVisible(() -> this.mode.is("Обычный"));
   public BooleanSetting onlyHelpToInput = new BooleanSetting(this, "Умная остановка (не дергать при наведении)", true)
      .setVisible(() -> this.mode.is("Обычный"));
   public BooleanSetting DynamicSpeed = new BooleanSetting(this, "Умная скорость (Реализм)", true).setVisible(() -> this.mode.is("Обычный"));
   public SliderSetting attackSpeedBoost = new SliderSetting(this, "Доводка при ударе (Множитель)", 1.5F, 1.0F, 3.0F, 0.1F)
      .setVisible(() -> this.mode.is("Обычный") && this.DynamicSpeed.getValue());
   public SliderSetting speedRandomness = new SliderSetting(this, "Случайное изменение скорости", 0.02F, 0.0F, 0.1F, 0.01F)
      .setVisible(() -> this.mode.is("Обычный") && this.DynamicSpeed.getValue());
   public BooleanSetting useNoise = new BooleanSetting(this, "Дрожание прицела (Шум)", true).setVisible(() -> this.mode.is("Обычный"));
   public SliderSetting noiseStrength = new SliderSetting(this, "Сила дрожания", 0.5F, 0.1F, 3.0F, 0.1F)
      .setVisible(() -> this.mode.is("Обычный") && this.useNoise.getValue());
   public SliderSetting noiseSpeed = new SliderSetting(this, "Скорость дрожания", 0.3F, 0.1F, 1.0F, 0.05F)
      .setVisible(() -> this.mode.is("Обычный") && this.useNoise.getValue());
   public SliderSetting neuroHumanity = new SliderSetting(this, "Нейро человечность", 0.65F, 0.0F, 1.0F, 0.05F).setVisible(() -> this.mode.is("Нейро"));
   public SliderSetting neuroReaction = new SliderSetting(this, "Нейро реакция", 120.0F, 20.0F, 300.0F, 10.0F).setVisible(() -> this.mode.is("Нейро"));
   public SliderSetting neuroMaxMouse = new SliderSetting(this, "Нейро скорость мыши", 8.0F, 1.0F, 24.0F, 0.5F).setVisible(() -> this.mode.is("Нейро"));
   public static LivingEntity target;
   public float noiseX = 0.0F;
   public float noiseY = 0.0F;
   public double mouseVelocityX = 0.0;
   public double mouseVelocityY = 0.0;
   public double aimOffsetX = 0.0;
   public double aimOffsetY = 0.5;
   public double aimOffsetZ = 0.0;
   public long nextAimPointUpdate = 0L;
   public long reactionUntil = 0L;
   public int lastTargetId = -1;
   public long neuroCurveStart = 0L;
   public double neuroCurveSide = 1.0;
   public double neuroCurveStrength = 0.0;

   @EventHandler
   public void onEvent(EventUpdate eventUpdate) {
      if (target == null || !this.uFNqtSuwCU(target)) {
         this.sHy13D();
      }

      if (AttackAura.get().typeRotation.is("TriggerBot") && AttackAura.get().isEnabled()) {
         target = AttackAura.target;
      }

      if (target == null || mc.player == null || mc.world == null) {
         target = null;
      }
   }

   @EventHandler
   public void onEvent(EventDisplay eventUpdate) {
      if (!this.mode.is("Нейро")) {
         if (target != null
            && mc.player != null
            && mc.world != null
            && (!this.onlyHelpToInput.getValue() || !RayTraceUtil.rayTraceEntity(mc.player.getYaw(), mc.player.getPitch(), 3.0, target))) {
            Vec3d vec = UBoxPoints.getBestVector3dOnEntityBox(target.getBoundingBox(), false).subtract(mc.player.getEyePos()).normalize();
            if (this.useNoise.getValue()) {
               float maxNoise = this.noiseStrength.getValue();
               float noiseStep = this.noiseSpeed.getValue();
               this.noiseX = this.noiseX + (float)ThreadLocalRandom.current().nextDouble(-noiseStep, noiseStep);
               this.noiseY = this.noiseY + (float)ThreadLocalRandom.current().nextDouble(-noiseStep, noiseStep);
               this.noiseX = MathHelper.clamp(this.noiseX, -maxNoise, maxNoise);
               this.noiseY = MathHelper.clamp(this.noiseY, -maxNoise, maxNoise);
            } else {
               this.noiseX = 0.0F;
               this.noiseY = 0.0F;
            }

            float finalSpeedX = this.speed.getValue();
            float finalSpeedY = this.speed2.getValue();
            if (this.DynamicSpeed.getValue()) {
               float randomFactor = (float)ThreadLocalRandom.current()
                  .nextDouble(-this.speedRandomness.getValue(), this.speedRandomness.getValue().floatValue());
               finalSpeedX += randomFactor;
               finalSpeedY += randomFactor;
               if (mc.player.handSwingProgress > 0.0F) {
                  finalSpeedX *= this.attackSpeedBoost.getValue();
                  finalSpeedY *= this.attackSpeedBoost.getValue();
               }

               finalSpeedX = MathHelper.clamp(finalSpeedX, 0.01F, 1.5F);
               finalSpeedY = MathHelper.clamp(finalSpeedY, 0.0F, 1.5F);
            }

            float targetYaw = (float)Math.toDegrees(Math.atan2(-vec.x, vec.z)) + this.noiseX;
            float currentYaw = mc.player.getYaw();
            float yawDelta = MathHelper.wrapDegrees(targetYaw - currentYaw);
            float smoothYaw = currentYaw + yawDelta * finalSpeedX;
            mc.player.setYaw(GCDUtil.applyGCD(smoothYaw, currentYaw));
            float targetYaw2 = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec.y, Math.hypot(vec.x, vec.z))), -90.0, 90.0) + this.noiseY;
            float currentYaw2 = mc.player.getPitch();
            float yawDelta2 = MathHelper.wrapDegrees(targetYaw2 - currentYaw2);
            float smoothYaw2 = currentYaw2 + yawDelta2 * finalSpeedY;
            mc.player.setPitch(GCDUtil.applyGCD(smoothYaw2, currentYaw2));
         }
      }
   }

   @EventHandler
   public void onLook(EventLook event) {
      if (!this.mode.is("Нейро") || target == null || mc.player == null || mc.world == null) {
         this.G0weJ1QrdWg();
      } else if (!this.uFNqtSuwCU(target)) {
         target = null;
         this.G0weJ1QrdWg();
      } else if (this.onlyHelpToInput.getValue() && RayTraceUtil.rayTraceEntity(mc.player.getYaw(), mc.player.getPitch(), 3.0, target)) {
         this.mouseVelocityX *= 0.55;
         this.mouseVelocityY *= 0.55;
      } else {
         long now = System.currentTimeMillis();
         if (target.getId() != this.lastTargetId) {
            this.lastTargetId = target.getId();
            this.reactionUntil = now + this.neuroReaction.getValue().longValue() + ThreadLocalRandom.current().nextLong(20L, 90L);
            this.nextAimPointUpdate = 0L;
            this.neuroCurveStart = now;
            this.neuroCurveSide = ThreadLocalRandom.current().nextBoolean() ? 1.0 : -1.0;
            this.neuroCurveStrength = ThreadLocalRandom.current().nextDouble(0.55, 1.35);
            this.mouseVelocityX *= 0.25;
            this.mouseVelocityY *= 0.25;
         }

         this.zgeflxQ8Q2Cw(target, now);
         if (now >= this.reactionUntil) {
            Vec3d vec = target.getEntityPos().add(this.aimOffsetX, target.getHeight() * this.aimOffsetY, this.aimOffsetZ).subtract(mc.player.getEyePos());
            float targetYaw = (float)Math.toDegrees(Math.atan2(-vec.x, vec.z));
            float targetPitch = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec.y, Math.hypot(vec.x, vec.z))), -90.0, 90.0);
            double yawDelta = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw());
            double pitchDelta = targetPitch - mc.player.getPitch();
            double distance = Math.hypot(yawDelta, pitchDelta);
            if (distance < 0.08) {
               this.mouseVelocityX *= 0.62;
               this.mouseVelocityY *= 0.62;
            } else {
               double humanity = this.neuroHumanity.getValue().floatValue();
               double sensitivityStep = Math.max(1.0E-4, (double)GCDUtil.getGCDValue());
               double desiredMouseX = yawDelta / sensitivityStep;
               double desiredMouseY = pitchDelta / sensitivityStep;
               double ease = MathHelper.clamp(distance / 35.0, 0.18, 1.0);
               ease = ease * ease * (3.0 - 2.0 * ease);
               double closeBrake = MathHelper.clamp(distance / 8.0, 0.22, 1.0);
               double baseGain = (0.07 + 0.21 * ease) * closeBrake * (1.0 - humanity * 0.28);
               double maxMouse = this.neuroMaxMouse.getValue().floatValue() * (0.45 + ease * 0.75);
               if (mc.player.handSwingProgress > 0.0F) {
                  baseGain *= this.attackSpeedBoost.getValue().floatValue();
                  maxMouse *= 1.25;
               }

               double waveTime = now / 1000.0;
               double tremor = this.useNoise.getValue() ? this.noiseStrength.getValue().floatValue() * 0.035 * humanity : 0.0;
               double driftX = (Math.sin(waveTime * 7.1) + Math.cos(waveTime * 3.7)) * tremor;
               double driftY = (Math.cos(waveTime * 6.4) - Math.sin(waveTime * 2.9)) * tremor;
               double overshoot = MathHelper.clamp(distance / 90.0, 0.0, 1.0) * humanity;
               desiredMouseX += Math.signum(yawDelta) * overshoot * 0.65;
               desiredMouseY += Math.signum(pitchDelta) * overshoot * 0.35;
               double curveProgress = MathHelper.clamp((now - this.neuroCurveStart) / 520.0, 0.0, 1.0);
               double curveEase = Math.sin(curveProgress * Math.PI);
               double curveMouse = curveEase * this.neuroCurveStrength * humanity * MathHelper.clamp(distance / 22.0, 0.0, 1.0);
               if (distance > 0.001) {
                  desiredMouseX += -pitchDelta / distance * curveMouse * this.neuroCurveSide;
                  desiredMouseY += yawDelta / distance * curveMouse * 0.42 * this.neuroCurveSide;
               }

               double accel = 0.24 + ease * 0.3 + Math.sin((now - this.neuroCurveStart) / 95.0) * 0.035 * humanity;
               this.mouseVelocityX = this.mouseVelocityX + (desiredMouseX * baseGain - this.mouseVelocityX) * accel;
               this.mouseVelocityY = this.mouseVelocityY + (desiredMouseY * baseGain - this.mouseVelocityY) * (accel * 0.88);
               this.mouseVelocityX = this.mouseVelocityX
                  + ThreadLocalRandom.current().nextDouble(-this.speedRandomness.getValue(), this.speedRandomness.getValue().floatValue()) * humanity;
               this.mouseVelocityY = this.mouseVelocityY
                  + ThreadLocalRandom.current().nextDouble(-this.speedRandomness.getValue(), this.speedRandomness.getValue().floatValue()) * humanity;
               double addX = MathHelper.clamp(this.mouseVelocityX + driftX, -maxMouse, maxMouse);
               double addY = MathHelper.clamp(this.mouseVelocityY + driftY, -maxMouse, maxMouse);
               event.setYaw(event.getYaw() + addX);
               event.setPitch(event.getPitch() + addY);
            }
         }
      }
   }

   public void zgeflxQ8Q2Cw(LivingEntity entity, long now) {
      if (now >= this.nextAimPointUpdate) {
         double humanity = this.neuroHumanity.getValue().floatValue();
         double halfWidth = entity.getWidth() * 0.5;
         this.aimOffsetX = ThreadLocalRandom.current().nextDouble(-halfWidth, halfWidth) * 0.55 * humanity;
         this.aimOffsetY = ThreadLocalRandom.current().nextDouble(0.38, 0.82);
         this.aimOffsetZ = ThreadLocalRandom.current().nextDouble(-halfWidth, halfWidth) * 0.55 * humanity;
         this.nextAimPointUpdate = now + ThreadLocalRandom.current().nextLong(140L, 360L);
      }
   }

   public void G0weJ1QrdWg() {
      this.mouseVelocityX = 0.0;
      this.mouseVelocityY = 0.0;
      this.lastTargetId = -1;
      this.nextAimPointUpdate = 0L;
      this.reactionUntil = 0L;
      this.neuroCurveStart = 0L;
      this.neuroCurveStrength = 0.0;
   }

   public void sHy13D() {
      LivingEntity bestTarget = null;
      double bestAngle = Double.MAX_VALUE;
      Vec3d eyePos = mc.player.getEyePos();
      Vec3d lookVec = mc.player.getRotationVec(1.0F).normalize();

      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof LivingEntity living && this.uFNqtSuwCU(living)) {
            Vec3d targetPos = living.getEntityPos().add(0.0, living.getHeight() * 0.5, 0.0);
            Vec3d toTarget = targetPos.subtract(eyePos).normalize();
            double angle = Math.acos(MathHelper.clamp(lookVec.dotProduct(toTarget), -1.0, 1.0));
            if (angle < bestAngle) {
               bestAngle = angle;
               bestTarget = living;
            }
         }
      }

      target = bestTarget;
   }

   public boolean uFNqtSuwCU(LivingEntity entity) {
      if (entity instanceof ClientPlayerEntity) {
         return false;
      } else if (mc.player.distanceTo(entity) > 6.0F) {
         return false;
      } else if (!mc.player.canSee(entity)) {
         return false;
      } else if (entity instanceof PlayerEntity p && Client.get().friendManager().isFriend(p.getName().getString()) && !this.friend.getValue()) {
         return false;
      } else if (entity instanceof PlayerEntity && !this.player.getValue()) {
         return false;
      } else if (entity instanceof PlayerEntity && entity.getArmorVisibility() <= 0.0F && !this.golyPlayer.getValue()) {
         return false;
      } else if (entity instanceof PlayerEntity && ((PlayerEntity)entity).isCreative()) {
         return false;
      } else {
         return (entity instanceof Monster || entity instanceof SlimeEntity || entity instanceof VillagerEntity || entity instanceof AnimalEntity)
               && !this.mobs.getValue()
            ? false
            : !entity.isInvulnerable() && entity.isAlive() && !(entity instanceof ArmorStandEntity);
      }
   }
}
