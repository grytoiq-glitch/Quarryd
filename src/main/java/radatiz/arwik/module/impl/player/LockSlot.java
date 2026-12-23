package radatiz.arwik.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.utils.math.ServerUtil;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Lock Slot",
   desc = "Блокирует смену слота хотбара и защищает предметы от выброса",
   category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class LockSlot extends Module {
   public final BooleanSetting slot1 = new BooleanSetting(this, "Слот 1", false);
   public final BooleanSetting slot2 = new BooleanSetting(this, "Слот 2", false);
   public final BooleanSetting slot3 = new BooleanSetting(this, "Слот 3", false);
   public final BooleanSetting slot4 = new BooleanSetting(this, "Слот 4", false);
   public final BooleanSetting slot5 = new BooleanSetting(this, "Слот 5", false);
   public final BooleanSetting slot6 = new BooleanSetting(this, "Слот 6", false);
   public final BooleanSetting slot7 = new BooleanSetting(this, "Слот 7", false);
   public final BooleanSetting slot8 = new BooleanSetting(this, "Слот 8", false);
   public final BooleanSetting slot9 = new BooleanSetting(this, "Слот 9", false);
   public final BooleanSetting onlyPvp = new BooleanSetting(this, "Только PvP", true);
   public final BooleanSetting swords = new BooleanSetting(this, "Мечи", false);
   public final BooleanSetting mace = new BooleanSetting(this, "Булава", false);
   public final BooleanSetting shulkers = new BooleanSetting(this, "Шалкеры", false);
   public final BooleanSetting[] slots = new BooleanSetting[]{
      this.slot1, this.slot2, this.slot3, this.slot4, this.slot5, this.slot6, this.slot7, this.slot8, this.slot9
   };

   public static LockSlot get() {
      return Instance.get(LockSlot.class);
   }

   public boolean isSlotLocked(int slot) {
      return slot >= 0 && slot <= 8 ? this.slots[slot].getValue() : false;
   }

   public boolean isDropProtected(ItemStack stack, int inventorySlot) {
      if (!this.isEnabled() || stack == null || stack.isEmpty()) {
         return false;
      } else if (this.onlyPvp.getValue() && !ServerUtil.isPvp()) {
         return false;
      } else if (this.QiYl7BKIKTvO(stack)) {
         return this.shulkers.getValue();
      } else {
         return inventorySlot >= 0 && inventorySlot <= 8
            ? this.swords.getValue() && this.FABpdDXM(stack) || this.mace.getValue() && stack.isOf(Items.MACE)
            : false;
      }
   }

   public boolean QiYl7BKIKTvO(ItemStack stack) {
      return stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock;
   }

   public boolean FABpdDXM(ItemStack stack) {
      return Registries.ITEM.getId(stack.getItem()).getPath().endsWith("_sword");
   }
}
