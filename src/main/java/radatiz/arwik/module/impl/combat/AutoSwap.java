package radatiz.arwik.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;
import radatiz.arwik.manager.event_impl.EventKey;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BindSetting;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.utils.math.InvUtil;
import radatiz.arwik.utils.math.StopWatchShadow;
import radatiz.arwik.utils.notification.NotificationManager;

@ModuleInfo(
   name = "Auto Swap",
   category = Category.COMBAT,
   desc = "Свап предметов по клавише."
)
@Environment(EnvType.CLIENT)
public class AutoSwap extends Module {
   public final ModeSetting mode = new ModeSetting(this, "Режим", "Двойной", "Тройной");
   public final ModeSetting firstItemSetting = new ModeSetting(this, "Первый предмет", "Шар", "Золотое яблоко", "Щит", "Тотем")
      .setVisible(() -> this.mode.is("Двойной"));
   public final ModeSetting secondItemSetting = new ModeSetting(this, "Второй предмет", "Шар 2", "Золотое яблоко 2", "Щит 2", "Тотем 2")
      .setVisible(() -> this.mode.is("Двойной"));
   public final BindSetting bind = new BindSetting(this, "Клавиша свапа", -1);
   public final BooleanSetting swaprender = new BooleanSetting(this, "Уведомления о свапе", true);
   public final BooleanSetting onlyEnchanted = new BooleanSetting(this, "Только Зач. Тотем", false).setVisible(() -> this.mode.is("Двойной"));
   public final BooleanSetting tripleAnimations = new BooleanSetting(this, "Анимации тройного", true).setVisible(() -> this.mode.is("РўСЂРѕР№РЅРѕР№"));
   public boolean swap;
   public boolean hand;
   public final StopWatchShadow swapWatch = new StopWatchShadow();
   public boolean bypassActive;
   public boolean bypassSwapped;
   public int bypassSlot = -1;
   public String bypassItemName = "";
   public ItemStack[] tripleSlotItems = new ItemStack[]{null, null, null};

   public boolean YvcahmE1wJ() {
      int k = this.bind.get();
      if (k == -1) {
         return false;
      } else {
         long handle = mc.getWindow().getHandle();
         return k >= 0 && k <= 7 ? GLFW.glfwGetMouseButton(handle, k) == 1 : InputUtil.isKeyPressed(mc.getWindow(), k);
      }
   }

