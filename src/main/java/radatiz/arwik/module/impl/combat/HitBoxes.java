package radatiz.arwik.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.manager.event_impl.AttackEvent;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.FreeLookUtil;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.aura.UBoxPoints;
import radatiz.arwik.utils.math.MathUtil;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Hit Boxes",
   desc = "Увеличивает хит бокс игрока",
   category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class HitBoxes extends Module {
   public SliderSetting size = new SliderSetting(this, "Размер хит бокса", 0.3F, 0.1F, 1.0F, 0.1F);
   public ModeSetting type = new ModeSetting(this, "Режим", "Обычный", "Ротация");
   public ModeSetting typeRot = new ModeSetting(this, "Режим ротации", "Постоянный", "При ударе").setVisible(() -> this.type.is("Ротация"));
   public static LivingEntity pendingTarget = null;
   public static int attackTimer = 0;

   public static HitBoxes get() {
      return Instance.get(HitBoxes.class);
   }

   @EventHandler
   public void onEvent(AttackEvent event) {
      if (this.typeRot.is("При ударе")) {
         pendingTarget = (LivingEntity)event.getTarget();
         attackTimer = 0;
      }
   }

   @EventHandler
   public void onUpdate(EventUpdate e) {
      if (mc.player != null && mc.world != null && this.type.is("Ротация")) {
         if (this.typeRot.is("Постоянный")) {
            if (!(mc.crosshairTarget instanceof EntityHitResult entityHitResult)) {
               pendingTarget = null;
               return;
            }

            if (!(entityHitResult.getEntity() instanceof LivingEntity target) || mc.player.distanceTo(target) > 4.0F) {
               pendingTarget = null;
               return;
            }

            if (target instanceof PlayerEntity playerEntity) {
               pendingTarget = playerEntity;
               this.onHitBox(playerEntity);
            } else {
               pendingTarget = null;
            }
         }

         if (this.typeRot.is("При ударе") && pendingTarget != null) {
            if (!pendingTarget.isAlive() || mc.player.distanceTo(pendingTarget) > 4.0F) {
               pendingTarget = null;
               return;
            }

            this.onHitBox(pendingTarget);
            attackTimer++;
            if (attackTimer >= 3) {
               pendingTarget = null;
               attackTimer = 0;
            }
         }
      }
   }

   public void onHitBox(LivingEntity target) {
      if (this.typeRot.is("Постоянный")) {
         Vec3d vec3d = UBoxPoints.getBestVector3dOnEntityBox(target.getBoundingBox(), false).subtract(mc.player.getEyePos());
         float yaw = (float)Math.toDegrees(Math.atan2(-vec3d.x, vec3d.z));
         float pitch = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec3d.y, Math.hypot(vec3d.x, vec3d.z))), -90.0, 90.0);
         float waveA = (float)Math.cos(System.currentTimeMillis() / 40.0);
         float waveB = (float)Math.sin(System.currentTimeMillis() / 70.0);
         float yawJitter = waveA * MathUtil.randomLerp(1.0F, 2.0F);
         float pitchJitter = waveB * MathUtil.randomLerp(1.0F, 2.0F);
         Rotation newRotation = new Rotation(yaw + yawJitter, FreeLookUtil.freePitch + pitchJitter);
         RotationProcess.update(
            newRotation,
            MathUtil.randomLerp(12.0F, 25.0F),
            MathUtil.randomLerp(22.0F, 25.0F),
            MathUtil.randomLerp(24.0F, 26.0F),
            MathUtil.randomLerp(24.0F, 26.0F),
            0,
            15,
            false
         );
      }

      if (this.typeRot.is("При ударе")) {
         Vec3d vec3d = target.getEntityPos().add(0.0, target.getHeight() / 2.0F, 0.0).subtract(mc.player.getEyePos()).normalize();
         float yaw = (float)Math.toDegrees(Math.atan2(-vec3d.x, vec3d.z));
         float pitch = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec3d.y, Math.hypot(vec3d.x, vec3d.z))), -90.0, 90.0);
         float waveA = (float)Math.cos(System.currentTimeMillis() / 180.0);
         float waveB = (float)Math.sin(System.currentTimeMillis() / 180.0);
         float yawJitter = waveA * MathUtil.randomLerp(2.0F, 4.0F);
         float pitchJitter = waveB * MathUtil.randomLerp(2.0F, 4.0F);
         Rotation newRotation = new Rotation(yaw + yawJitter, pitch + pitchJitter);
         RotationProcess.update(
            newRotation,
            MathUtil.randomLerp(152.0F, 255.0F),
            MathUtil.randomLerp(125.0F, 255.0F),
            MathUtil.randomLerp(152.0F, 255.0F),
            MathUtil.randomLerp(152.0F, 255.0F),
            0,
            15,
            false
         );
      }
   }
}
