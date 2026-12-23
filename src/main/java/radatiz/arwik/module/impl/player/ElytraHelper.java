package radatiz.arwik.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventKey;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BindSetting;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.impl.render.SwingAnimation;
import radatiz.arwik.utils.math.InvUtil;
import radatiz.arwik.utils.math.ServerUtil;
import radatiz.arwik.utils.math.StopGPT;
import radatiz.arwik.utils.math.StopWatchP;

@ModuleInfo(
   name = "Elytra Helper",
   desc = "Помощник элитры: авто-свап и полёт",
   category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class ElytraHelper extends Module {
   public final BindSetting swapChestKey = new BindSetting(this, "Свап");
   public final BindSetting use = new BindSetting(this, "Исп. фейерверк");
   public final BooleanSetting autoFly = new BooleanSetting(this, "AutoFly", true);
   public final BooleanSetting autoPvpSwap = new BooleanSetting(this, "AutoPvpSwap", false);
   public ElytraHelper.SwapState chestSwapState = ElytraHelper.SwapState.IDLE;
   public final StopGPT chestTimer = new StopGPT();
   public static StopWatchP stopWatch = new StopWatchP();
   public ItemStack currentStack = ItemStack.EMPTY;
   public boolean pendingFly = false;
   public final StopGPT flyTimer = new StopGPT();
   public Item prevChestItem = Items.AIR;
   public boolean wasPvp = false;
   public boolean pvpJustEnded = false;
   public long pvpEndTime = 0L;
   public int pearlSlot = -1;
   public int oldSlot = -1;
   public ElytraHelper.UseState currentState = ElytraHelper.UseState.IDLE;
   public final StopGPT timer = new StopGPT();

   public boolean isPvpJustEnded() {
      if (this.pvpJustEnded && System.currentTimeMillis() - this.pvpEndTime < 3000L) {
         return true;
      } else {
         this.pvpJustEnded = false;
         return false;
      }
   }

   public void clearPvpEnded() {
      this.pvpJustEnded = false;
   }

   @EventHandler
   public void htwVZmQ(EventKey e) {
      if (e.getKey() == this.swapChestKey.get() && (!mc.player.isUsingItem() || mc.player.getOffHandStack().getItem() == Items.SHIELD)) {
         ItemStack chestItem = mc.player.getEquippedStack(EquipmentSlot.CHEST);
         int targetSlot = chestItem.getItem() == Items.ELYTRA ? this.NqoMmtB() : this.bFcEER(Items.ELYTRA);
         if (targetSlot >= 0 && this.chestSwapState == ElytraHelper.SwapState.IDLE) {
            this.chestSwapState = ElytraHelper.SwapState.SWAPPING;
            this.currentStack = chestItem;
            this.chestTimer.reset();
            stopWatch.reset();
         }
      } else if (e.getKey() == this.use.get() && !mc.player.isOnGround() && this.currentState == ElytraHelper.UseState.IDLE) {
         this.KAAklH();
      }
   }

   @EventHandler
   public void wuzCBZcXhyQ(EventUpdate e) {
      ItemStack currentChestStack = mc.player.getEquippedStack(EquipmentSlot.CHEST);
      Item currentItem = currentChestStack.getItem();
      if (currentItem == Items.ELYTRA && this.prevChestItem != Items.ELYTRA && this.autoFly.getValue()) {
         this.pendingFly = true;
         this.flyTimer.reset();
      }

      this.prevChestItem = currentItem;
      boolean currentPvp = ServerUtil.isPvp();
      if (this.wasPvp && !currentPvp) {
         this.pvpJustEnded = true;
         this.pvpEndTime = System.currentTimeMillis();
      }

      this.wasPvp = currentPvp;
      if (this.autoPvpSwap.getValue()
         && this.chestSwapState == ElytraHelper.SwapState.IDLE
         && mc.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
         boolean shouldSwap = false;
         if (ServerUtil.isPvp()) {
            shouldSwap = true;
         }

         if (!shouldSwap) {
            for (PlayerEntity player : mc.world.getPlayers()) {
               if (player != mc.player && player.isAlive() && !Client.get().friendManager().isFriend(player.getName().getString())) {
                  double dist = mc.player.distanceTo(player);
                  if (dist <= 5.0) {
                     shouldSwap = true;
                     break;
                  }
               }
            }
         }

         if (shouldSwap) {
            int chestplateSlot = this.NqoMmtB();
            if (chestplateSlot >= 0 && (!mc.player.isUsingItem() || mc.player.getOffHandStack().getItem() == Items.SHIELD)) {
               this.chestSwapState = ElytraHelper.SwapState.SWAPPING;
               this.currentStack = mc.player.getEquippedStack(EquipmentSlot.CHEST);
               this.chestTimer.reset();
               stopWatch.reset();
            }
         }
      }

      this.KBCnUc0();
      if (this.pendingFly && this.flyTimer.hasTimePassed(400L)) {
         if (this.autoFly.getValue()) {
            mc.player.networkHandler.sendChatCommand("fly");
         }

         this.pendingFly = false;
      }

      if (mc.interactionManager != null && this.currentState != ElytraHelper.UseState.IDLE) {
         this.CcTnXp(false);
         switch (this.currentState) {
            case PREPARE:
               if (this.timer.hasTimePassed(50L)) {
                  this.timer.reset();
                  this.currentState = ElytraHelper.UseState.SWAP;
               }
               break;
            case SWAP:
               if (this.pearlSlot < 9) {
                  mc.player.getInventory().setSelectedSlot(this.pearlSlot);
                  mc.interactionManager.syncSelectedSlot();
               } else if (!mc.player.isSprinting()) {
                  mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.pearlSlot, this.oldSlot, SlotActionType.SWAP, mc.player);
               }

               if (this.timer.hasTimePassed(30L)) {
                  this.timer.reset();
                  this.currentState = ElytraHelper.UseState.THROW;
               }
               break;
            case THROW:
               SwingAnimation.interactItem(Hand.MAIN_HAND);
               if (this.timer.hasTimePassed(30L)) {
                  this.timer.reset();
                  this.currentState = ElytraHelper.UseState.RESTORE;
               }
               break;
            case RESTORE:
               if (this.pearlSlot < 9) {
                  mc.player.getInventory().setSelectedSlot(this.oldSlot);
                  mc.interactionManager.syncSelectedSlot();
               } else {
                  if (!mc.player.isSprinting()) {
                     mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.pearlSlot, this.oldSlot, SlotActionType.SWAP, mc.player);
                  }

                  mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
               }

               this.timer.reset();
               this.currentState = ElytraHelper.UseState.COOLDOWN;
               break;
            case COOLDOWN:
               if (this.timer.hasTimePassed(70L)) {
                  this.CcTnXp(true);
                  this.currentState = ElytraHelper.UseState.IDLE;
               }
         }
      }
   }

   public void KAAklH() {
      if (mc.player != null) {
         this.pearlSlot = -1;

         for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.FIREWORK_ROCKET) {
               this.pearlSlot = i;
               break;
            }
         }

         if (this.pearlSlot == -1) {
            mc.player.sendMessage(Text.literal("Перл не найден!").formatted(Formatting.RED), true);
         } else {
            this.oldSlot = mc.player.getInventory().getSelectedSlot();
            this.timer.reset();
            this.currentState = ElytraHelper.UseState.PREPARE;
         }
      }
   }

   public void KBCnUc0() {
      if (this.chestSwapState != ElytraHelper.SwapState.IDLE) {
         if (mc.currentScreen != null) {
            this.chestSwapState = ElytraHelper.SwapState.IDLE;
            this.CcTnXp(true);
         } else {
            this.CcTnXp(false);
            switch (this.chestSwapState) {
               case SWAPPING:
                  if (!this.chestTimer.hasTimePassed(50L)) {
                     return;
                  }

                  ItemStack itemStack = mc.player.getEquippedStack(EquipmentSlot.CHEST);
                  int elytraSlot = this.bFcEER(Items.ELYTRA);
                  int chestplateSlot = this.NqoMmtB();
                  if (itemStack.getItem() != Items.ELYTRA && elytraSlot >= 0) {
                     this.bPNhJMnYq(elytraSlot, 6);
                     this.chestTimer.reset();
                     this.chestSwapState = ElytraHelper.SwapState.CLOSING;
                  } else if (itemStack.getItem() == Items.ELYTRA && chestplateSlot >= 0) {
                     this.bPNhJMnYq(chestplateSlot, 6);
                     this.chestTimer.reset();
                     this.chestSwapState = ElytraHelper.SwapState.CLOSING;
                  } else {
                     this.chestSwapState = ElytraHelper.SwapState.IDLE;
                     this.CcTnXp(true);
                  }
                  break;
               case CLOSING:
                  if (!this.chestTimer.hasTimePassed(70L)) {
                     return;
                  }

                  mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                  if (mc.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
                     this.pendingFly = true;
                     this.flyTimer.reset();
                  }

                  this.chestSwapState = ElytraHelper.SwapState.IDLE;
                  this.CcTnXp(true);
            }
         }
      }
   }

   public void bPNhJMnYq(int slot, int chestSlot) {
      if (mc.currentScreen == null) {
         int currentItemSlot = mc.player.getInventory().getSelectedSlot();
         if (slot >= 36 && slot <= 44) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, chestSlot, slot % 9, SlotActionType.SWAP, mc.player);
         } else {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, currentItemSlot, SlotActionType.SWAP, mc.player);
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, chestSlot, currentItemSlot, SlotActionType.SWAP, mc.player);
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, currentItemSlot, SlotActionType.SWAP, mc.player);
         }
      }
   }

   public int NqoMmtB() {
      if (mc.player == null) {
         return -1;
      } else {
         Item[] items = new Item[]{
            Items.NETHERITE_CHESTPLATE,
            Items.DIAMOND_CHESTPLATE,
            Items.CHAINMAIL_CHESTPLATE,
            Items.GOLDEN_CHESTPLATE,
            Items.IRON_CHESTPLATE,
            Items.LEATHER_CHESTPLATE
         };

         for (Item item : items) {
            for (int i = 0; i < 36; i++) {
               Item stack = mc.player.getInventory().getStack(i).getItem();
               if (stack == item) {
                  return i < 9 ? i + 36 : i;
               }
            }
         }

         return -1;
      }
   }

   public int bFcEER(Item input) {
      return InvUtil.find(input);
   }

   public void CcTnXp(boolean state) {
      KeyBinding[] movementKeys = new KeyBinding[]{mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey};
      long handle = mc.getWindow().getHandle();

      for (KeyBinding keyBinding : movementKeys) {
         boolean pressed = state && InputUtil.isKeyPressed(mc.getWindow(), keyBinding.getDefaultKey().getCode());
         keyBinding.setPressed(pressed);
      }
   }

   @Override
   public void onDisable() {
      stopWatch.reset();
      if (this.currentState != ElytraHelper.UseState.IDLE || this.chestSwapState != ElytraHelper.SwapState.IDLE) {
         this.CcTnXp(true);
      }

      this.currentState = ElytraHelper.UseState.IDLE;
      this.chestSwapState = ElytraHelper.SwapState.IDLE;
      super.onDisable();
   }

   @Environment(EnvType.CLIENT)
   public static enum SwapState {
      IDLE,
      SWAPPING,
      SWAPPED,
      USING,
      RETURNING,
      CLOSING;
   }

   @Environment(EnvType.CLIENT)
   public static enum UseState {
      IDLE,
      PREPARE,
      SWAP,
      THROW,
      RESTORE,
      COOLDOWN;
   }
}