   @EventHandler
   public void update(EventTick event) {
      if (!mc.player.isAlive()) {
         this.cU9UUPalW(true);
      }

      if (this.mode.getValue().equals("Тройной") && mc.currentScreen instanceof TripleWheelScreen ws) {
         if (!this.YvcahmE1wJ() && !ws.isSelectionAnimating()) {
            int hov = ws.getHoveredSlot();
            if (this.tripleAnimations.getValue()) {
               if (hov < 0) {
                  ws.startCloseAnimation(null);
                  return;
               }

               ws.startSelectionAnimation(hov, () -> this.executeTripleSwap(hov));
            } else {
               mc.setScreen(null);
               if (hov >= 0) {
                  this.executeTripleSwap(hov);
               }
            }
         }
      } else {
         ScreenHandler screenHandler = mc.player.currentScreenHandler;
         if (this.bypassActive) {
            if (!this.bypassSwapped && this.bypassSlot != -1 && !mc.player.isSprinting()) {
               int invSlot = this.bypassSlot >= 36 ? this.bypassSlot - 36 : this.bypassSlot;
               ItemStack swappedItem = mc.player.getInventory().getStack(invSlot).copy();
               mc.interactionManager
                  .clickSlot(screenHandler.syncId, this.bypassSlot < 9 ? this.bypassSlot + 36 : this.bypassSlot, 40, SlotActionType.SWAP, mc.player);
               mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(screenHandler.syncId));
               this.cU9UUPalW(true);
               if (this.swaprender.getValue()) {
                  String name = !this.bypassItemName.isEmpty() ? this.bypassItemName : (swappedItem.isEmpty() ? "предмет" : swappedItem.getName().getString());
                  if (!swappedItem.isEmpty()) {
                     NotificationManager.send("Свапнул на " + name, NotificationManager.Type.INFO, swappedItem.copy(), 2000L);
                  } else {
                     NotificationManager.send("Свапнул на " + name, NotificationManager.Type.INFO, 2000L);
                  }
               }

               this.bypassSwapped = true;
            }

            if (this.bypassSwapped || this.swapWatch.hasTimeElapsed(500L)) {
               this.bypassActive = false;
               this.bypassSwapped = false;
               this.bypassSlot = -1;
               this.bypassItemName = "";
            }
         } else {
            if (this.mode.getValue().equals("Двойной")) {
               if (this.swap && this.hand) {
                  if (this.firstItemSetting.getValue().equals("Шар")) {
                     this.LJeHb1(Items.PLAYER_HEAD, "Шар", false);
                  } else if (this.firstItemSetting.getValue().equals("Тотем")) {
                     this.LJeHb1(Items.TOTEM_OF_UNDYING, "Тотем", this.onlyEnchanted.getValue());
                  } else if (this.firstItemSetting.getValue().equals("Золотое яблоко")) {
                     this.LJeHb1(Items.GOLDEN_APPLE, "Золотое яблоко", false);
                  } else if (this.firstItemSetting.getValue().equals("Щит")) {
                     this.LJeHb1(Items.SHIELD, "Щит", false);
                  }

                  this.hand = false;
               }

               if (this.swap) {
                  if (this.secondItemSetting.getValue().equals("Шар 2")) {
                     this.LJeHb1(Items.PLAYER_HEAD, "Шар", false);
                  } else if (this.secondItemSetting.getValue().equals("Золотое яблоко 2")) {
                     this.LJeHb1(Items.GOLDEN_APPLE, "Золотое яблоко", false);
                  } else if (this.secondItemSetting.getValue().equals("Тотем 2")) {
                     this.LJeHb1(Items.TOTEM_OF_UNDYING, "Тотем", this.onlyEnchanted.getValue());
                  } else if (this.secondItemSetting.getValue().equals("Щит 2")) {
                     this.LJeHb1(Items.SHIELD, "Щит", false);
                  }

                  this.hand = true;
               }
            }
         }
      }
   }

   @EventHandler
   public void input(EventKey event) {
      if (mc.currentScreen == null && this.bind.get() != -1) {
         if (event.getKey() == this.bind.get()) {
            if (this.mode.getValue().equals("Двойной")) {
               this.swap = true;
            } else if (this.mode.getValue().equals("Тройной")) {
               mc.execute(() -> mc.setScreen(new TripleWheelScreen(this)));
            }
         }
      }
   }

   public void executeTripleSwap(int slotIndex) {
      if (mc.player != null) {
         ItemStack target = this.tripleSlotItems[slotIndex];
         if (target != null && !target.isEmpty()) {
            int slot = this.H1os4yuc0z6(target);
            if (slot != -1) {
               this.cU9UUPalW(false);
               AttackAura.stoptick = 3;
               this.bypassActive = true;
               this.bypassSwapped = false;
               this.bypassSlot = slot;
               this.bypassItemName = target.getName().getString();
               this.swapWatch.reset();
               this.swap = false;
            }
         }
      }
   }

   public boolean isTripleAnimationsEnabled() {
      return this.tripleAnimations.getValue();
   }

   public int H1os4yuc0z6(ItemStack target) {
      for (int i = 0; i < 36; i++) {
         ItemStack s = mc.player.getInventory().getStack(i);
         if (ItemStack.areItemsAndComponentsEqual(s, target)) {
            return i < 9 ? i + 36 : i;
         }
      }

      for (int ix = 0; ix < 36; ix++) {
         ItemStack s = mc.player.getInventory().getStack(ix);
         if (!s.isEmpty() && s.getItem() == target.getItem()) {
            return ix < 9 ? ix + 36 : ix;
         }
      }

      return -1;
   }

   public void LJeHb1(Item item, String itemName, boolean onlyEnchanted) {
      int slot = item == Items.TOTEM_OF_UNDYING ? this.WBrW92Ywk(onlyEnchanted) : InvUtil.find(item);
      if (slot != -1) {
         this.cU9UUPalW(false);
         AttackAura.stoptick = 3;
         this.bypassActive = true;
         this.bypassSwapped = false;
         this.bypassSlot = slot;
         this.bypassItemName = itemName;
         this.swapWatch.reset();
      }

      this.swap = false;
   }

   public int WBrW92Ywk(boolean onlyEnchanted) {
      if (mc.player == null) {
         return -1;
      } else {
         for (int i = 0; i < 36; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.getItem() == Items.TOTEM_OF_UNDYING && s.hasGlint()) {
               return i < 9 ? i + 36 : i;
            }
         }

         if (!onlyEnchanted) {
            for (int ix = 0; ix < 36; ix++) {
               ItemStack s = mc.player.getInventory().getStack(ix);
               if (s.getItem() == Items.TOTEM_OF_UNDYING) {
                  return ix < 9 ? ix + 36 : ix;
               }
            }
         }

         return -1;
      }
   }

   @Override
   public void onDisable() {
      if (mc.currentScreen instanceof TripleWheelScreen || mc.currentScreen instanceof TriplePickerScreen) {
         mc.execute(() -> mc.setScreen(null));
      }

      super.onDisable();
   }

   public void cU9UUPalW(boolean state) {
      KeyBinding[] movementKeys = new KeyBinding[]{mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey};

      for (KeyBinding keyBinding : movementKeys) {
         boolean pressed = state && InputUtil.isKeyPressed(mc.getWindow(), keyBinding.getDefaultKey().getCode());
         keyBinding.setPressed(pressed);
      }
   }
}
