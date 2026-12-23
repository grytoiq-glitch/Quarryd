package radatiz.arwik.module.impl.utils;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.AxeItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.FreeLookUtil;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.math.ChatUtils;

@ModuleInfo(
   name = "Apple Farmer",
   desc = "Фармит яблочкэ",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AppleFarmer extends Module {
   public final SliderSetting range = new SliderSetting(this, "Дистанция", 4.5F, 3.0F, 4.5F, 0.1F);
   public AppleFarmer.FarmState currentState = AppleFarmer.FarmState.FIND_SPOT;
   public BlockPos targetPos = null;
   public final List<BlockPos> blocksToMine = new ArrayList<>();
   public static final int PLANT_DISTANCE = 2;
   public static final int TREE_SCAN_RADIUS = 4;
   public static final int TREE_SCAN_HEIGHT = 8;
   public Direction farmFacing = Direction.NORTH;
   public BlockPos breakingBlock = null;
   public int timer = 0;
   public int refillTimer = 0;

   @Override
   public void onEnable() {
      super.onEnable();
      this.currentState = AppleFarmer.FarmState.FIND_SPOT;
      this.targetPos = null;
      this.blocksToMine.clear();
      this.breakingBlock = null;
      this.refillTimer = 0;
      if (mc.player != null) {
         this.farmFacing = mc.player.getHorizontalFacing();
      }

      this.timer = 0;
   }

   @Override
   public void onDisable() {
      RotationProcess.currentTask = RotationProcess.RotationTask.IDLE;
      RotationProcess.currentPriority = 0;
      RotationProcess.targetRotation = null;
      FreeLookUtil.active = false;
      this.breakingBlock = null;
      super.onDisable();
   }

   @EventHandler
   public void onUpdate(EventUpdate event) {
      if (mc.player != null && mc.world != null) {
         this.refillTimer++;
         if (this.refillTimer > 4) {
            this.Grse5bX();
            this.refillTimer = 0;
         }

         this.timer++;
         if (this.currentState == AppleFarmer.FarmState.BREAKING || this.timer >= 2) {
            switch (this.currentState) {
               case FIND_SPOT:
                  this.X1SsEA();
                  break;
               case PLACE:
                  this.qdljnuWBSKi();
                  break;
               case BONEMEAL:
                  this.MXi3up();
                  break;
               case SCAN_TREE:
                  this.CC4g3QA();
                  break;
               case BREAKING:
                  this.CQ5Xhj6WJLh();
            }
         }
      }
   }

   public void X1SsEA() {
      this.farmFacing = mc.player.getHorizontalFacing();
      BlockPos playerPos = mc.player.getBlockPos();
      BlockPos gapPos = playerPos.offset(this.farmFacing);
      BlockPos plantPos = playerPos.offset(this.farmFacing, 2);
      BlockState plantState = mc.world.getBlockState(plantPos);
      if (this.sYpsJMZ(gapPos) && this.sYpsJMZ(gapPos.up())) {
         if (plantState.getBlock() == Blocks.OAK_SAPLING) {
            this.targetPos = plantPos;
            this.currentState = AppleFarmer.FarmState.BONEMEAL;
            this.timer = 0;
         } else if (this.kD8BPzOe1qQ5(plantState)) {
            this.targetPos = plantPos;
            this.currentState = AppleFarmer.FarmState.SCAN_TREE;
            this.timer = 0;
         } else {
            BlockPos soilPos = plantPos.down();
            if (this.bHPmzodc(soilPos) && plantState.isReplaceable()) {
               this.targetPos = soilPos.up();
               this.currentState = AppleFarmer.FarmState.PLACE;
            } else {
               ChatUtils.addChatMessage("§c[AppleFarmer] §fВстаньте напротив места посадки: земля должна быть через один блок перед вами");
               this.toggle();
            }

            this.timer = 0;
         }
      } else {
         ChatUtils.addChatMessage("§c[AppleFarmer] §fМежду вами и местом посадки должен быть свободный блок");
         this.toggle();
         this.timer = 0;
      }
   }

   public void qdljnuWBSKi() {
      if (this.targetPos == null) {
         this.currentState = AppleFarmer.FarmState.FIND_SPOT;
      } else {
         BlockState state = mc.world.getBlockState(this.targetPos);
         if (state.getBlock() == Blocks.OAK_SAPLING) {
            this.currentState = AppleFarmer.FarmState.BONEMEAL;
            this.timer = 0;
         } else if (!state.isReplaceable()) {
            this.currentState = AppleFarmer.FarmState.FIND_SPOT;
            this.timer = 0;
         } else {
            int saplingSlot = this.h5R6Oww(Items.OAK_SAPLING);
            if (saplingSlot == -1) {
               ChatUtils.addChatMessage("§c[AppleFarmer] §fНет саженцев");
               this.toggle();
            } else if (this.fRDoVyVQqSl(this.targetPos.down())) {
               int oldSlot = mc.player.getInventory().getSelectedSlot();
               mc.player.getInventory().setSelectedSlot(saplingSlot);
               this.lcwRT1(this.targetPos.down());
               mc.player.getInventory().setSelectedSlot(oldSlot);
               this.currentState = AppleFarmer.FarmState.BONEMEAL;
               this.timer = 0;
            }
         }
      }
   }

   public void MXi3up() {
      if (this.targetPos != null) {
         BlockState state = mc.world.getBlockState(this.targetPos);
         if (this.kD8BPzOe1qQ5(state)) {
            this.currentState = AppleFarmer.FarmState.SCAN_TREE;
         } else if (state.isReplaceable()) {
            this.currentState = AppleFarmer.FarmState.PLACE;
         } else if (state.getBlock() != Blocks.OAK_SAPLING) {
            this.currentState = AppleFarmer.FarmState.FIND_SPOT;
         } else {
            int boneMealSlot = this.h5R6Oww(Items.BONE_MEAL);
            if (boneMealSlot == -1) {
               if (!this.PopY5d()) {
                  ChatUtils.addChatMessage("§c[AppleFarmer] §fНет костной муки");
                  this.toggle();
                  return;
               }

               boneMealSlot = mc.player.getInventory().getSelectedSlot();
            }

            if (this.fRDoVyVQqSl(this.targetPos)) {
               int oldSlot = mc.player.getInventory().getSelectedSlot();
               mc.player.getInventory().setSelectedSlot(boneMealSlot);
               this.lcwRT1(this.targetPos);
               mc.player.getInventory().setSelectedSlot(oldSlot);
               this.timer = 0;
            }
         }
      }
   }

   public void CC4g3QA() {
      this.blocksToMine.clear();
      BlockPos root = this.targetPos;

      for (int x = -4; x <= 4; x++) {
         for (int y = 0; y <= 8; y++) {
            for (int z = -4; z <= 4; z++) {
               BlockPos p = root.add(x, y, z);
               BlockState s = mc.world.getBlockState(p);
               if (this.kxKLPfv(s) && this.GQOOhDUb(p)) {
                  this.blocksToMine.add(p);
               }
            }
         }
      }

      if (this.blocksToMine.isEmpty()) {
         this.currentState = AppleFarmer.FarmState.PLACE;
      } else {
         this.blocksToMine.sort(this::clmIup);
         this.breakingBlock = null;
         this.currentState = AppleFarmer.FarmState.BREAKING;
      }
   }

   public void CQ5Xhj6WJLh() {
      this.blocksToMine.removeIf(pos -> !this.kxKLPfv(mc.world.getBlockState(pos)) || !this.GQOOhDUb(pos));
      if (this.blocksToMine.isEmpty()) {
         this.currentState = AppleFarmer.FarmState.PLACE;
         this.breakingBlock = null;
      } else {
         BlockPos currentBlock = this.elOYnCWMLX();
         if (currentBlock == null) {
            this.currentState = AppleFarmer.FarmState.SCAN_TREE;
            this.breakingBlock = null;
            this.timer = 0;
         } else {
            BlockState state = mc.world.getBlockState(currentBlock);
            BlockHitResult hit = this.EnEzueEytZn(currentBlock);
            if (hit == null) {
               this.breakingBlock = null;
            } else {
               boolean isLeaves = this.UGxOC4v1(state);
               boolean isLog = this.kD8BPzOe1qQ5(state);
               if (isLog) {
                  this.spMcRsjIJT(true);
               } else if (isLeaves) {
                  this.spMcRsjIJT(false);
               }

               Rotation targetRotation = this.Ux3nbVtU2w(hit.getPos());
               RotationProcess.update(targetRotation, 65.0F, 65.0F, 65.0F, 65.0F, 2, 20, false);
               if (!(new Rotation(mc.player).getDelta(targetRotation) > 6.0F)) {
                  if (!currentBlock.equals(this.breakingBlock)) {
                     mc.interactionManager.attackBlock(currentBlock, hit.getSide());
                     this.breakingBlock = currentBlock;
                  } else {
                     mc.interactionManager.updateBlockBreakingProgress(currentBlock, hit.getSide());
                  }

                  mc.player.swingHand(Hand.MAIN_HAND);
               }
            }
         }
      }
   }

   public void lcwRT1(BlockPos pos) {
      Vec3d hitVec = this.vjdrkgFQ9(pos, Direction.UP);
      BlockHitResult hit = new BlockHitResult(hitVec, Direction.UP, pos, false);
      mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
      mc.player.swingHand(Hand.MAIN_HAND);
   }

   public boolean fRDoVyVQqSl(BlockPos pos) {
      Rotation targetRotation = this.Ux3nbVtU2w(this.vjdrkgFQ9(pos, Direction.UP));
      RotationProcess.update(targetRotation, 65.0F, 65.0F, 65.0F, 65.0F, 2, 20, false);
      return new Rotation(mc.player).getDelta(targetRotation) <= 6.0F;
   }

   public Vec3d vjdrkgFQ9(BlockPos pos, Direction side) {
      return new Vec3d(pos.getX() + 0.5 + side.getOffsetX() * 0.5, pos.getY() + 0.5 + side.getOffsetY() * 0.5, pos.getZ() + 0.5 + side.getOffsetZ() * 0.5);
   }

   public Rotation JWrw1th(BlockPos pos) {
      return this.Ux3nbVtU2w(new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5));
   }

   public Rotation Ux3nbVtU2w(Vec3d target) {
      if (mc.player == null) {
         return new Rotation(0.0F, 0.0F);
      } else {
         Vec3d eyes = mc.player.getEyePos();
         double dx = target.x - eyes.x;
         double dy = target.y - eyes.y;
         double dz = target.z - eyes.z;
         double dist = Math.sqrt(dx * dx + dz * dz);
         float yaw = (float)Math.toDegrees(Math.atan2(-dx, dz));
         float pitch = (float)(-Math.toDegrees(Math.atan2(dy, dist)));
         return new Rotation(yaw, pitch);
      }
   }

   public boolean bHPmzodc(BlockPos pos) {
      Block block = mc.world.getBlockState(pos).getBlock();
      return block == Blocks.GRASS_BLOCK || block == Blocks.DIRT || block == Blocks.COARSE_DIRT || block == Blocks.PODZOL;
   }

   public boolean sYpsJMZ(BlockPos pos) {
      BlockState state = mc.world.getBlockState(pos);
      return state.isAir() || state.isReplaceable();
   }

   public boolean kxKLPfv(BlockState state) {
      return this.kD8BPzOe1qQ5(state) || this.UGxOC4v1(state);
   }

   public boolean kD8BPzOe1qQ5(BlockState state) {
      return state.getBlock() == Blocks.OAK_LOG;
   }

   public boolean UGxOC4v1(BlockState state) {
      return state.getBlock() == Blocks.OAK_LEAVES;
   }

   public boolean GQOOhDUb(BlockPos pos) {
      double reach = Math.min(this.range.getValue(), 4.5F);
      return mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos)) <= reach * reach;
   }

   public int clmIup(BlockPos first, BlockPos second) {
      BlockState firstState = mc.world.getBlockState(first);
      BlockState secondState = mc.world.getBlockState(second);
      int firstGroup = this.gOLp2fx5uNdO(first, firstState);
      int secondGroup = this.gOLp2fx5uNdO(second, secondState);
      if (firstGroup != secondGroup) {
         return Integer.compare(firstGroup, secondGroup);
      } else if (this.kD8BPzOe1qQ5(firstState) && this.kD8BPzOe1qQ5(secondState)) {
         return Integer.compare(first.getY(), second.getY());
      } else {
         int firstDepth = this.YRdoYFJQZGF(first);
         int secondDepth = this.YRdoYFJQZGF(second);
         if (firstDepth != secondDepth) {
            return Integer.compare(secondDepth, firstDepth);
         } else {
            int yCompare = Integer.compare(first.getY(), second.getY());
            if (yCompare != 0) {
               return yCompare;
            } else {
               double firstDistance = first.getSquaredDistance(mc.player.getEntityPos());
               double secondDistance = second.getSquaredDistance(mc.player.getEntityPos());
               return Double.compare(firstDistance, secondDistance);
            }
         }
      }
   }

   public int gOLp2fx5uNdO(BlockPos pos, BlockState state) {
      if (this.kD8BPzOe1qQ5(state)) {
         return 3;
      } else {
         int depth = this.YRdoYFJQZGF(pos);
         if (depth > 0) {
            return 0;
         } else {
            return depth == 0 ? 1 : 2;
         }
      }
   }

   public int YRdoYFJQZGF(BlockPos pos) {
      if (this.targetPos == null) {
         return 0;
      } else {
         Direction playerSide = this.farmFacing.getOpposite();
         int dx = pos.getX() - this.targetPos.getX();
         int dz = pos.getZ() - this.targetPos.getZ();
         return dx * playerSide.getOffsetX() + dz * playerSide.getOffsetZ();
      }
   }

   public BlockPos elOYnCWMLX() {
      for (BlockPos pos : this.blocksToMine) {
         if (this.EnEzueEytZn(pos) != null) {
            return pos;
         }
      }

      return null;
   }

   public BlockHitResult EnEzueEytZn(BlockPos pos) {
      Vec3d eye = mc.player.getEyePos();
      double[] offsets = new double[]{0.5, 0.2, 0.8};

      for (double x : offsets) {
         for (double y : offsets) {
            for (double z : offsets) {
               Vec3d target = new Vec3d(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
               BlockHitResult hit = mc.world.raycast(new RaycastContext(eye, target, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
               if (hit.getType() == Type.BLOCK && hit.getBlockPos().equals(pos)) {
                  return hit;
               }
            }
         }
      }

      return null;
   }

   public int h5R6Oww(Item item) {
      for (int i = 0; i < 9; i++) {
         if (mc.player.getInventory().getStack(i).getItem() == item) {
            return i;
         }
      }

      return -1;
   }

   public void spMcRsjIJT(boolean isAxe) {
      int bestSlot = -1;
      ItemStack current = mc.player.getMainHandStack();
      if (!isAxe || !(current.getItem() instanceof AxeItem)) {
         if (isAxe || !(current.getItem() instanceof HoeItem)) {
            for (int i = 0; i < 9; i++) {
               ItemStack stack = mc.player.getInventory().getStack(i);
               if (!stack.isEmpty()) {
                  if (isAxe && stack.getItem() instanceof AxeItem) {
                     bestSlot = i;
                     break;
                  }

                  if (!isAxe && stack.getItem() instanceof HoeItem) {
                     bestSlot = i;
                     break;
                  }
               }
            }

            if (bestSlot != -1) {
               mc.player.getInventory().setSelectedSlot(bestSlot);
            }
         }
      }
   }

   public boolean PopY5d() {
      for (int i = 9; i < 36; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.getItem() == Items.BONE_MEAL) {
            mc.interactionManager
               .clickSlot(mc.player.playerScreenHandler.syncId, i, mc.player.getInventory().getSelectedSlot(), SlotActionType.SWAP, mc.player);
            return true;
         }
      }

      return false;
   }

   public void Grse5bX() {
      for (int i = 0; i < 9; i++) {
         ItemStack stackInHotbar = mc.player.getInventory().getStack(i);
         boolean isTargetItem = stackInHotbar.getItem() == Items.BONE_MEAL || stackInHotbar.getItem() == Items.OAK_SAPLING;
         if (isTargetItem && stackInHotbar.getCount() < 64) {
            int bestSlot = -1;
            int bestCount = stackInHotbar.getCount();

            for (int invSlot = 9; invSlot < 36; invSlot++) {
               ItemStack stackInInv = mc.player.getInventory().getStack(invSlot);
               if (stackInInv.getItem() == stackInHotbar.getItem() && stackInInv.getCount() > bestCount) {
                  bestSlot = invSlot;
                  bestCount = stackInInv.getCount();
                  if (bestCount == 64) {
                     break;
                  }
               }
            }

            if (bestSlot != -1) {
               mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, bestSlot, i, SlotActionType.SWAP, mc.player);
               this.refillTimer = 0;
               return;
            }
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum FarmState {
      FIND_SPOT,
      PLACE,
      BONEMEAL,
      SCAN_TREE,
      BREAKING;
   }
}
