package radatiz.arwik.module.impl.combat.aura.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.impl.combat.AttackAura;
import radatiz.arwik.module.impl.combat.aura.RotationAura;
import radatiz.arwik.utils.aura.AuraUtil;
import radatiz.arwik.utils.aura.RayTraceUtil;
import radatiz.arwik.utils.math.MathUtil;

@Environment(EnvType.CLIENT)
public class HvHRotation implements RotationAura {
   public float currentSpeedPitch = 12.0F;
   public float currentSpeedPitch2 = 0.0F;

   @Override
   public void onRotation(AttackAura aura, LivingEntity target, float[] ranges, boolean canAttack) {
      Vec3d vec = AuraUtil.getVector2(target);
      float rawYaw = (float)Math.toDegrees(Math.atan2(-vec.x, vec.z));
      float rawPitch = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec.y, Math.hypot(vec.x, vec.z))), -90.0, 90.0);
      Rotation rotation = new Rotation(rawYaw, rawPitch);
      float speed_1 = MathUtil.random1(480.0F, 625.0F);
      float speed_2 = MathUtil.random1(455.0F, 555.0F);
      float smoothFactor = 0.5F;
      if (RayTraceUtil.rayTraceEntity(mc.player.getYaw(), mc.player.getPitch(), aura.attackRange.getValue().floatValue(), target)) {
         speed_2 = 0.0F;
         speed_1 = MathUtil.randomLerp(450.0F, 700.0F);
      }

      RotationProcess.update(rotation, speed_1, speed_2, 425.0F, 425.0F, 0, 1, false);
   }
}
