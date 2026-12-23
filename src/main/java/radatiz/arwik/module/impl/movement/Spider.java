package radatiz.arwik.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.LightningRodBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import radatiz.arwik.manager.event_impl.MotionEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.utils.other.TimerUtil;

@ModuleInfo(
   name = "Spider",
   desc = "Позволяет лазить по стенам",
   category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class Spider extends Module {
   public ModeSetting modeSpider = new ModeSetting(this, "Режим", "Matrix");
   public final TimerUtil timerUtil = new TimerUtil();
   public TimerUtil placeTimer = new TimerUtil();

   @EventHandler
   public void onMotion(MotionEvent e) {
      Direction facing = mc.player.getHorizontalFacing();
      BlockPos posInFront = BlockPos.ofFloored(mc.player.getEntityPos()).offset(facing);
      BlockState stateInFront = mc.world.getBlockState(posInFront);
      Block blockInFront = stateInFront.getBlock();
      BlockPos posBelow = BlockPos.ofFloored(mc.player.getEntityPos());
      BlockState stateBelow = mc.world.getBlockState(posBelow);
      Block blockBelow = stateBelow.getBlock();
      boolean penisF = blockInFront instanceof TrapdoorBlock
         && Boolean.TRUE.equals(stateInFront.get(Properties.OPEN))
         && stateInFront.contains(Properties.HORIZONTAL_FACING);
      boolean penisB = blockBelow instanceof TrapdoorBlock
         && Boolean.TRUE.equals(stateBelow.get(Properties.OPEN))
         && stateBelow.contains(Properties.HORIZONTAL_FACING);
      if (!(blockInFront instanceof FenceBlock)
         && !stateInFront.isIn(BlockTags.WALLS)
         && !(blockInFront instanceof FenceGateBlock)
         && !(blockInFront instanceof LanternBlock)
         && !(blockInFront instanceof LightningRodBlock)
         && !penisF) {
         boolean var27 = false;
      } else {
         boolean var10000 = true;
      }

      if (!(blockBelow instanceof FenceBlock)
         && !stateBelow.isIn(BlockTags.WALLS)
         && !(blockBelow instanceof FenceGateBlock)
         && !(blockBelow instanceof LanternBlock)
         && !(blockBelow instanceof LightningRodBlock)
         && !penisB) {
         boolean var29 = false;
      } else {
         boolean var28 = true;
      }

      if (this.modeSpider.is("Matrix") && this.timerUtil.finished(70L) && this.hozColl()) {
         e.ground(true);
         mc.player.setOnGround(true);
         mc.player.jump();
         mc.player.fallDistance = 0.0;
         this.timerUtil.reset();
      }

      if (this.modeSpider.is("FT - 2 2") && this.hozColl() && !mc.player.isOnGround()) {
         RotationProcess.update(new Rotation(mc.gameRenderer.getCamera().getYaw(), 60.0F), 255.0F, 255.0F, 0, 50);
         BlockHitResult hitResult = (BlockHitResult)mc.crosshairTarget;
         BlockPos hitPos = hitResult.getBlockPos();
         BlockState hitState = mc.world.getBlockState(hitPos);
         boolean isTopSide = hitResult.getSide() == Direction.UP;
         boolean isSolidBlockOrRod = !hitState.isReplaceable();
         boolean isSpaceFree = mc.world.getBlockState(hitPos.up()).isReplaceable();
         if (this.placeTimer.hasTimeElapsed(70L)) {
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
            mc.player.swingHand(Hand.MAIN_HAND);
            this.placeTimer.reset();
            if (this.timerUtil.finished(90L)) {
               e.ground(true);
               mc.player.setOnGround(true);
               mc.player.jump();
               mc.player.fallDistance = 0.0;
               this.timerUtil.reset();
            }
         }
      }

      if (this.modeSpider.is("FT - 2") && this.hozColl() && !mc.player.isOnGround()) {
         int rodSlot = this.lJduuNw();
         if (rodSlot != -1) {
            BlockHitResult hitResult = (BlockHitResult)mc.crosshairTarget;
            BlockPos hitPos = hitResult.getBlockPos();
            BlockState hitState = mc.world.getBlockState(hitPos);
            boolean isTopSide = hitResult.getSide() == Direction.UP;
            boolean isSolidBlockOrRod = !hitState.isReplaceable();
            boolean isSpaceFree = mc.world.getBlockState(hitPos.up()).isReplaceable();
            if (this.placeTimer.hasTimeElapsed(120L)) {
               int oldSlot = mc.player.getInventory().getSelectedSlot();
               mc.player.getInventory().setSelectedSlot(rodSlot);
               mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
               mc.player.swingHand(Hand.MAIN_HAND);
               mc.player.getInventory().setSelectedSlot(oldSlot);
               this.placeTimer.reset();
            }

            if (this.timerUtil.finished(150L)) {
               e.ground(true);
               mc.player.setOnGround(true);
               mc.player.jump();
               mc.player.fallDistance = 0.0;
               this.timerUtil.reset();
            }
         }
      }
   }

   public int lJduuNw() {
      if (mc.player == null) {
         return -1;
      } else {
         for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.COPPER_TRAPDOOR) {
               return i;
            }
         }

         return -1;
      }
   }

   public boolean hozColl() {
      return mc.player.horizontalCollision;
   }
}
