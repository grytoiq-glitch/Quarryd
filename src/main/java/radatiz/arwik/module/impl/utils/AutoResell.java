package radatiz.arwik.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;

@ModuleInfo(
   name = "Auto Resell",
   desc = "Автоматический переставляет предметы на ауке (может плохо работать)",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AutoResell extends Module {
   public static final int PERIOD_TICKS = 1200;
   public static final int OPEN_TIMEOUT_TICKS = 100;
   public static final int TICK_DELAY = 6;
   public AutoResell.State state = AutoResell.State.IDLE;
   public int cooldownTicks;
   public int waitTicks;
   public int noScreenTicks;

   @Override
   public void onEnable() {
      this.W4BdSblMZwji();
   }

   @Override
   public void onDisable() {
      this.state = AutoResell.State.IDLE;
      this.cooldownTicks = 0;
      this.waitTicks = 0;
      this.noScreenTicks = 0;
   }

   @EventHandler
   public void onTick(EventTick event) {
      if (mc.player != null && mc.world != null && mc.interactionManager != null) {
         if (this.waitTicks > 0) {
            this.waitTicks--;
         } else {
            switch (this.state) {
               case IDLE:
                  this.PxNoswQbVA();
                  break;
               case OPEN_AH:
                  this.Zei5SRssI();
                  break;
               case CLICK_STORAGE:
                  this.GcTKP1IE4S();
                  break;
               case CLICK_RELIST:
                  this.PtS6KBHqt();
                  break;
               case CLOSE:
                  this.sG0DMzM();
            }
         }
      }
   }

   public void PxNoswQbVA() {
      if (this.cooldownTicks > 0) {
         this.cooldownTicks--;
      } else {
         this.W4BdSblMZwji();
      }
   }

   public void W4BdSblMZwji() {
      if (mc.player == null) {
         this.state = AutoResell.State.IDLE;
      } else {
         if (mc.currentScreen != null) {
            mc.player.closeHandledScreen();
         }

         this.GNrjuZnXj("ah");
         this.state = AutoResell.State.OPEN_AH;
         this.noScreenTicks = 0;
         this.waitTicks = 20;
      }
   }

   public void Zei5SRssI() {
      if (mc.currentScreen instanceof GenericContainerScreen) {
         this.noScreenTicks = 0;
         this.state = AutoResell.State.CLICK_STORAGE;
         this.waitTicks = 2;
      } else if (++this.noScreenTicks >= 100) {
         this.GNrjuZnXj("ah");
         this.noScreenTicks = 0;
         this.waitTicks = 20;
      } else {
         this.waitTicks = 6;
      }
   }

   public void GcTKP1IE4S() {
      if (mc.currentScreen instanceof GenericContainerScreen screen) {
         GenericContainerScreenHandler var4 = (GenericContainerScreenHandler)screen.getScreenHandler();
         if (this.aeNOpnsjuXF(var4) >= 0) {
            this.state = AutoResell.State.CLICK_RELIST;
            this.waitTicks = 2;
         } else {
            int storage = this.iLsyOCw0(var4);
            if (storage < 0) {
               this.waitTicks = 6;
            } else {
               mc.interactionManager.clickSlot(var4.syncId, storage, 0, SlotActionType.PICKUP, mc.player);
               this.state = AutoResell.State.CLICK_RELIST;
               this.waitTicks = 8;
            }
         }
      } else {
         this.state = AutoResell.State.OPEN_AH;
         this.waitTicks = 6;
      }
   }

   public void PtS6KBHqt() {
      if (mc.currentScreen instanceof GenericContainerScreen screen) {
         GenericContainerScreenHandler var4 = (GenericContainerScreenHandler)screen.getScreenHandler();
         int relist = this.aeNOpnsjuXF(var4);
         if (relist < 0) {
            this.waitTicks = 6;
         } else {
            mc.interactionManager.clickSlot(var4.syncId, relist, 0, SlotActionType.PICKUP, mc.player);
            this.state = AutoResell.State.CLOSE;
            this.waitTicks = 6;
         }
      } else {
         this.state = AutoResell.State.OPEN_AH;
         this.waitTicks = 6;
      }
   }

   public void sG0DMzM() {
      if (mc.currentScreen != null) {
         mc.player.closeHandledScreen();
      }

      this.state = AutoResell.State.IDLE;
      this.cooldownTicks = 1200;
      this.waitTicks = 0;
      this.noScreenTicks = 0;
   }

   public int iLsyOCw0(GenericContainerScreenHandler handler) {
      int containerSlots = handler.getRows() * 9;

      for (int i = 0; i < containerSlots; i++) {
         Slot slot = handler.getSlot(i);
         if (slot.hasStack() && slot.getStack().getItem() == Items.ENDER_CHEST) {
            return i;
         }
      }

      return this.CoKXyr(handler, "хранилище");
   }

   public int aeNOpnsjuXF(GenericContainerScreenHandler handler) {
      int containerSlots = handler.getRows() * 9;

      for (int i = 0; i < containerSlots; i++) {
         Slot slot = handler.getSlot(i);
         if (slot.hasStack()) {
            ItemStack stack = slot.getStack();
            String text = this.dElQiSdkefd(stack);
            if (stack.getItem() == Items.CLOCK && text.contains("перевыстав")) {
               return i;
            }
         }
      }

      return this.CoKXyr(handler, "перевыставить предметы");
   }

   public int CoKXyr(GenericContainerScreenHandler handler, String needle) {
      int containerSlots = handler.getRows() * 9;

      for (int i = 0; i < containerSlots; i++) {
         Slot slot = handler.getSlot(i);
         if (slot.hasStack() && this.dElQiSdkefd(slot.getStack()).contains(needle)) {
            return i;
         }
      }

      return -1;
   }

   public String dElQiSdkefd(ItemStack stack) {
      StringBuilder text = new StringBuilder(this.dGqEKB(stack.getName().getString()));
      LoreComponent lore = (LoreComponent)stack.getComponents().get(DataComponentTypes.LORE);
      if (lore != null) {
         for (Text line : lore.lines()) {
            text.append(' ').append(this.dGqEKB(line.getString()));
         }
      }

      return text.toString();
   }

   public String dGqEKB(String text) {
      return text == null ? "" : text.replaceAll("§.", "").trim().toLowerCase();
   }

   public void GNrjuZnXj(String command) {
      mc.player.networkHandler.sendChatCommand(command.startsWith("/") ? command.substring(1) : command);
   }

   @Environment(EnvType.CLIENT)
   public static enum State {
      IDLE,
      OPEN_AH,
      CLICK_STORAGE,
      CLICK_RELIST,
      CLOSE;
   }
}
