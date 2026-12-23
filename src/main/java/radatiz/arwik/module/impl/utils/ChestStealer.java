package radatiz.arwik.module.impl.utils;

import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.utils.math.MathUtil;
import radatiz.arwik.utils.math.ServerUtil;
import radatiz.arwik.utils.math.StopGPT;

@ModuleInfo(
   name = "Chest Stealer",
   desc = "Быстро пиздит ресы с сундука",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class ChestStealer extends Module {
   public final ModeSetting mode = new ModeSetting(this, "Режим", "Normal", "Warden", "Danj");
   public final BooleanSetting autoClan = new BooleanSetting(this, "AutoClanStorage", false);
   public final BooleanSetting autoEc = new BooleanSetting(this, "Авто /ec", false);
   public final BooleanSetting closeEmpty = new BooleanSetting(this, "Закрывать пустой", true);
   public final BooleanSetting autoOpen = new BooleanSetting(this, "AutoOpen", true);
   public final Set<BlockPos> openedChests = new HashSet<>();
   public final StopGPT timer = new StopGPT();
   public final StopGPT openTimer = new StopGPT();
   public final StopGPT ecTimer = new StopGPT();
   public final StopGPT closeTimer = new StopGPT();
   public long nextDelay = 0L;
   public BlockPos lastOpenedChest = null;
   public boolean waitingForLoot = false;
   public ChestStealer.EcState ecState = ChestStealer.EcState.IDLE;

   @Override
   public void onEnable() {
      super.onEnable();
      this.openedChests.clear();
      this.timer.reset();
      this.openTimer.reset();
      this.ecState = ChestStealer.EcState.IDLE;
      this.closeTimer.reset();
      this.lastOpenedChest = null;
      this.waitingForLoot = false;
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.openedChests.clear();
      this.ecState = ChestStealer.EcState.IDLE;
      this.lastOpenedChest = null;
      this.waitingForLoot = false;
   }

   @EventHandler
   public void onLoadWorld(WorldLoadEvent event) {
      this.openedChests.clear();
      this.openTimer.reset();
      this.timer.reset();
   }

   public String Y8VYFXrzS() {
      return mc.currentScreen instanceof GenericContainerScreen screen ? screen.getTitle().getString() : "";
   }

   public boolean GLsQAcFX() {
      String title = this.Y8VYFXrzS();
      if (this.mode.is("Warden")) {
         return title.contains("Сундук");
      } else {
         return this.mode.is("Danj") ? title.contains("Бочка") : true;
      }
   }

   public boolean tYJyIajwXpj() {
      String title = this.Y8VYFXrzS();
      return this.autoClan.getValue() ? title.contains("Клан: Хранилище") : true;
   }

   @EventHandler
   public void onTick(EventTick e) {
      if (mc.player != null && mc.world != null) {
         if ((this.mode.is("Warden") || this.mode.is("Danj"))
            && !this.autoOpen.getValue()
            && mc.currentScreen instanceof GenericContainerScreen screen
            && this.closeTimer.hasTimePassed(500L)) {
            String title = screen.getTitle().getString();
            boolean hasZeroTimer = title.contains("0:00") || title.contains("0.00");
            boolean isContainerEmpty = this.EwwdalaBmJ(screen);
            if (hasZeroTimer || isContainerEmpty && this.waitingForLoot) {
               mc.player.closeHandledScreen();
               this.closeTimer.reset();
               this.waitingForLoot = true;
               return;
            }

            if (!isContainerEmpty) {
               this.waitingForLoot = false;
            }
         }

         if (this.autoClan.getValue() && this.autoEc.getValue()) {
            this.autoEc.set(false);
         }

         if (this.ecState != ChestStealer.EcState.IDLE) {
            this.CfjTe2zc();
         } else if (mc.currentScreen instanceof GenericContainerScreen screen) {
            AutoStorage autoStorage = Client.get().moduleManager().get(AutoStorage.class);
            if (autoStorage == null || !autoStorage.isWorking()) {
               if (this.mode.is("Warden") || this.mode.is("Danj")) {
                  double x = mc.player.getX();
                  double y = mc.player.getY();
                  double z = mc.player.getZ();
                  boolean inXZ = Math.abs(Math.abs(x) - 2000.0) <= 150.0 && Math.abs(Math.abs(z) - 2000.0) <= 150.0;
                  if (!inXZ) {
                     return;
                  }

                  if (!this.GLsQAcFX()) {
                     return;
                  }

                  if (((GenericContainerScreenHandler)screen.getScreenHandler()).getRows() == 6) {
                     return;
                  }
               }

               if (this.timer.hasTimePassed(this.nextDelay)) {
                  this.tZLOdCWqT(screen);
               }
            }
         } else {
            this.nextDelay = 0L;
         }
      }
   }

   public void tZLOdCWqT(GenericContainerScreen screen) {
      int rows = ((GenericContainerScreenHandler)screen.getScreenHandler()).getRows();
      int containerSize = rows * 9;
      boolean foundItemToSteal = false;
      boolean chestIsEmpty = true;

      for (int i = 0; i < containerSize; i++) {
         Slot slot = ((GenericContainerScreenHandler)screen.getScreenHandler()).getSlot(i);
         if (slot.hasStack()) {
            chestIsEmpty = false;
            boolean shouldSteal = true;
            if (this.mode.is("Warden") || this.mode.is("Danj")) {
               shouldSteal = this.isValuableItem(slot.getStack());
            }

            if (shouldSteal) {
               foundItemToSteal = true;
               mc.interactionManager.clickSlot(((GenericContainerScreenHandler)screen.getScreenHandler()).syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
               this.timer.reset();
               this.nextDelay = 0L;
               return;
            }
         }
      }

      if (!foundItemToSteal && (chestIsEmpty || this.closeEmpty.getValue())) {
         mc.player.closeHandledScreen();
         if (this.autoEc.getValue()) {
            this.ecState = ChestStealer.EcState.WAITING_EC;
            this.ecTimer.reset();
            mc.player.networkHandler.sendChatCommand("ec");
         } else if (this.autoClan.getValue() && !ServerUtil.isPvp()) {
            AutoStorage storage = Client.get().moduleManager().get(AutoStorage.class);
            if (storage != null) {
               if (!storage.isEnabled()) {
                  storage.setEnabled(true);
               }

               storage.trigger();
               storage.triggeredByChestStealer = true;
            }
         }
      }
   }

   public void CfjTe2zc() {
      switch (this.ecState) {
         case WAITING_EC:
            if (mc.currentScreen instanceof GenericContainerScreen) {
               this.ecState = ChestStealer.EcState.MOVING_TO_EC;
               this.ecTimer.reset();
               this.nextDelay = (long)MathUtil.random(120.0, 150.0);
            } else if (this.ecTimer.hasTimePassed(5000L)) {
               this.ecState = ChestStealer.EcState.IDLE;
            }
            break;
         case MOVING_TO_EC:
            if (!(mc.currentScreen instanceof GenericContainerScreen screen)) {
               this.ecState = ChestStealer.EcState.IDLE;
               return;
            }

            if (!this.ecTimer.hasTimePassed(this.nextDelay)) {
               return;
            }

            int rows = ((GenericContainerScreenHandler)screen.getScreenHandler()).getRows();
            int containerSize = rows * 9;
            int totalSlots = ((GenericContainerScreenHandler)screen.getScreenHandler()).slots.size();
            boolean moved = false;

            for (int i = containerSize; i < totalSlots; i++) {
               Slot slot = ((GenericContainerScreenHandler)screen.getScreenHandler()).getSlot(i);
               if (slot.hasStack() && this.isValuableItem(slot.getStack())) {
                  mc.interactionManager
                     .clickSlot(((GenericContainerScreenHandler)screen.getScreenHandler()).syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                  this.nextDelay = (long)MathUtil.random(120.0, 150.0);
                  this.ecTimer.reset();
                  moved = true;
                  return;
               }
            }

            if (!moved) {
               this.ecState = ChestStealer.EcState.CLOSING_EC;
            }
            break;
         case CLOSING_EC:
            if (mc.currentScreen != null) {
               mc.player.closeHandledScreen();
            }

            this.ecState = ChestStealer.EcState.IDLE;
      }
   }

   public boolean isValuableItem(ItemStack stack) {
      Item item = stack.getItem();
      String name = stack.getName().getString();
      if (item == Items.ARROW || name.contains("Стрела")) {
         return false;
      } else if (name.contains("Хлопушка")) {
         return false;
      } else {
         return name.contains("★")
            ? true
            : item == Items.SPLASH_POTION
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

   @EventHandler
   public void onUpdate(EventUpdate e) {
      if (mc.player != null && mc.world != null) {
         if (this.mode.is("Warden") || this.mode.is("Danj")) {
            if (this.autoOpen.getValue()) {
               if (!(mc.currentScreen instanceof GenericContainerScreen)) {
                  double x = mc.player.getX();
                  double z = mc.player.getZ();
                  boolean inXZ = Math.abs(Math.abs(x) - 2000.0) <= 150.0 && Math.abs(Math.abs(z) - 2000.0) <= 150.0;
                  if (inXZ) {
                     BlockPos target = this.oh6iqkLVv();
                     if (target != null) {
                        float[] rots = this.a1qAKb0HuN(target);
                        float newYaw = this.QfttntFmGB4(mc.player.getYaw(), rots[0], 15.0F);
                        float newPitch = this.QfttntFmGB4(mc.player.getPitch(), rots[1], 15.0F);
                        RotationProcess.update(new Rotation(newYaw, newPitch), 400.0F, 400.0F, 1, 1);
                        if (this.openTimer.hasTimePassed(200L)) {
                           double maxDistance = 16.0;
                           if (mc.player.squaredDistanceTo(target.toCenterPos()) < maxDistance) {
                              BlockHitResult hit = new BlockHitResult(target.toCenterPos(), Direction.UP, target, false);
                              mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
                              mc.player.swingHand(Hand.MAIN_HAND);
                              this.openedChests.add(target);
                              this.openTimer.reset();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public BlockPos oh6iqkLVv() {
      BlockPos playerPos = mc.player.getBlockPos();
      BlockPos best = null;
      double bestDist = 36.0;

      for (int x = -6; x <= 6; x++) {
         for (int y = -6; y <= 6; y++) {
            for (int z = -6; z <= 6; z++) {
               BlockPos pos = playerPos.add(x, y, z);
               boolean isTargetBlock = false;
               if (this.mode.is("Warden")) {
                  isTargetBlock = mc.world.getBlockState(pos).getBlock() == Blocks.CHEST || mc.world.getBlockState(pos).getBlock() == Blocks.TRAPPED_CHEST;
               } else if (this.mode.is("Danj")) {
                  isTargetBlock = mc.world.getBlockState(pos).getBlock() == Blocks.BARREL;
               } else {
                  isTargetBlock = mc.world.getBlockState(pos).getBlock() == Blocks.CHEST
                     || mc.world.getBlockState(pos).getBlock() == Blocks.TRAPPED_CHEST
                     || mc.world.getBlockState(pos).getBlock() == Blocks.BARREL;
               }

               if (isTargetBlock) {
                  double dist = pos.toCenterPos().squaredDistanceTo(mc.player.getEntityPos());
                  if (!(dist > 36.0) && !this.openedChests.contains(pos) && !this.b11iUF(pos) && dist < bestDist) {
                     bestDist = dist;
                     best = pos;
                  }
               }
            }
         }
      }

      return best;
   }

   public boolean EwwdalaBmJ(GenericContainerScreen screen) {
      int rows = ((GenericContainerScreenHandler)screen.getScreenHandler()).getRows();
      int containerSize = rows * 9;

      for (int i = 0; i < containerSize; i++) {
         if (((GenericContainerScreenHandler)screen.getScreenHandler()).getSlot(i).hasStack()) {
            return false;
         }
      }

      return true;
   }

   public boolean b11iUF(BlockPos pos) {
      Box box = new Box(pos).expand(0.0, 2.0, 0.0);

      for (ArmorStandEntity stand : mc.world.getEntitiesByClass(ArmorStandEntity.class, box, val -> true)) {
         if (stand.hasCustomName()) {
            String name = stand.getCustomName().getString();
            if (name.matches(".*\\d.*") || name.contains(":")) {
               return true;
            }
         }
      }

      return false;
   }

   public float[] a1qAKb0HuN(BlockPos pos) {
      Vec3d eyesPos = mc.player.getEyePos();
      Vec3d targetPos = pos.toCenterPos();
      double dX = targetPos.x - eyesPos.x;
      double dY = targetPos.y - eyesPos.y;
      double dZ = targetPos.z - eyesPos.z;
      double dist = Math.sqrt(dX * dX + dZ * dZ);
      float yaw = (float)(Math.atan2(dZ, dX) * 180.0 / Math.PI) - 90.0F;
      float pitch = (float)(-(Math.atan2(dY, dist) * 180.0 / Math.PI));
      return new float[]{yaw, pitch};
   }

   public float QfttntFmGB4(float current, float target, float maxStep) {
      float delta = MathHelper.wrapDegrees(target - current);
      if (delta > maxStep) {
         delta = maxStep;
      }

      if (delta < -maxStep) {
         delta = -maxStep;
      }

      return current + delta;
   }

   @Environment(EnvType.CLIENT)
   public static enum EcState {
      IDLE,
      WAITING_EC,
      MOVING_TO_EC,
      CLOSING_EC;
   }
}
