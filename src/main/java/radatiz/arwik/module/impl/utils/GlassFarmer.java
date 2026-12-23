package radatiz.arwik.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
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

@ModuleInfo(
   name = "Glass Farmer",
   desc = "Легитный фарм стекла: сначала наводится, затем с задержкой строит/ломает центр",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class GlassFarmer extends Module {
   public static final MinecraftClient mc = MinecraftClient.getInstance();
   public BlockPos startPos = null;
   public GlassFarmer.State currentState = GlassFarmer.State.BUILDING;
   public int currentX = -1;
   public int currentY = 0;
   public int currentZ = -1;
   public long actionTimer = 0L;
   public boolean isRotated = false;
   public BlockPos lastTargetPos = null;
   public final long clickDelayMs = 35L;
   public final int buildDelayTicks = 3;
   public int buildTickCounter = 0;

   @Override
   public void onEnable() {
      if (mc.player == null) {
         this.toggle();
      } else {
         this.startPos = mc.player.getBlockPos();
         this.currentState = GlassFarmer.State.BUILDING;
         this.currentX = -1;
         this.currentY = 0;
         this.currentZ = -1;
         this.buildTickCounter = 0;
         this.actionTimer = 0L;
         this.isRotated = false;
         this.lastTargetPos = null;
      }
   }

   @Override
   public void onDisable() {
      this.startPos = null;
      mc.options.attackKey.setPressed(false);
      mc.options.useKey.setPressed(false);
      mc.options.jumpKey.setPressed(false);
      this.lastTargetPos = null;
   }

   @EventHandler
   public void onUpdate(EventUpdate e) {
      if (mc.player != null && mc.interactionManager != null && mc.world != null) {
         if (this.currentState == GlassFarmer.State.BUILDING) {
            mc.options.attackKey.setPressed(false);
            if (this.buildTickCounter < 3) {
               this.buildTickCounter++;
               return;
            }

            this.GXG2lMTrfgv();
         } else if (this.currentState == GlassFarmer.State.DIGGING) {
            mc.options.useKey.setPressed(false);
            mc.options.jumpKey.setPressed(false);
            this.CUTk2o1VzzC();
         }
      }
   }

   public void GXG2lMTrfgv() {
      int sandSlot = this.ds8agyoYfjZr(Items.SAND);
      if (sandSlot == -1) {
         this.currentY--;
         this.currentState = GlassFarmer.State.DIGGING;
      } else {
         BlockPos targetPos = this.startPos.add(this.currentX, this.currentY, this.currentZ);
         if (mc.world.getBlockState(targetPos).getBlock() == Blocks.SAND) {
            this.es6pgh();
            this.IfGns1YGWVa();
         } else {
            if (this.currentX == 0 && this.currentZ == 0 && mc.player.getBlockPos().getY() <= targetPos.getY()) {
               if (mc.player.isOnGround()) {
                  mc.options.jumpKey.setPressed(true);
                  return;
               }

               mc.options.jumpKey.setPressed(false);
            }

            mc.player.getInventory().setSelectedSlot(sandSlot);
            this.WXbrVFNb(targetPos);
            if (this.isRotated && targetPos.equals(this.lastTargetPos)) {
               if (System.currentTimeMillis() - this.actionTimer >= 35L) {
                  new BlockHitResult(new Vec3d(targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5), Direction.UP, targetPos, false);
                  mc.options.useKey.setPressed(true);
                  this.buildTickCounter = 0;
                  this.es6pgh();
                  this.IfGns1YGWVa();
               }
            } else {
               this.actionTimer = System.currentTimeMillis();
               this.isRotated = true;
               this.lastTargetPos = targetPos;
            }
         }
      }
   }

   public void CUTk2o1VzzC() {
      int shovelSlot = this.o6OoWS8();
      if (shovelSlot == -1) {
         this.toggle();
      } else {
         BlockPos targetPos = this.startPos.add(0, this.currentY, 0);
         if (mc.world.getBlockState(targetPos).getBlock() == Blocks.SAND) {
            mc.player.getInventory().setSelectedSlot(shovelSlot);
            this.WXbrVFNb(targetPos);
            if (!this.isRotated || !targetPos.equals(this.lastTargetPos)) {
               this.actionTimer = System.currentTimeMillis();
               this.isRotated = true;
               this.lastTargetPos = targetPos;
               return;
            }

            if (System.currentTimeMillis() - this.actionTimer < 35L) {
               return;
            }

            if (mc.interactionManager.updateBlockBreakingProgress(targetPos, Direction.UP)) {
               if (!mc.options.attackKey.isPressed()) {
                  mc.options.attackKey.setPressed(true);
               }

               this.IfGns1YGWVa();
            }
         } else {
            this.currentY--;
            this.IfGns1YGWVa();
            if (this.currentY < 0) {
               this.toggle();
            }
         }
      }
   }

   public void IfGns1YGWVa() {
      this.isRotated = false;
      this.actionTimer = 0L;
   }

   public void es6pgh() {
      this.currentX++;
      if (this.currentX > 1) {
         this.currentX = -1;
         this.currentZ++;
         if (this.currentZ > 1) {
            this.currentZ = -1;
            this.currentY++;
         }
      }
   }

   public int ds8agyoYfjZr(Item item) {
      for (int i = 0; i < 9; i++) {
         if (mc.player.getInventory().getStack(i).getItem() == item) {
            return i;
         }
      }

      return -1;
   }

   public int o6OoWS8() {
      for (int i = 0; i < 9; i++) {
         String name = mc.player.getInventory().getStack(i).getItem().getTranslationKey();
         if (name.contains("shovel")) {
            return i;
         }
      }

      return -1;
   }

   public void WXbrVFNb(BlockPos pos) {
      double diffX = pos.getX() + 0.5 - mc.player.getX();
      double diffY = pos.getY() + 0.5 - (mc.player.getY() + mc.player.getStandingEyeHeight());
      double diffZ = pos.getZ() + 0.5 - mc.player.getZ();
      double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
      float yaw = (float)(Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0);
      float pitch = (float)(-Math.toDegrees(Math.atan2(diffY, diffXZ)));
      RotationProcess.update(new Rotation(yaw, pitch), 140.0F, 140.0F, 6, 1);
   }

   @Environment(EnvType.CLIENT)
   public static enum State {
      BUILDING,
      DIGGING;
   }
}
