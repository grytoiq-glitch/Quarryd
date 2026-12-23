package radatiz.arwik.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.utils.math.StopGPT;

@ModuleInfo(
   name = "Auto Tool",
   desc = "Автоматически выбирает лучший инструмент",
   category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class AutoTool extends Module {
   public static final long SWAP_STOP_MS = 60L;
   public AutoTool.State state = AutoTool.State.IDLE;
   public final StopGPT timer = new StopGPT();
   public int toolSlot = -1;
   public int previousHotbarSlot = -1;

   @EventHandler
   public void onUpdate(EventUpdate event) {
      if (mc.player == null || mc.world == null || mc.interactionManager == null) {
         this.state = AutoTool.State.IDLE;
         this.toolSlot = -1;
         this.previousHotbarSlot = -1;
      } else if (mc.currentScreen == null) {
         switch (this.state) {
            case IDLE:
               this.L9foDHkeg5();
               break;
            case PREPARE_SWAP:
               this.ygHgYQGi0();
               break;
            case MINING:
               this.AbUYrg();
               break;
            case PREPARE_RESTORE:
               this.JdHxbKJhglT();
         }
      }
   }

   @Override
   public void onDisable() {
      this.YMDQqRC();
      super.onDisable();
   }

   public void L9foDHkeg5() {
      BlockState blockState = this.XlSGAqZo4();
      if (blockState != null && mc.options.attackKey.isPressed()) {
         int bestSlot = this.nRTcUDuIUYO4(blockState);
         int selectedSlot = mc.player.getInventory().getSelectedSlot();
         if (bestSlot != -1 && bestSlot != selectedSlot) {
            this.toolSlot = bestSlot;
            this.previousHotbarSlot = selectedSlot;
            if (bestSlot < 9) {
               mc.player.getInventory().setSelectedSlot(bestSlot);
               mc.interactionManager.syncSelectedSlot();
               this.state = AutoTool.State.MINING;
            } else {
               this.timer.reset();
               this.state = AutoTool.State.PREPARE_SWAP;
            }
         }
      }
   }

   public void ygHgYQGi0() {
      if (mc.options.attackKey.isPressed() && this.XlSGAqZo4() != null) {
         this.lGtUAQ(false);
         if (this.timer.hasTimePassed(60L)) {
            this.lGtUAQ(true);
            this.BhCMa0();
            this.state = AutoTool.State.MINING;
         }
      } else {
         this.Amtd4kNgansH();
      }
   }

   public void AbUYrg() {
      BlockState blockState = this.XlSGAqZo4();
      if (mc.options.attackKey.isPressed() && blockState != null) {
         if (this.toolSlot < 9) {
            int bestSlot = this.nRTcUDuIUYO4(blockState);
            if (bestSlot != -1 && bestSlot < 9 && bestSlot != mc.player.getInventory().getSelectedSlot()) {
               this.toolSlot = bestSlot;
               mc.player.getInventory().setSelectedSlot(bestSlot);
               mc.interactionManager.syncSelectedSlot();
            }
         }
      } else {
         if (this.toolSlot < 9) {
            this.KhKmcWSf();
            this.Amtd4kNgansH();
         } else {
            this.timer.reset();
            this.state = AutoTool.State.PREPARE_RESTORE;
         }
      }
   }

   public void JdHxbKJhglT() {
      this.lGtUAQ(false);
      if (this.timer.hasTimePassed(60L)) {
         this.BhCMa0();
         this.xHmIUsjw();
         this.Amtd4kNgansH();
      }
   }

   public void BhCMa0() {
      if (this.toolSlot >= 9 && this.previousHotbarSlot >= 0 && this.previousHotbarSlot <= 8) {
         mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.toolSlot, this.previousHotbarSlot, SlotActionType.SWAP, mc.player);
      }
   }

   public void xHmIUsjw() {
      mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
      mc.player.closeHandledScreen();
   }

   public void KhKmcWSf() {
      if (this.previousHotbarSlot >= 0 && this.previousHotbarSlot <= 8) {
         mc.player.getInventory().setSelectedSlot(this.previousHotbarSlot);
         mc.interactionManager.syncSelectedSlot();
      }
   }

   public BlockState XlSGAqZo4() {
      return mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == Type.BLOCK ? mc.world.getBlockState(hit.getBlockPos()) : null;
   }

   public int nRTcUDuIUYO4(BlockState blockState) {
      int selectedSlot = mc.player.getInventory().getSelectedSlot();
      int bestSlot = this.NP2PIMM(mc.player.getInventory().getStack(selectedSlot)) ? selectedSlot : -1;
      float bestSpeed = bestSlot == -1 ? 1.0F : mc.player.getInventory().getStack(bestSlot).getMiningSpeedMultiplier(blockState);
      boolean bestCanHarvest = bestSlot != -1 && (!blockState.isToolRequired() || mc.player.getInventory().getStack(bestSlot).isSuitableFor(blockState));

      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = mc.player.getInventory().getStack(slot);
         if (this.NP2PIMM(stack)) {
            float speed = stack.getMiningSpeedMultiplier(blockState);
            boolean canHarvest = !blockState.isToolRequired() || stack.isSuitableFor(blockState);
            if (canHarvest && !bestCanHarvest || canHarvest == bestCanHarvest && speed > bestSpeed) {
               bestSlot = slot;
               bestSpeed = speed;
               bestCanHarvest = canHarvest;
            }
         }
      }

      return bestSlot;
   }

   public boolean NP2PIMM(ItemStack stack) {
      return !stack.isEmpty() && (!stack.isDamageable() || stack.getMaxDamage() - stack.getDamage() > 1);
   }

   public void Amtd4kNgansH() {
      this.lGtUAQ(true);
      this.state = AutoTool.State.IDLE;
      this.toolSlot = -1;
      this.previousHotbarSlot = -1;
   }

   public void YMDQqRC() {
      if (mc.player != null && mc.interactionManager != null) {
         if (this.state == AutoTool.State.MINING || this.state == AutoTool.State.PREPARE_RESTORE) {
            if (this.toolSlot >= 9) {
               this.BhCMa0();
               this.xHmIUsjw();
            } else {
               this.KhKmcWSf();
            }
         }

         this.lGtUAQ(true);
      }

      this.state = AutoTool.State.IDLE;
      this.toolSlot = -1;
      this.previousHotbarSlot = -1;
   }

   public void lGtUAQ(boolean state) {
      KeyBinding[] movementKeys = new KeyBinding[]{mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey};

      for (KeyBinding keyBinding : movementKeys) {
         boolean pressed = state && InputUtil.isKeyPressed(mc.getWindow(), keyBinding.getDefaultKey().getCode());
         keyBinding.setPressed(pressed);
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum State {
      IDLE,
      PREPARE_SWAP,
      MINING,
      PREPARE_RESTORE;
   }
}
