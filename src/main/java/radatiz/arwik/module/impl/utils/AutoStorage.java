package radatiz.arwik.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import radatiz.arwik.manager.event_impl.EventKey;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BindSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.utils.math.MathUtil;
import radatiz.arwik.utils.math.StopGPT;

@ModuleInfo(
   name = "Auto Storage",
   desc = "Авто продажа предметов в аук (работает хуево)",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AutoStorage extends Module {
   public final BindSetting bind = new BindSetting(this, "Бинд", -1);
   public final ModeSetting mode = new ModeSetting(this, "Режим", "Только ценные", "Все предметы");
   public AutoStorage.State state = AutoStorage.State.IDLE;
   public final StopGPT timer = new StopGPT();
   public boolean triggeredByChestStealer = false;
   public long nextDelay = 0L;

   @EventHandler
   public void onKey(EventKey e) {
      if (mc.player != null && mc.world != null) {
         if (e.getKey() == this.bind.get()) {
            this.trigger();
         }
      }
   }

   public void trigger() {
      if (mc.player != null) {
         if (this.state == AutoStorage.State.IDLE) {
            mc.player.networkHandler.sendChatCommand("clan storage");
            this.state = AutoStorage.State.WAITING_FOR_OPEN;
            this.timer.reset();
            this.triggeredByChestStealer = false;
         }
      }
   }

   public boolean isWorking() {
      return this.state != AutoStorage.State.IDLE;
   }

   @EventHandler
   public void onTick(EventTick e) {
      if (mc.player != null && mc.world != null) {
         switch (this.state) {
            case WAITING_FOR_OPEN:
               if (mc.currentScreen instanceof GenericContainerScreen) {
                  this.state = AutoStorage.State.MOVING_ITEMS;
                  this.timer.reset();
                  this.nextDelay = 0L;
               } else if (this.timer.hasTimePassed(5000L)) {
                  this.state = AutoStorage.State.IDLE;
                  if (this.triggeredByChestStealer) {
                     this.triggeredByChestStealer = false;
                  }
               }
               break;
            case MOVING_ITEMS:
               if (!(mc.currentScreen instanceof GenericContainerScreen screen)) {
                  this.state = AutoStorage.State.IDLE;
                  return;
               }

               if (!this.timer.hasTimePassed(this.nextDelay)) {
                  return;
               }

               this.wAVXyV(screen);
               break;
            case CLOSING:
               if (mc.currentScreen != null) {
                  mc.currentScreen.close();
                  mc.setScreen(null);
               }

               this.state = AutoStorage.State.IDLE;
               if (this.triggeredByChestStealer) {
                  this.triggeredByChestStealer = false;
               }
         }
      } else {
         this.state = AutoStorage.State.IDLE;
      }
   }

   public void wAVXyV(GenericContainerScreen screen) {
      int rows = ((GenericContainerScreenHandler)screen.getScreenHandler()).getRows();
      int containerSize = rows * 9;
      int totalSlots = ((GenericContainerScreenHandler)screen.getScreenHandler()).slots.size();
      boolean movedItem = false;

      for (int i = containerSize; i < totalSlots; i++) {
         Slot slot = ((GenericContainerScreenHandler)screen.getScreenHandler()).getSlot(i);
         if (slot.hasStack()) {
            boolean shouldMove = this.mode.is("Все предметы") || this.isValuableItem(slot.getStack());
            if (shouldMove) {
               mc.interactionManager.clickSlot(((GenericContainerScreenHandler)screen.getScreenHandler()).syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
               this.nextDelay = (long)MathUtil.random(120.0, 150.0);
               this.timer.reset();
               movedItem = true;
               return;
            }
         }
      }

      if (!movedItem) {
         this.state = AutoStorage.State.CLOSING;
      }
   }

   public boolean isValuableItem(ItemStack stack) {
      if (stack.getName().getString().contains("★") && stack != Items.ARROW.getDefaultStack()) {
         return true;
      } else {
         Item item = stack.getItem();
         return item == Items.SPLASH_POTION
            || item == Items.DRAGON_HEAD
            || item == Items.VILLAGER_SPAWN_EGG
            || item == Items.ZOMBIE_VILLAGER_SPAWN_EGG
            || item == Items.DIAMOND
            || item == Items.NETHERITE_SCRAP
            || item == Items.NETHERITE_INGOT
            || item == Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE
            || item == Items.ENCHANTED_GOLDEN_APPLE
            || item == Items.EMERALD_ORE
            || item == Items.ENDER_EYE
            || item == Items.TNT
            || item == Items.NETHER_STAR
            || item == Items.GOLDEN_APPLE
            || item == Items.WITHER_SKELETON_SKULL
            || item == Items.DIAMOND_BLOCK
            || item == Items.NETHERITE_SWORD
            || item == Items.NETHERITE_HELMET
            || item == Items.NETHERITE_LEGGINGS
            || item == Items.NETHERITE_CHESTPLATE
            || item == Items.NETHERITE_BOOTS
            || item == Items.TRIPWIRE_HOOK
            || item == Items.BEACON
            || item == Items.SNOWBALL
            || item == Items.IRON_NUGGET
            || item == Items.TOTEM_OF_UNDYING
            || item == Items.ELYTRA
            || item == Items.REINFORCED_DEEPSLATE;
      }
   }

   @Override
   public void onDisable() {
      this.state = AutoStorage.State.IDLE;
      super.onDisable();
   }

   @Environment(EnvType.CLIENT)
   public static enum State {
      IDLE,
      WAITING_FOR_OPEN,
      MOVING_ITEMS,
      CLOSING;
   }
}
