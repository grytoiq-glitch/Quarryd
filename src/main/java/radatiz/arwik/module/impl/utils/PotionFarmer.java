package radatiz.arwik.module.impl.utils;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.BrewingStandScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.utils.math.ChatUtils;

@ModuleInfo(
   name = "Potion Farmer",
   desc = "Автоматически варит зелье [не роботает временно]",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class PotionFarmer extends Module {
   public final MinecraftClient mc = MinecraftClient.getInstance();
   public final List<BlockPos> orderedChests = new ArrayList<>();
   public BlockPos brewingStandPos = null;
   public int currentStage = 0;
   public final Item[] INGREDIENTS = new Item[]{Items.NETHER_WART, Items.GOLDEN_CARROT, Items.FERMENTED_SPIDER_EYE, Items.REDSTONE};

   @Override
   public void onEnable() {
      super.onEnable();
      this.orderedChests.clear();
      this.brewingStandPos = null;
      this.currentStage = 0;
      this.smw3CKASvKJQ();
   }

   public void smw3CKASvKJQ() {
      if (this.mc.player != null && this.mc.world != null) {
         BlockPos playerPos = this.mc.player.getBlockPos();
         List<BlockPos> foundChests = new ArrayList<>();

         for (int x = -5; x <= 5; x++) {
            for (int y = -5; y <= 5; y++) {
               for (int z = -5; z <= 5; z++) {
                  BlockPos pos = playerPos.add(x, y, z);
                  Block block = this.mc.world.getBlockState(pos).getBlock();
                  if (block == Blocks.CHEST) {
                     foundChests.add(pos);
                  } else if (block == Blocks.BREWING_STAND) {
                     this.brewingStandPos = pos;
                  }
               }
            }
         }

         if (foundChests.size() >= 3) {
            foundChests.sort((b1, b2) -> Integer.compare(b1.getY(), b2.getY()));
            this.orderedChests.addAll(foundChests.subList(0, 3));
         }
      }
   }

   @EventHandler
   public void onUpdate(EventUpdate eventUpdate) {
      if (this.mc.player != null && this.mc.world != null && this.mc.interactionManager != null) {
         this.toggle();
         ChatUtils.addChatMessageDev("[PotionFarmer] Ошибка: Модуль временно не роботает!");
         if (this.mc.player.currentScreenHandler instanceof BrewingStandScreenHandler) {
            this.csop8ixdV((BrewingStandScreenHandler)this.mc.player.currentScreenHandler);
         } else if (this.mc.player.currentScreenHandler instanceof GenericContainerScreenHandler) {
            this.inlxKc((GenericContainerScreenHandler)this.mc.player.currentScreenHandler);
         } else {
            this.cMgdes();
         }
      }
   }

   public void cMgdes() {
      if (!this.aJZNYnw5()) {
         this.qiEvkUaPDS(this.orderedChests.get(1));
      } else if (this.currentStage < 4 && !this.h0Yvle2(this.INGREDIENTS[this.currentStage])) {
         this.qiEvkUaPDS(this.orderedChests.get(0));
      } else if (this.ZdXBMHwsh()) {
         this.qiEvkUaPDS(this.orderedChests.get(2));
      } else {
         this.qiEvkUaPDS(this.brewingStandPos);
      }
   }

   public void csop8ixdV(BrewingStandScreenHandler stand) {
      ItemStack ingredientSlot = stand.getSlot(3).getStack();
      ItemStack fuelSlot = stand.getSlot(4).getStack();
      if (fuelSlot.isEmpty() && this.h0Yvle2(Items.BLAZE_POWDER)) {
         this.QYtcv0Pf(Items.BLAZE_POWDER, stand);
      } else {
         boolean hasBottles = !stand.getSlot(0).getStack().isEmpty() || !stand.getSlot(1).getStack().isEmpty() || !stand.getSlot(2).getStack().isEmpty();
         if (!hasBottles) {
            this.TUwDcnL(stand);
         } else {
            if (ingredientSlot.isEmpty() && this.currentStage < 4) {
               int invSlot = this.oYjn4t4rtT(this.INGREDIENTS[this.currentStage]);
               if (invSlot != -1) {
                  int serverSlot = invSlot + 5;
                  this.mc.interactionManager.clickSlot(stand.syncId, serverSlot, 1, SlotActionType.PICKUP, this.mc.player);
                  this.mc.interactionManager.clickSlot(stand.syncId, 3, 0, SlotActionType.PICKUP, this.mc.player);
                  this.mc.interactionManager.clickSlot(stand.syncId, serverSlot, 0, SlotActionType.PICKUP, this.mc.player);
                  this.currentStage++;
                  if (this.currentStage > 3) {
                     this.currentStage = 0;
                  }
               }
            }

            for (int i = 0; i < 3; i++) {
               ItemStack potion = stand.getSlot(i).getStack();
               if (this.jdLNhHhp2(potion)) {
                  this.mc.interactionManager.clickSlot(stand.syncId, i, 0, SlotActionType.QUICK_MOVE, this.mc.player);
               }
            }
         }
      }
   }

   public void inlxKc(GenericContainerScreenHandler chest) {
      if (this.ZdXBMHwsh()) {
         for (int i = 0; i < chest.slots.size(); i++) {
            ItemStack stack = chest.getSlot(i).getStack();
            if (this.jdLNhHhp2(stack) && i >= chest.getRows() * 9) {
               this.mc.interactionManager.clickSlot(chest.syncId, i, 0, SlotActionType.QUICK_MOVE, this.mc.player);
            }
         }
      } else {
         for (Item ingredient : this.INGREDIENTS) {
            if (!this.h0Yvle2(ingredient)) {
               this.aQMc4l8Wfp(chest, ingredient, 1);
               return;
            }
         }

         if (!this.h0Yvle2(Items.BLAZE_POWDER)) {
            this.aQMc4l8Wfp(chest, Items.BLAZE_POWDER, 2);
         } else {
            if (!this.aJZNYnw5()) {
               this.tQK25iq(chest, 3);
            }
         }
      }
   }

   public boolean jdLNhHhp2(ItemStack stack) {
      if (stack.getItem() != Items.POTION) {
         return false;
      } else {
         PotionContentsComponent potionContents = (PotionContentsComponent)stack.get(DataComponentTypes.POTION_CONTENTS);
         if (potionContents != null && potionContents.potion().isPresent()) {
            RegistryEntry<Potion> entry = (RegistryEntry<Potion>)potionContents.potion().get();
            return entry.equals(Potions.LONG_INVISIBILITY);
         } else {
            return false;
         }
      }
   }

   public boolean ILqJHfABPLb(ItemStack stack) {
      if (stack.getItem() != Items.POTION) {
         return false;
      } else {
         PotionContentsComponent potionContents = (PotionContentsComponent)stack.get(DataComponentTypes.POTION_CONTENTS);
         if (potionContents != null && potionContents.potion().isPresent()) {
            RegistryEntry<Potion> entry = (RegistryEntry<Potion>)potionContents.potion().get();
            return entry.equals(Potions.WATER);
         } else {
            return false;
         }
      }
   }

   public boolean aJZNYnw5() {
      if (this.mc.player == null) {
         return false;
      } else {
         PlayerInventory inv = this.mc.player.getInventory();

         for (int i = 0; i < 36; i++) {
            if (this.ILqJHfABPLb(inv.getStack(i))) {
               return true;
            }
         }

         return false;
      }
   }

   public boolean ZdXBMHwsh() {
      if (this.mc.player == null) {
         return false;
      } else {
         PlayerInventory inv = this.mc.player.getInventory();

         for (int i = 0; i < 36; i++) {
            if (this.jdLNhHhp2(inv.getStack(i))) {
               return true;
            }
         }

         return false;
      }
   }

   public boolean h0Yvle2(Item item) {
      return this.oYjn4t4rtT(item) != -1;
   }

   public int oYjn4t4rtT(Item item) {
      if (this.mc.player == null) {
         return -1;
      } else {
         PlayerInventory inv = this.mc.player.getInventory();

         for (int i = 0; i < 36; i++) {
            if (inv.getStack(i).getItem() == item) {
               return i;
            }
         }

         return -1;
      }
   }

   public void qiEvkUaPDS(BlockPos pos) {
      if (pos != null && this.mc.interactionManager != null && this.mc.player != null) {
         BlockHitResult hitResult = new BlockHitResult(new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5), Direction.UP, pos, false);
         this.mc.interactionManager.interactBlock(this.mc.player, Hand.MAIN_HAND, hitResult);
      }
   }

   public void QYtcv0Pf(Item item, BrewingStandScreenHandler stand) {
      for (int i = 5; i < stand.slots.size(); i++) {
         if (stand.getSlot(i).getStack().getItem() == item) {
            this.mc.interactionManager.clickSlot(stand.syncId, i, 0, SlotActionType.QUICK_MOVE, this.mc.player);
            break;
         }
      }
   }

   public void TUwDcnL(BrewingStandScreenHandler stand) {
      for (int i = 5; i < stand.slots.size(); i++) {
         if (this.ILqJHfABPLb(stand.getSlot(i).getStack())) {
            this.mc.interactionManager.clickSlot(stand.syncId, i, 0, SlotActionType.QUICK_MOVE, this.mc.player);
         }
      }
   }

   public void aQMc4l8Wfp(GenericContainerScreenHandler chest, Item item, int amount) {
      int chestSize = chest.getRows() * 9;
      int taken = 0;

      for (int i = 0; i < chestSize; i++) {
         if (chest.getSlot(i).getStack().getItem() == item) {
            this.mc.interactionManager.clickSlot(chest.syncId, i, 0, SlotActionType.QUICK_MOVE, this.mc.player);
            if (++taken >= amount) {
               break;
            }
         }
      }
   }

   public void tQK25iq(GenericContainerScreenHandler chest, int amount) {
      int chestSize = chest.getRows() * 9;
      int taken = 0;

      for (int i = 0; i < chestSize; i++) {
         if (this.ILqJHfABPLb(chest.getSlot(i).getStack())) {
            this.mc.interactionManager.clickSlot(chest.syncId, i, 0, SlotActionType.QUICK_MOVE, this.mc.player);
            if (++taken >= amount) {
               break;
            }
         }
      }
   }
}
