package radatiz.arwik.module.impl.combat;

import java.util.stream.IntStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PlayerHeadItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.module.impl.movement.Sprint;
import radatiz.arwik.utils.math.StopWatchP;
import radatiz.arwik.utils.notification.NotificationManager;

@ModuleInfo(
   name = "Auto Totem",
   desc = "Автоматически держит тотем в руке",
   category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AutoTotem extends Module {
   public final BooleanSetting elytraHealthCheck = new BooleanSetting(this, "Здоровье с элитрами", true);
   public final BooleanSetting tntCheck = new BooleanSetting(this, "Динамит", true);
   public final BooleanSetting fallCheck = new BooleanSetting(this, "Падение", false);
   public final BooleanSetting crystalCheck = new BooleanSetting(this, "Эндер-кристалл", false);
   public final BooleanSetting notSwapifEat = new BooleanSetting("Не свап при еде", true);
   public final SliderSetting health = new SliderSetting(this, "Здоровье", 4.0F, 1.0F, 20.0F, 0.5F);
   public final SliderSetting elytraHealth = new SliderSetting(this, "Здоровье на элитре", 9.0F, 0.0F, 20.0F, 0.5F)
      .setVisible(() -> this.elytraHealthCheck.getValue());
   public final SliderSetting crystalDistance = new SliderSetting(this, "Дистанция до крист", 4.0F, 1.0F, 10.0F, 1.0F)
      .setVisible(() -> this.crystalCheck.getValue());
   public final SliderSetting tntDistance = new SliderSetting(this, "Дистанция до тнт", 30.0F, 3.0F, 50.0F, 1.0F).setVisible(() -> this.tntCheck.getValue());
   public final BooleanSetting noBall = new BooleanSetting(this, "Не свапать если шар", false);
   public int oldSlot = -1;
   public ItemStack oldOffhandItem = ItemStack.EMPTY;
   public int nonEnchantedTotems;
   public final StopWatchP lockWatch = new StopWatchP();
   public boolean lockHeld;
   public int lastNotifiedTotemSlot = -1;

   @EventHandler
   public void update(EventUpdate eventUpdate) {
      if (mc.player != null && mc.player.isAlive() && mc.world != null) {
         this.nonEnchantedTotems = (int)IntStream.range(0, 36)
            .mapToObj(i -> mc.player.getInventory().getStack(i))
            .filter(s -> s.getItem() == Items.TOTEM_OF_UNDYING && !s.hasGlint())
            .count();
         if (!this.E7FLEm3KXMT()) {
            this.tf6PkCA();
         }
      } else {
         if (this.lockHeld) {
            this.lockHeld = false;
            this.UsXAbackuFJj();
         }
      }
   }

   public boolean E7FLEm3KXMT() {
      return mc.player.isUsingItem() && this.notSwapifEat.getValue() && !(mc.player.getActiveItem().getItem() instanceof ShieldItem);
   }

   public void tf6PkCA() {
      int slot = this.bECvkb();
      boolean totemInHand = this.isTotemInHands();
      if (this.lPj4AALO4aWm()) {
         if (slot >= 0 && !totemInHand) {
            if (!this.lockHeld) {
               this.ZZtVLDZD(false);
               AttackAura.stoptick = 3;
               Sprint.get().tick++;
               this.lockHeld = true;
               this.lockWatch.reset();
            }

            if (mc.currentScreen == null && !mc.player.isSprinting()) {
               if (this.oldOffhandItem.isEmpty() && !mc.player.getOffHandStack().isEmpty()) {
                  this.oldOffhandItem = mc.player.getOffHandStack().copy();
                  this.oldSlot = slot;
               }

               if (slot != this.lastNotifiedTotemSlot) {
                  this.lastNotifiedTotemSlot = slot;
                  int invIdx = slot >= 36 ? slot - 36 : slot;
                  ItemStack totem = mc.player.getInventory().getStack(invIdx).copy();
                  if (!totem.isEmpty()) {
                     NotificationManager.send("Тотем подложен", NotificationManager.Type.MODULE, totem, 2000L);
                  }
               }

               this.rH5XWpkX(slot, 40);
               this.lockHeld = false;
               this.ZZtVLDZD(true);
               return;
            }

            if (this.lockHeld && this.lockWatch.isReached(250L)) {
               this.lockHeld = false;
               this.ZZtVLDZD(true);
               this.UsXAbackuFJj();
            }
         }
      } else if (this.oldSlot != -1 && !this.oldOffhandItem.isEmpty()) {
         if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) && !this.lPj4AALO4aWm()) {
            if (!this.lockHeld) {
               this.ZZtVLDZD(false);
               AttackAura.stoptick = 3;
               Sprint.get().tick++;
               this.lockHeld = true;
               this.lockWatch.reset();
            }

            if (mc.currentScreen == null && !mc.player.isSprinting()) {
               this.rH5XWpkX(this.oldSlot, 40);
               this.lockHeld = false;
               this.UsXAbackuFJj();
               this.ZZtVLDZD(true);
               return;
            }

            if (this.lockHeld && this.lockWatch.isReached(250L)) {
               this.lockHeld = false;
               this.ZZtVLDZD(true);
               this.UsXAbackuFJj();
            }
         } else {
            this.rH5XWpkX(this.oldSlot, 40);
            this.UsXAbackuFJj();
         }
      } else {
         this.UsXAbackuFJj();
      }
   }

   public void rH5XWpkX(int slot, int button) {
      mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, button, SlotActionType.SWAP, mc.player);
      mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
   }

   public void UsXAbackuFJj() {
      this.oldOffhandItem = ItemStack.EMPTY;
      this.oldSlot = -1;
      this.lastNotifiedTotemSlot = -1;
   }

   public int bECvkb() {
      for (int i = 0; i < 36; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.getItem() == Items.TOTEM_OF_UNDYING && !stack.hasGlint()) {
            return i < 9 ? i + 36 : i;
         }
      }

      for (int ix = 0; ix < 36; ix++) {
         ItemStack stack = mc.player.getInventory().getStack(ix);
         if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
            return ix < 9 ? ix + 36 : ix;
         }
      }

      return -1;
   }

   public boolean isTotemInHands() {
      ItemStack mainHand = mc.player.getMainHandStack();
      ItemStack offHand = mc.player.getOffHandStack();
      if (mainHand.getItem() == Items.TOTEM_OF_UNDYING) {
         return !mainHand.hasGlint() || this.nonEnchantedTotems <= 0;
      } else {
         return offHand.getItem() != Items.TOTEM_OF_UNDYING ? false : !offHand.hasGlint() || this.nonEnchantedTotems <= 0;
      }
   }

   public boolean lPj4AALO4aWm() {
      boolean flag1 = this.BzEfBgVUnV();
      boolean flag2 = this.PnDrzmz();
      boolean flag3 = this.kAxmb1();
      boolean flag4 = this.QGHdgJtbX();
      boolean flag6 = mc.player.getHealth() + this.jw2rlpc0g() <= this.health.getValue();
      return flag1 || flag2 || flag3 || flag4 || flag6;
   }

   public boolean BzEfBgVUnV() {
      ItemStack chestStack = mc.player.getEquippedStack(EquipmentSlot.CHEST);
      boolean elytra = chestStack.getItem() == Items.ELYTRA && this.elytraHealthCheck.getValue();
      return elytra && this.czBVcFltt5v();
   }

   public boolean QGHdgJtbX() {
      return !this.fallCheck.getValue() ? false : !mc.player.isOnGround() && mc.player.getVelocity().y < -0.8F;
   }

   public boolean czBVcFltt5v() {
      return mc.player.getHealth() + this.jw2rlpc0g() <= this.elytraHealth.getValue();
   }

   public boolean PnDrzmz() {
      if (!this.crystalCheck.getValue()) {
         return false;
      } else {
         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof EndCrystalEntity && mc.player.distanceTo(entity) <= this.crystalDistance.getValue()) {
               return !(mc.player.getOffHandStack().getItem() instanceof PlayerHeadItem) || !this.noBall.getValue();
            }
         }

         return false;
      }
   }

   public boolean kAxmb1() {
      if (!this.tntCheck.getValue()) {
         return false;
      } else {
         for (Entity entity : mc.world.getEntities()) {
            float distance = mc.player.distanceTo(entity);
            if ((entity instanceof TntEntity || entity instanceof TntMinecartEntity) && distance <= this.tntDistance.getValue()) {
               return true;
            }
         }

         return false;
      }
   }

   public float jw2rlpc0g() {
      return mc.player.getAbsorptionAmount();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      if (this.lockHeld) {
         this.lockHeld = false;
      }

      this.UsXAbackuFJj();
   }

   public void ZZtVLDZD(boolean state) {
      KeyBinding[] movementKeys = new KeyBinding[]{mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey};
      long handle = mc.getWindow().getHandle();

      for (KeyBinding keyBinding : movementKeys) {
         boolean pressed = state && InputUtil.isKeyPressed(mc.getWindow(), keyBinding.getDefaultKey().getCode());
         keyBinding.setPressed(pressed);
      }
   }
}
