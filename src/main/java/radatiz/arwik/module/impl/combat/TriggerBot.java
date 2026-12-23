package radatiz.arwik.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.aura.AuraUtil;
import radatiz.arwik.utils.aura.TriggerUAttack;

@ModuleInfo(
   name = "TriggerBot",
   desc = "Автоматический атакует цель на которую вы навились",
   category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class TriggerBot extends Module {
   public SliderSetting attackRange = new SliderSetting(this, "Радиус атаки", 3.0F, 2.5F, 5.0F, 0.1F);
   public SliderSetting preRange = new SliderSetting(this, "Радиус обнаружения", 1.0F, 0.0F, 3.0F, 0.1F);
   public BooleanSetting player = new BooleanSetting(this, "Атаковать игроков", true);
   public BooleanSetting golyPlayer = new BooleanSetting(this, "Атаковать голых", true);
   public BooleanSetting mobs = new BooleanSetting(this, "Атаковать мобов", false);
   public BooleanSetting friend = new BooleanSetting(this, "Атаковать друзей", false);
   public ModeSetting typeSprint = new ModeSetting(this, "Тип спринта", "Packet", "Silent", "Legit");
   public BooleanSetting smartCrit = new BooleanSetting(this, "Умные криты", false);
   public BooleanSetting hitOfBlock = new BooleanSetting(this, "Бить через блоки", false);
   public BooleanSetting nohitead = new BooleanSetting(this, "Не бить при еде", false);
   public static LivingEntity targets = null;

   @EventHandler
   public void onUpdate(EventUpdate eventUpdate) {
      if (mc.player != null && mc.world != null) {
         if (!this.nohitead.getValue() || !mc.player.isUsingItem()) {
            LivingEntity target = this.qrdCNOM();
            if (target != null) {
               if (this.Y1RUBXAtxmk0(target)) {
                  targets = target;
                  this.attackEntity(target);
               }
            }
         }
      }
   }

   public float[] getRanges() {
      return new float[]{this.attackRange.getValue(), this.preRange.getValue()};
   }

   public void attackEntity(LivingEntity target) {
      if (!(AuraUtil.getStrictDistance(target) >= this.attackRange.getValue().floatValue())) {
         float[] ranges = new float[]{this.attackRange.getValue(), this.preRange.getValue(), this.attackRange.getValue() + this.preRange.getValue()};
         TriggerUAttack.antiMissesHittingUpdate(target, false, true, false);
         boolean canAttack = TriggerUAttack.shouldAttack(target, true, true, true, 0L, ranges);
         if (canAttack) {
            Runnable[] shieldBreak = TriggerUAttack.hitShieldBreakTaskForUse(target, true);
            Runnable[] shieldPressBypass = TriggerUAttack.resetShieldSilentTaskForUse(true);
            Runnable[] skipSilentSprint = TriggerUAttack.skipSilentSprintingTaskForUse(this.typeSprint.is("Packet") || this.typeSprint.is("Silent"));
            Runnable preHitSendCodeSingleTick = () -> {
               skipSilentSprint[0].run();
               shieldPressBypass[0].run();
               shieldBreak[0].run();
            };
            Runnable postHitSendCodeSingleTick = () -> {
               shieldBreak[1].run();
               shieldPressBypass[1].run();
               skipSilentSprint[1].run();
            };
            TriggerUAttack.useEntity(target, preHitSendCodeSingleTick, postHitSendCodeSingleTick, Hand.MAIN_HAND, false);
         }
      }
   }

   public LivingEntity qrdCNOM() {
      if (!this.hitOfBlock.getValue()) {
         if (mc.crosshairTarget instanceof EntityHitResult ehr) {
            return ehr.getEntity() instanceof LivingEntity living ? living : null;
         } else {
            return null;
         }
      } else {
         Vec3d eyePos = mc.player.getEyePos();
         Vec3d lookVec = mc.player.getRotationVec(1.0F).normalize();
         LivingEntity best = null;
         double bestAngle = Double.MAX_VALUE;
         double MAX_ANGLE_RAD = Math.toRadians(10.0);

         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof LivingEntity living && !(entity instanceof ClientPlayerEntity) && entity.isAlive()) {
               double dist = mc.player.distanceTo(entity);
               if (!(dist > this.attackRange.getValue().floatValue())) {
                  Vec3d toTarget = entity.getEyePos().subtract(eyePos).normalize();
                  double cosAngle = MathHelper.clamp(lookVec.dotProduct(toTarget), -1.0, 1.0);
                  double angle = Math.acos(cosAngle);
                  if (angle <= MAX_ANGLE_RAD && angle < bestAngle) {
                     bestAngle = angle;
                     best = living;
                  }
               }
            }
         }

         return best;
      }
   }

   public boolean Y1RUBXAtxmk0(LivingEntity target) {
      if (target instanceof PlayerEntity playerEntity) {
         if (!this.player.getValue()) {
            return false;
         }

         if (Client.get().friendManager().isFriend(playerEntity.getName().getString()) && !this.friend.getValue()) {
            return false;
         }

         if (playerEntity.getArmorVisibility() <= 0.0F && !this.golyPlayer.getValue()) {
            return false;
         }

         if (playerEntity.isCreative()) {
            return false;
         }
      }

      return !(target instanceof MobEntity) || this.mobs.getValue();
   }
}
