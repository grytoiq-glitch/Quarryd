package radatiz.arwik.module.impl.combat.aura.rotation;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.MathHelper;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.impl.combat.AttackAura;
import radatiz.arwik.module.impl.combat.aura.RotationAura;

@Environment(EnvType.CLIENT)
public class ZenithBcCameraRotation implements RotationAura {
   public static final Map<String, CompletableFuture<ZenithBcCameraNet>> MODEL_FUTURES = new ConcurrentHashMap<>();
   public static final List<ZenithBcCameraRotation> INSTANCES = new ArrayList<>();
   public static volatile int attackCounter = 0;
   public final String modelFile;
   public final boolean adjustableHold;
   public final Random random = new Random();
   public volatile ZenithBcCameraNet net;
   public ZenithBcCameraNet.State state;
   public Object lastWorld;
   public double lastYaw;
   public double lastPitch;
   public boolean hasLastAngles;
   public boolean needTargetReset = true;
   public int lastTargetId = -1;
   public int lastAttackCounter;
   public float lastCooldown = 1.0F;
   public long tickCounter;
   public long lastAppliedTick = Long.MIN_VALUE;

   public ZenithBcCameraRotation(String modelFile, boolean adjustableHold) {
      this.modelFile = modelFile;
      this.adjustableHold = adjustableHold;
      synchronized (INSTANCES) {
         INSTANCES.add(this);
      }
   }

   public static void notifyAttack() {
      attackCounter++;
   }

   public static void resetAll() {
      synchronized (INSTANCES) {
         for (ZenithBcCameraRotation rot : INSTANCES) {
            rot.reset();
         }
      }
   }

   public void reset() {
      this.state = null;
      this.needTargetReset = true;
      this.lastTargetId = -1;
      this.hasLastAngles = false;
      this.lastWorld = null;
   }

   @Override
   public void onRotation(AttackAura aura, LivingEntity target, float[] ranges, boolean canAttack) {
      if (mc.player != null && mc.world != null && target != null) {
         this.tickCounter++;
         ZenithBcCameraNet loaded = this.TiFBnQPU2sY();
         if (loaded == null) {
            this.reset();
         } else {
            if (this.adjustableHold && loaded.intentHold >= 0.0) {
               loaded.intentHold = 0.5;
            }

            if (this.state == null || mc.world != this.lastWorld) {
               this.state = loaded.newState();
               this.hasLastAngles = false;
            }

            this.lastWorld = mc.world;
            double curYaw = mc.player.getYaw();
            double curPitch = mc.player.getPitch();
            ZenithBcCameraNet.Sample sample = new ZenithBcCameraNet.Sample();
            sample.x = mc.player.getX();
            sample.y = mc.player.getY();
            sample.z = mc.player.getZ();
            PlayerInput pInput = mc.player.input.playerInput;
            sample.keys = (pInput.forward() ? 1 : 0)
               | (pInput.backward() ? 2 : 0)
               | (pInput.left() ? 4 : 0)
               | (pInput.right() ? 8 : 0)
               | (pInput.jump() ? 16 : 0)
               | (pInput.sneak() ? 32 : 0)
               | (pInput.sprint() ? 64 : 0);
            sample.onGround = mc.player.isOnGround();
            sample.hcoll = mc.player.horizontalCollision;
            int atkCnt = attackCounter;
            float cooldown = mc.player.getAttackCooldownProgress(0.0F);
            sample.attack = atkCnt != this.lastAttackCounter || cooldown < this.lastCooldown - 1.0E-4F;
            this.lastAttackCounter = atkCnt;
            this.lastCooldown = cooldown;
            sample.tx = target.getX();
            sample.ty = target.getY();
            sample.tz = target.getZ();
            sample.tgtId = target.getId();
            sample.nCand = 1;
            sample.tgtSneak = target.isSneaking();
            sample.yaw = curYaw;
            sample.pitch = curPitch;
            if (this.hasLastAngles) {
               sample.my = curYaw - this.lastYaw;
               sample.mp = curPitch - this.lastPitch;
               sample.mvOk = Math.abs(sample.my) <= 180.0;
            } else {
               sample.mvOk = false;
            }

            this.lastYaw = curYaw;
            this.lastPitch = curPitch;
            this.hasLastAngles = true;
            this.state.record(sample);
            if (this.needTargetReset || target.getId() != this.lastTargetId) {
               this.state.resetHiddenAndAccum();
               this.needTargetReset = false;
            }

            this.lastTargetId = target.getId();
            if (this.lastAppliedTick != this.tickCounter - 1L) {
               this.state.resetAccum();
            }

            this.lastAppliedTick = this.tickCounter;
            double grid = zayIzPePdrv();
            double[] feat = loaded.extractFeatures(this.state, grid);
            int liveKeys = (mc.options.forwardKey.isPressed() ? 1 : 0)
               | (mc.options.backKey.isPressed() ? 2 : 0)
               | (mc.options.leftKey.isPressed() ? 4 : 0)
               | (mc.options.rightKey.isPressed() ? 8 : 0)
               | (mc.options.jumpKey.isPressed() ? 16 : 0)
               | (mc.options.sneakKey.isPressed() ? 32 : 0)
               | (mc.options.sprintKey.isPressed() ? 64 : 0);
            double[] inputVec = loaded.buildInputVector(feat, liveKeys);
            double[] rawAction;
            if (loaded.hasGuide()) {
               rawAction = loaded.sampleActionGuided(this.state, feat, inputVec, grid, this.random);
            } else if (loaded.limits != null) {
               rawAction = loaded.sampleActionWithLimits(this.state, feat, inputVec, grid, this.random);
            } else if (loaded.guardMaskMode) {
               rawAction = loaded.sampleActionWithGuardMask(this.state, feat, inputVec, grid, this.random);
            } else {
               rawAction = loaded.sampleAction(this.state, inputVec, grid, this.random);
            }

            rawAction = loaded.applyGuard(feat, rawAction[0], rawAction[1]);
            double[] quantized = ZenithBcCameraNet.quantizeStep(this.state, rawAction[0], rawAction[1], grid, curPitch);
            float nextYaw = (float)(curYaw + quantized[0]);
            float nextPitch = MathHelper.clamp((float)(curPitch + quantized[1]), -90.0F, 90.0F);
            RotationProcess.update(new Rotation(nextYaw, nextPitch), 360.0F, 360.0F, 45.0F, 45.0F, 1, 15, false);
         }
      } else {
         this.reset();
      }
   }

   public ZenithBcCameraNet TiFBnQPU2sY() {
      if (this.net != null) {
         return this.net;
      } else {
         CompletableFuture<ZenithBcCameraNet> future = MODEL_FUTURES.computeIfAbsent(this.modelFile, file -> CompletableFuture.supplyAsync(() -> {
            try {
               ZenithBcCameraNet var2;
               try (InputStream is = ZenithBcCameraRotation.class.getClassLoader().getResourceAsStream("models/" + file)) {
                  if (is == null) {
                     throw new FileNotFoundException("models/" + file + " not found");
                  }

                  var2 = ZenithBcCameraNet.load(is);
               }

               return var2;
            } catch (Exception var6) {
               System.err.println("[NightShift] Failed to load rotation model " + file + ": " + var6.getMessage());
               return null;
            }
         }));
         if (future.isDone()) {
            this.net = future.getNow(null);
         }

         return this.net;
      }
   }

   public static double zayIzPePdrv() {
      double f = (Double)mc.options.getMouseSensitivity().getValue() * 0.6F + 0.2F;
      return f * f * f * 8.0 * 0.15;
   }
}
