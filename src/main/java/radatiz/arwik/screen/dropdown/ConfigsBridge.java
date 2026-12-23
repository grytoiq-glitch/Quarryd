package radatiz.arwik.screen.dropdown;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import radatiz.arwik.Client;

@Environment(EnvType.CLIENT)
public final class ConfigsBridge {
   public static final int INFO = 0;
   public static final int OK = 1;
   public static final int ERROR = 2;
   public static String name = "";
   public static String selected = null;
   public static final List<String> LIST = new ArrayList<>();
   public static String statusText = "";
   public static int statusType = 0;

   public static Path f9DEktL() {
      return Client.get().configManager().getConfigDir();
   }

   public static void refresh() {
      LIST.clear();

      try {
         Path d = f9DEktL();
         if (!Files.exists(d)) {
            Files.createDirectories(d);
         }

         for (String cfg : Client.get().configManager().listConfigs()) {
            if (!"auto".equalsIgnoreCase(cfg)) {
               LIST.add(cfg);
            }
         }

         Collections.sort(LIST, String.CASE_INSENSITIVE_ORDER);
      } catch (Exception var4) {
         Ys0TPOjv("Error loading configs", 2);
      }

      if (selected != null && !LIST.contains(selected)) {
         selected = null;
      }
   }

   public static List<String> list() {
      return LIST;
   }

   public static void save() {
      String target = name != null ? name.trim() : "";
      if (target.isEmpty() && selected != null) {
         target = selected;
      }

      if (target.isEmpty()) {
         Ys0TPOjv("Enter config name", 2);
      } else {
         target = target.replaceAll("[^a-zA-Z0-9._-]", "_");
         if (target.isEmpty()) {
            Ys0TPOjv("Invalid name", 2);
         } else {
            Client.get().configManager().save(target);
            selected = target;
            name = "";
            refresh();
            Ys0TPOjv("Saved: " + target, 1);
         }
      }
   }

   public static void loadSelected() {
      if (selected != null && !selected.isEmpty()) {
         boolean ok = Client.get().configManager().load(selected);
         if (ok) {
            Modules.refreshFromTarget();
            Ys0TPOjv("Loaded: " + selected, 1);
         } else {
            Ys0TPOjv("Failed to load: " + selected, 2);
         }
      } else {
         Ys0TPOjv("Select a config", 2);
      }
   }

   public static void deleteSelected() {
      if (selected != null && !selected.isEmpty()) {
         try {
            Path file = f9DEktL().resolve(selected + ".json");
            if (Files.deleteIfExists(file)) {
               Ys0TPOjv("Deleted: " + selected, 1);
               selected = null;
               refresh();
            } else {
               Ys0TPOjv("Not found", 2);
            }
         } catch (IOException var1) {
            Ys0TPOjv("Delete failed", 2);
         }
      } else {
         Ys0TPOjv("Select a config", 2);
      }
   }

   public static void openFolder() {
      try {
         Path d = f9DEktL();
         if (!Files.exists(d)) {
            Files.createDirectories(d);
         }

         Util.getOperatingSystem().open(d.toFile());
         Ys0TPOjv("Opened folder", 0);
      } catch (Exception var1) {
         Ys0TPOjv("Cannot open folder", 2);
      }
   }

   public static String status() {
      return statusText;
   }

   public static int statusKind() {
      return statusType;
   }

   public static void Ys0TPOjv(String text, int kind) {
      statusText = text;
      statusType = kind;
   }
}
