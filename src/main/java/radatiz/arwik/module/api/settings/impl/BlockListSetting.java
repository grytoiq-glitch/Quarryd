package radatiz.arwik.module.api.settings.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.settings.Setting;

@Environment(EnvType.CLIENT)
public class BlockListSetting extends Setting<List<String>> {
   public String input = "";
   public static List<String> ALL_IDS;
   public static String[] SEARCH_KEYS;
   public static final Map<String, String> DISPLAY = new HashMap<>();
   public static final Map<String, Integer> SWATCH = new HashMap<>();

   public BlockListSetting(Module parent, String name) {
      super(parent, name, new ArrayList<>());
   }

   public List<String> getIds() {
      return this.getValue();
   }

   public boolean addId(String raw) {
      String id = normalize(raw);
      if (id != null && !this.getValue().contains(id)) {
         this.getValue().add(id);
         return true;
      } else {
         return false;
      }
   }

   public boolean addCurrentInput() {
      if (this.addId(this.input)) {
         this.input = "";
         return true;
      } else {
         return false;
      }
   }

   public void remove(String id) {
      this.getValue().remove(id);
   }

   public Set<Block> resolveBlocks() {
      Set<Block> blocks = new HashSet<>();

      for (String id : this.getValue()) {
         Identifier ident = Identifier.tryParse(id);
         if (ident != null) {
            Registries.BLOCK.getOptionalValue(ident).ifPresent(blocks::add);
         }
      }

      return blocks;
   }

   public static String normalize(String raw) {
      if (raw == null) {
         return null;
      } else {
         String s = raw.trim().toLowerCase();
         if (s.isEmpty()) {
            return null;
         } else {
            if (!s.contains(":")) {
               s = "minecraft:" + s;
            }

            Identifier id = Identifier.tryParse(s);
            return id != null && Registries.BLOCK.containsId(id) ? s : null;
         }
      }
   }

   public static String shortName(String id) {
      int i = id.indexOf(58);
      return i >= 0 ? id.substring(i + 1) : id;
   }

   public static void QzS34KP() {
      List<String> ids = new ArrayList<>();

      try {
         for (Identifier id : Registries.BLOCK.getIds()) {
            ids.add(id.toString());
         }
      } catch (Exception var9) {
      }

      ids.sort(String::compareTo);
      String[] keys = new String[ids.size()];

      for (int i = 0; i < ids.size(); i++) {
         String id = ids.get(i);

         String name;
         try {
            name = FqyaRmQIPw4b(id);
         } catch (Exception var8) {
            name = shortName(id);
         }

         int sw;
         try {
            sw = tkjvAzp(id);
         } catch (Exception var7) {
            sw = -11184811;
         }

         DISPLAY.put(id, name);
         SWATCH.put(id, sw);
         keys[i] = (shortName(id) + " " + name + " " + id).toLowerCase();
      }

      SEARCH_KEYS = keys;
      ALL_IDS = ids;
   }

   public static List<String> allIds() {
      if (ALL_IDS == null) {
         QzS34KP();
      }

      return ALL_IDS;
   }

   public static List<String> search(String query) {
      if (ALL_IDS == null) {
         QzS34KP();
      }

      String q = query == null ? "" : query.trim().toLowerCase();
      if (q.isEmpty()) {
         return ALL_IDS;
      } else {
         List<String> out = new ArrayList<>();

         for (int i = 0; i < ALL_IDS.size(); i++) {
            if (SEARCH_KEYS[i].contains(q)) {
               out.add(ALL_IDS.get(i));
            }
         }

         return out;
      }
   }

   public static String displayName(String id) {
      return DISPLAY.computeIfAbsent(id, BlockListSetting::FqyaRmQIPw4b);
   }

   public static int swatchColor(String id) {
      return SWATCH.computeIfAbsent(id, BlockListSetting::tkjvAzp);
   }

   public static String FqyaRmQIPw4b(String id) {
      Identifier ident = Identifier.tryParse(id);
      if (ident != null) {
         Optional<Block> block = Registries.BLOCK.getOptionalValue(ident);
         if (block.isPresent()) {
            return block.get().getName().getString();
         }
      }

      return shortName(id);
   }

   public static int tkjvAzp(String id) {
      Identifier ident = Identifier.tryParse(id);
      if (ident != null) {
         Optional<Block> block = Registries.BLOCK.getOptionalValue(ident);
         if (block.isPresent()) {
            int c = block.get().getDefaultMapColor().color;
            if (c != 0) {
               return 0xFF000000 | c & 16777215;
            }
         }
      }

      return -11184811;
   }

   public BlockListSetting setVisible(Supplier<Boolean> value) {
      return (BlockListSetting)super.setVisible(value);
   }
}
