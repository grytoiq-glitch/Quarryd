package radatiz.arwik.module.impl.combat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.TridentItem;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.aura.GCDUtil;

@ModuleInfo(
   name = "Aim Bot",
   desc = "Автоприцел для лука и трезубца с предиктом позиции цели и компенсацией гравитации",
   category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class ProjectileAimBot extends Module {
   public BooleanSetting onlyWhenUsing = new BooleanSetting(this, "Только при зарядке", true);
   public BooleanSetting playersSet = new BooleanSetting(this, "Атаковать игроков", true);
   public BooleanSetting mobsSet = new BooleanSetting(this, "Атаковать мобов", false);
   public BooleanSetting friendsSet = new BooleanSetting(this, "Атаковать друзей", false);
   public SliderSetting range = new SliderSetting(this, "Дальность", 30.0F, 5.0F, 80.0F, 1.0F);
   public SliderSetting smoothH = new SliderSetting(this, "Плавность горизонталь", 0.15F, 0.01F, 1.0F, 0.01F);
   public SliderSetting smoothV = new SliderSetting(this, "Плавность вертикаль", 0.15F, 0.01F, 1.0F, 0.01F);
   public SliderSetting predictMult = new SliderSetting(this, "Сила предикта", 1.0F, 0.0F, 2.0F, 0.05F);
   public final Map<UUID, Vec3d[]> posHistory = new HashMap<>();
   public LivingEntity target;

   @Override
   public void onDisable() {
      this.target = null;
      this.posHistory.clear();
   }

   @EventHandler
   public void onUpdate(EventUpdate event) {
      if (mc.player != null && mc.world != null) {
         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof LivingEntity && !(entity instanceof ClientPlayerEntity)) {
               UUID id = entity.getUuid();
               Vec3d pos = entity.getEntityPos();
               Vec3d[] hist = this.posHistory.computeIfAbsent(id, k -> new Vec3d[]{pos, pos, pos});
               hist[2] = hist[1];
               hist[1] = hist[0];
               hist[0] = pos;
            }
         }

         if (this.onlyWhenUsing.getValue() && !this.tHlPuPMYxLQN()) {
            this.target = null;
         } else {
            if (this.target == null || !this.iIE0vyeLDqn(this.target)) {
               this.ihw5UAVB();
            }
         }
      }
   }

   @EventHandler
   public void onDisplay(EventDisplay event) {
      if (mc.player != null && mc.world != null && this.target != null) {
         if (!this.onlyWhenUsing.getValue() || this.tHlPuPMYxLQN()) {
            if (!this.iIE0vyeLDqn(this.target)) {
               this.target = null;
            } else {
               float speed = this.JNNjTL();
               if (!(speed <= 0.0F)) {
                  Vec3d eyePos = mc.player.getEyePos();
                  Vec3d targetFeet = this.target.getEntityPos();
                  Vec3d targetBase = targetFeet.add(0.0, this.target.getHeight() * 0.2, 0.0);
                  Vec3d vel = this.YT3kJEDav(this.target);
                  Vec3d predicted = this.yyMxzUsd(eyePos, targetBase, vel, speed);
                  predicted = this.WM7aam(eyePos, predicted, speed);
                  float newYaw = this.NOhxlKaE(eyePos, predicted);
                  ProjectileAimBot.AimResult aim = this.bZZvQj(eyePos, predicted, speed);
                  if (aim != null) {
                     float currentYaw = mc.player.getYaw();
                     float currentPitch = mc.player.getPitch();
                     float yawDelta = MathHelper.wrapDegrees(newYaw - currentYaw);
                     float pitchDelta = aim.pitch - currentPitch;
                     Rotation rotation = new Rotation(
                        GCDUtil.applyGCD(currentYaw + yawDelta * this.smoothH.getValue(), currentYaw),
                        GCDUtil.applyGCD(currentPitch + pitchDelta * this.smoothV.getValue(), currentPitch)
                     );
                     RotationProcess.update(rotation, 500.0F, 500.0F, 0, 20);
                  }
               }
            }
         }
      }
   }

   public Vec3d yyMxzUsd(Vec3d from, Vec3d targetBase, Vec3d vel, float speed) {
      Vec3d predicted = targetBase;
      float mult = this.predictMult.getValue();

      for (int i = 0; i < 10; i++) {
         ProjectileAimBot.AimResult aim = this.bZZvQj(from, predicted, speed);
         if (aim == null) {
            break;
         }

         Vec3d next = targetBase.add(vel.multiply(aim.ticks * mult));
         if (next.squaredDistanceTo(predicted) < 0.001) {
            break;
         }

         predicted = next;
      }

      return predicted;
   }

   public ProjectileAimBot.AimResult bZZvQj(Vec3d from, Vec3d to, float speed) {
      double dx = to.x - from.x;
      double dy = to.y - from.y;
      double dz = to.z - from.z;
      double D = Math.sqrt(dx * dx + dz * dz);
      double ux = D > 0.001 ? dx / D : 0.0;
      double uz = D > 0.001 ? dz / D : 1.0;
      if (D < 0.3) {
         float pitch = dy > 0.0 ? -89.0F : 89.0F;
         return new ProjectileAimBot.AimResult(pitch, 5);
      } else {
         double lo = -1.5607963267948965;
         double hi = 1.5607963267948965;
         if (this.qP3lvobZdTX(from.y, ux, uz, speed, Math.toRadians(75.0), D) == Double.MIN_VALUE) {
            return null;
         } else {
            for (int i = 0; i < 40; i++) {
               double mid = (lo + hi) * 0.5;
               double simY = this.qP3lvobZdTX(from.y, ux, uz, speed, mid, D);
               if (simY == Double.MIN_VALUE) {
                  lo = mid;
               } else if (simY < to.y) {
                  lo = mid;
               } else {
                  hi = mid;
               }
            }

            double elev = (lo + hi) * 0.5;
            double finalY = this.qP3lvobZdTX(from.y, ux, uz, speed, elev, D);
            if (finalY != Double.MIN_VALUE && !(Math.abs(finalY - to.y) > 2.0)) {
               float mcPitch = MathHelper.clamp((float)(-Math.toDegrees(elev)), -90.0F, 90.0F);
               int ticks = this.KpBzvNI4(ux, uz, speed, elev, D);
               return new ProjectileAimBot.AimResult(mcPitch, ticks);
            } else {
               return null;
            }
         }
      }
   }

   public double qP3lvobZdTX(double fromY, double ux, double uz, float speed, double elevRad, double targetD) {
      double cosPitch = Math.cos(elevRad);
      double sinPitch = Math.sin(elevRad);
      double vx = ux * cosPitch * speed;
      double vy = sinPitch * speed;
      double vz = uz * cosPitch * speed;
      double px = 0.0;
      double py = fromY;
      double pz = 0.0;
      double prevHD = 0.0;

      for (int t = 0; t < 120; t++) {
         double npx = px + vx;
         double npy = py + vy;
         double npz = pz + vz;
         vy -= 0.05;
         vx *= 0.99;
         vy *= 0.99;
         vz *= 0.99;
         double hd = Math.sqrt(npx * npx + npz * npz);
         if (hd >= targetD) {
            double frac = prevHD < hd ? (targetD - prevHD) / (hd - prevHD) : 1.0;
            return py + (npy - py) * frac;
         }

         px = npx;
         py = npy;
         pz = npz;
         prevHD = hd;
         if (vy < -3.0 && hd < hd + 0.01) {
            break;
         }
      }

      return Double.MIN_VALUE;
   }

   public int KpBzvNI4(double ux, double uz, float speed, double elevRad, double targetD) {
      double cosPitch = Math.cos(elevRad);
      double sinPitch = Math.sin(elevRad);
      double vx = ux * cosPitch * speed;
      double vy = sinPitch * speed;
      double vz = uz * cosPitch * speed;
      double px = 0.0;
      double pz = 0.0;

      for (int t = 1; t <= 120; t++) {
         px += vx;
         pz += vz;
         vy -= 0.05;
         vx *= 0.99;
         vy *= 0.99;
         vz *= 0.99;
         if (Math.sqrt(px * px + pz * pz) >= targetD) {
            return t;
         }
      }

      return 40;
   }

   public Vec3d WM7aam(Vec3d from, Vec3d to, float speed) {
      ProjectileAimBot.AimResult rough = this.bZZvQj(from, to, speed);
      if (rough == null) {
         return to;
      } else {
         int T = rough.ticks;
         double dragSum = T > 0 ? (1.0 - Math.pow(0.99, T)) / 0.01 : 0.0;
         Vec3d pv = mc.player.getVelocity();
         double driftX = pv.x * dragSum;
         double driftY = mc.player.isOnGround() ? 0.0 : pv.y * dragSum;
         double driftZ = pv.z * dragSum;
         return to.subtract(driftX, driftY, driftZ);
      }
   }

   public float NOhxlKaE(Vec3d from, Vec3d to) {
      return (float)Math.toDegrees(Math.atan2(-(to.x - from.x), to.z - from.z));
   }

   public Vec3d YT3kJEDav(LivingEntity entity) {
      Vec3d[] hist = this.posHistory.get(entity.getUuid());
      return hist == null ? entity.getVelocity() : hist[0].subtract(hist[2]).multiply(0.5);
   }

   public float JNNjTL() {
      if (mc.player != null && mc.player.isUsingItem()) {
         Item item = mc.player.getActiveItem().getItem();
         int useTicks = mc.player.getItemUseTime();
         if (item instanceof BowItem) {
            float charge = useTicks / 20.0F;
            charge = (charge * charge + charge * 2.0F) / 3.0F;
            charge = Math.min(charge, 1.0F);
            return Math.max(charge, 0.2F) * 3.0F;
         } else if (item instanceof CrossbowItem) {
            return 3.15F;
         } else {
            return item instanceof TridentItem ? 2.5F : 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   public boolean tHlPuPMYxLQN() {
      if (mc.player != null && mc.player.isUsingItem()) {
         Item item = mc.player.getActiveItem().getItem();
         return item instanceof BowItem || item instanceof CrossbowItem || item instanceof TridentItem;
      } else {
         return false;
      }
   }

   public void ihw5UAVB() {
      LivingEntity best = null;
      double bestFov = Double.MAX_VALUE;
      Vec3d eyePos = mc.player.getEyePos();
      Vec3d lookVec = mc.player.getRotationVec(1.0F).normalize();

      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof LivingEntity living && this.iIE0vyeLDqn(living)) {
            Vec3d center = living.getEntityPos().add(0.0, living.getHeight() * 0.2, 0.0);
            double fov = Math.acos(MathHelper.clamp(lookVec.dotProduct(center.subtract(eyePos).normalize()), -1.0, 1.0));
            if (fov < bestFov) {
               bestFov = fov;
               best = living;
            }
         }
      }

      this.target = best;
   }

   public boolean iIE0vyeLDqn(LivingEntity entity) {
      if (entity instanceof ClientPlayerEntity) {
         return false;
      } else if (!entity.isAlive() || entity.isInvulnerable()) {
         return false;
      } else if (entity instanceof ArmorStandEntity) {
         return false;
      } else if (entity.squaredDistanceTo(mc.player) > this.range.getValue() * this.range.getValue()) {
         return false;
      } else {
         if (entity instanceof PlayerEntity p) {
            if (!this.playersSet.getValue()) {
               return false;
            }

            if (p.isCreative() || p.isSpectator()) {
               return false;
            }

            if (!this.friendsSet.getValue() && Client.get().friendManager().isFriend(p.getName().getString())) {
               return false;
            }
         } else {
            if (!(entity instanceof Monster) && !(entity instanceof SlimeEntity) && !(entity instanceof AnimalEntity)) {
               return false;
            }

            if (!this.mobsSet.getValue()) {
               return false;
            }
         }

         return true;
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class AimResult {
      public final float pitch;
      public final int ticks;

      public AimResult(float pitch, int ticks) {
         this.pitch = pitch;
         this.ticks = ticks;
      }
   }
}
