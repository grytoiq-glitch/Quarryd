package radatiz.arwik.inventorypreset;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public final class InventoryPreset {
   public static final int INVENTORY_SLOTS = 36;
   public static final int ARMOR_SLOTS = 4;
   public static final int OFFHAND_SLOT = 40;
   public static final int SLOT_COUNT = 41;
   public final String name;
   public final long createdAt;
   public final List<InventoryPreset.Entry> slots;

   public InventoryPreset(String name, long createdAt, List<InventoryPreset.Entry> slots) {
      this.name = name;
      this.createdAt = createdAt;
      ArrayList<InventoryPreset.Entry> normalized = new ArrayList<>(41);

      for (int i = 0; i < 41; i++) {
         InventoryPreset.Entry entry = i < slots.size() ? slots.get(i) : InventoryPreset.Entry.EMPTY;
         normalized.add(entry == null ? InventoryPreset.Entry.EMPTY : entry);
      }

      this.slots = Collections.unmodifiableList(normalized);
   }

   public String name() {
      return this.name;
   }

   public long createdAt() {
      return this.createdAt;
   }

   public List<InventoryPreset.Entry> slots() {
      return this.slots;
   }

   public InventoryPreset.Entry slot(int logicalSlot) {
      return logicalSlot >= 0 && logicalSlot < this.slots.size() ? this.slots.get(logicalSlot) : InventoryPreset.Entry.EMPTY;
   }

   @Environment(EnvType.CLIENT)
   public record Entry(String itemId, int count, String displayName, String potionSignature, String potionData) {
      public static final InventoryPreset.Entry EMPTY = new InventoryPreset.Entry("", 0, "", "", "");
      public static final String LEGACY_NAME_PREFIX = "legacy-name:";

      public Entry(String itemId, int count, String displayName, String potionSignature, String potionData) {
         itemId = itemId == null ? "" : itemId;
         count = Math.max(0, count);
         displayName = displayName == null ? "" : displayName;
         potionSignature = potionSignature == null ? "" : potionSignature;
         potionData = potionData == null ? "" : potionData;
         this.itemId = itemId;
         this.count = count;
         this.displayName = displayName;
         this.potionSignature = potionSignature;
         this.potionData = potionData;
      }

      public static InventoryPreset.Entry fromStack(ItemStack stack) {
         if (stack != null && !stack.isEmpty()) {
            Identifier id = Registries.ITEM.getId(stack.getItem());
            PotionContentsComponent potionContents = (PotionContentsComponent)stack.get(DataComponentTypes.POTION_CONTENTS);
            String signature;
            if (potionContents != null) {
               signature = "potion:" + potionContents;
            } else if (id.getPath().endsWith("bundle")) {
               signature = "bundle:" + stack.getComponents();
            } else {
               signature = "";
            }

            return new InventoryPreset.Entry(id.toString(), stack.getCount(), stack.getName().getString(), signature, zW9cVHmP(potionContents));
         } else {
            return EMPTY;
         }
      }

      public static String zW9cVHmP(PotionContentsComponent contents) {
         return contents == null
            ? ""
            : PotionContentsComponent.CODEC.encodeStart(JsonOps.INSTANCE, contents).result().<String>map(JsonElement::toString).orElse("");
      }

      public static PotionContentsComponent ismYqjaP(String json) {
         if (json != null && !json.isBlank()) {
            try {
               return (PotionContentsComponent)PotionContentsComponent.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).result().orElse(null);
            } catch (Exception var2) {
               return null;
            }
         } else {
            return null;
         }
      }

      public boolean isEmpty() {
         return this.itemId.isBlank() || this.count <= 0;
      }

      public boolean matches(ItemStack stack) {
         if (!this.isEmpty()) {
            return stack != null && !stack.isEmpty() && stack.getCount() >= this.count ? this.sameItem(stack) : false;
         } else {
            return stack == null || stack.isEmpty();
         }
      }

      public boolean sameItem(ItemStack stack) {
         if (!this.isEmpty() && stack != null && !stack.isEmpty()) {
            if (!Registries.ITEM.getId(stack.getItem()).toString().equals(this.itemId)) {
               return false;
            } else if (this.potionSignature.isBlank()) {
               return true;
            } else if (this.potionSignature.startsWith("legacy-name:")) {
               return this.potionSignature.substring("legacy-name:".length()).equals(stack.getName().getString());
            } else if (this.potionSignature.startsWith("bundle:")) {
               return this.potionSignature.equals("bundle:" + stack.getComponents());
            } else {
               Object potionContents = stack.get(DataComponentTypes.POTION_CONTENTS);
               return potionContents == null
                  ? false
                  : this.potionSignature.equals(potionContents.toString()) || this.potionSignature.equals("potion:" + potionContents);
            }
         } else {
            return false;
         }
      }

      public String matchKey() {
         return this.itemId + "\u0000" + this.potionSignature;
      }

      public static boolean canHavePotionContents(String itemId) {
         return itemId.equals("minecraft:potion")
            || itemId.equals("minecraft:splash_potion")
            || itemId.equals("minecraft:lingering_potion")
            || itemId.equals("minecraft:tipped_arrow");
      }

      public ItemStack toStack() {
         if (this.isEmpty()) {
            return ItemStack.EMPTY;
         } else {
            Identifier id = Identifier.tryParse(this.itemId);
            if (id == null) {
               return ItemStack.EMPTY;
            } else {
               ItemStack stack = Registries.ITEM.getOptionalValue(id).map(item -> new ItemStack(item, this.count)).orElse(ItemStack.EMPTY);
               if (stack.isEmpty()) {
                  return stack;
               } else {
                  PotionContentsComponent contents = ismYqjaP(this.potionData);
                  if (contents != null) {
                     stack.set(DataComponentTypes.POTION_CONTENTS, contents);
                  }

                  if (!this.displayName.isBlank() && !this.displayName.equals(stack.getName().getString())) {
                     stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(this.displayName));
                  }

                  return stack;
               }
            }
         }
      }
   }
}
