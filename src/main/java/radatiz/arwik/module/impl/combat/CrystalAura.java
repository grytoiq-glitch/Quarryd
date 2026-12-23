package radatiz.arwik.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.math.MathUtil;
import radatiz.arwik.utils.math.StopWatchP;

@ModuleInfo(
   name = "Crystal Aura",
   desc = "Автоматическая аура под кристалы",
   category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class CrystalAura extends Module {
   public final SliderSetting range = new SliderSetting(this, "Дальность", 5.0F, 1.0F, 10.0F, 0.5F);
   public final SliderSetting placeDelay = new SliderSetting(this, "Задержка постановки (мс)", 200.0F, 50.0F, 1000.0F, 50.0F);
   public final SliderSetting breakDelay = new SliderSetting(this, "Задержка взрыва (мс)", 100.0F, 50.0F, 1000.0F, 50.0F);
   public final BooleanSetting rotateToBlock = new BooleanSetting(this, "Наведение на блок", true);
   public final BooleanSetting onlyNearEnemy = new BooleanSetting(this, "Только возле врага", true);
   public final SliderSetting enemyRange = new SliderSetting(this, "Дальность врага", 6.0F, 1.0F, 15.0F, 0.5F).setVisible(() -> this.onlyNearEnemy.getValue());
   public final BooleanSetting obsidianOnly = new BooleanSetting(this, "Только обсидиан", false);
   public final StopWatchP placeTimer = new StopWatchP();
   public final StopWatchP breakTimer = new StopWatchP();
   public int prevSlot = -1;

   @EventHandler
   public void update(EventUpdate event) {
      if (mc.player != null && mc.world != null) {
         this.FpeCvh();
         BlockPos targetBlock = this.EWXfYM3q();
         if (targetBlock == null) {
            this.Y6QhDKbC();
         } else {
            int crystalSlot = this.uF4AfAhJz();
            if (crystalSlot == -1) {
               this.Y6QhDKbC();
            } else {
               if (this.rotateToBlock.getValue()) {
                  this.BOluHK7kY(targetBlock);
               }

               if (this.placeTimer.isReached(this.placeDelay.getValue().longValue())) {
                  this.NqHSMsZrJog(crystalSlot);
                  this.sfTo21wPe(targetBlock);
                  this.placeTimer.reset();
               }
            }
         }
      }
   }

   public void FpeCvh() {
      if (this.breakTimer.isReached(this.breakDelay.getValue().longValue())) {
         EndCrystalEntity nearest = null;
         double nearestDist = Double.MAX_VALUE;

         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof EndCrystalEntity crystal) {
               double dist = mc.player.getEntityPos().distanceTo(crystal.getEntityPos());
               if (!(dist > this.range.getValue().floatValue()) && dist < nearestDist) {
                  nearestDist = dist;
                  nearest = crystal;
               }
            }
         }

         if (nearest != null) {
            mc.interactionManager.attackEntity(mc.player, nearest);
            mc.player.swingHand(Hand.MAIN_HAND);
            this.breakTimer.reset();
         }
      }
   }

   public BlockPos EWXfYM3q() {
      int r = this.range.getValue().intValue();
      BlockPos playerPos = mc.player.getBlockPos();
      int playerY = playerPos.getY();
      BlockPos nearest = null;
      double nearestDist = Double.MAX_VALUE;

      for (int x = -r; x <= r; x++) {
         for (int y = -r; y <= r; y++) {
            for (int z = -r; z <= r; z++) {
               BlockPos pos = playerPos.add(x, y, z);
               Block block = mc.world.getBlockState(pos).getBlock();
               boolean isObsidian = block == Blocks.OBSIDIAN;
               boolean isBedrock = !this.obsidianOnly.getValue() && block == Blocks.BEDROCK;
               if ((isObsidian || isBedrock)
                  && mc.world.getBlockState(pos.up()).isAir()
                  && mc.world.getBlockState(pos.up(2)).isAir()
                  && (!this.onlyNearEnemy.getValue() || this.rknLIPW5gSuw(pos))) {
                  double dist = mc.player.getEntityPos().distanceTo(Vec3d.ofCenter(pos));
                  if (dist < nearestDist) {
                     nearestDist = dist;
                     nearest = pos;
                  }
               }
            }
         }
      }

      return nearest;
   }

   public boolean rknLIPW5gSuw(BlockPos pos) {
      Vec3d center = Vec3d.ofCenter(pos);
      float maxDist = this.enemyRange.getValue();

      for (PlayerEntity player : mc.world.getPlayers()) {
         if (player != mc.player && player.getEntityPos().distanceTo(center) <= maxDist) {
            return true;
         }
      }

      return false;
   }

   public int uF4AfAhJz() {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.getItem() == Items.END_CRYSTAL) {
            return i;
         }
      }

      return -1;
   }

   public void NqHSMsZrJog(int slot) {
      if (mc.player.getInventory().getSelectedSlot() != slot) {
         if (this.prevSlot == -1) {
            this.prevSlot = mc.player.getInventory().getSelectedSlot();
         }

         mc.player.getInventory().setSelectedSlot(slot);
         mc.interactionManager.syncSelectedSlot();
      }
   }

   public void Y6QhDKbC() {
      if (this.prevSlot != -1) {
         mc.player.getInventory().setSelectedSlot(this.prevSlot);
         mc.interactionManager.syncSelectedSlot();
         this.prevSlot = -1;
      }
   }

   public void BOluHK7kY(BlockPos pos) {
      double dx = pos.getX() + 0.5 - mc.player.getX();
      double dy = pos.getY() + 1.0 - (mc.player.getY() + mc.player.getStandingEyeHeight());
      double dz = pos.getZ() + 0.5 - mc.player.getZ();
      double dxz = Math.sqrt(dx * dx + dz * dz);
      float yaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
      float pitch = (float)(-Math.toDegrees(Math.atan2(dy, dxz)));
      RotationProcess.update(
         new Rotation(yaw + MathUtil.random(-1.1248125F, 1.2148125F), pitch + MathUtil.random(-1.1248125F, 1.2148125F)), 140.0F, 140.0F, 1, 1
      );
   }

   public void sfTo21wPe(BlockPos pos) {
      Vec3d hitVec = new Vec3d(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
      BlockHitResult hitResult = new BlockHitResult(hitVec, Direction.UP, pos, false);
      mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
      mc.player.swingHand(Hand.MAIN_HAND);
   }

   @Override
   public void onDisable() {
      this.Y6QhDKbC();
      this.placeTimer.reset();
      this.breakTimer.reset();
   }
}
