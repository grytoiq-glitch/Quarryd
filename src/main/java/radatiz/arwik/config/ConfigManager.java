package radatiz.arwik.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.settings.Setting;
import radatiz.arwik.module.api.settings.impl.BindSetting;
import radatiz.arwik.module.api.settings.impl.BlockListSetting;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.BooleanSettingHud;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.ModeSettingHud;
import radatiz.arwik.module.api.settings.impl.MultiBooleanSetting;
import radatiz.arwik.module.api.settings.impl.PixelGridSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.module.api.settings.impl.StringSetting;
import radatiz.arwik.module.impl.utils.UnHook;

@Environment(EnvType.CLIENT)
public class ConfigManager {
   public static final String AUTO_CONFIG = "auto";
   public static final Path CONFIG_DIR = Path.of("C:/nightix/client1_21_11/config");
   public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public int tickTimer = 0;

   public void setup() {
      try {
         Files.createDirectories(CONFIG_DIR);
      } catch (IOException var2) {
         var2.printStackTrace();
      }

      Client.eventHandler().subscribe(this);
   }

   public void init() {
      this.load("auto");
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent event) {
   }

   @EventHandler
   public void onTick(EventTick event) {
      if (++this.tickTimer >= 1200) {
         this.tickTimer = 0;
         if (!UnHook.unhooked) {
            this.save("auto");
         }
      }
   }

   public void autoSave() {
      if (!UnHook.unhooked) {
         this.save("auto");
      }
   }

   public void save(String name) {
      JsonObject root = new JsonObject();
      JsonObject modules = new JsonObject();

      for (Module module : Client.get().moduleManager().values()) {
         JsonObject moduleObj = new JsonObject();
         moduleObj.addProperty("enabled", module.isEnabled());
         moduleObj.addProperty("key", module.getKey());
         JsonObject settings = new JsonObject();

         for (Setting<?> setting : module.getSettings()) {
            this.EyW4CwSFLmTv(settings, setting);
         }

         moduleObj.add("settings", settings);
         modules.add(module.getName(), moduleObj);
      }

      root.add("modules", modules);
      Path file = CONFIG_DIR.resolve(name + ".json");

      try (Writer writer = new OutputStreamWriter(new FileOutputStream(file.toFile()), StandardCharsets.UTF_8)) {
         GSON.toJson(root, writer);
      } catch (IOException var12) {
         var12.printStackTrace();
      }
   }

   public boolean load(String name) {
      Path file = CONFIG_DIR.resolve(name + ".json");
      if (!Files.exists(file)) {
         return false;
      } else {
         try {
            boolean var15;
            try (Reader reader = new InputStreamReader(new FileInputStream(file.toFile()), StandardCharsets.UTF_8)) {
               JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
               JsonObject modules = root.getAsJsonObject("modules");

               for (Module module : Client.get().moduleManager().values()) {
                  if (modules.has(module.getName())) {
                     JsonObject moduleObj = modules.getAsJsonObject(module.getName());
                     if (moduleObj.has("enabled")) {
                        module.setEnabled(moduleObj.get("enabled").getAsBoolean(), false);
                     }

                     if (moduleObj.has("key")) {
                        module.setKey(moduleObj.get("key").getAsInt());
                     }

                     if (moduleObj.has("settings")) {
                        JsonObject settings = moduleObj.getAsJsonObject("settings");

                        for (Setting<?> setting : module.getSettings()) {
                           this.cbqyTaMZp(settings, setting);
                        }
                     }
                  }
               }

               var15 = true;
            }

            return var15;
         } catch (IOException var14) {
            var14.printStackTrace();
            return false;
         }
      }
   }

   public Path getConfigDir() {
      return CONFIG_DIR;
   }

   public List<String> listConfigs() {
      List<String> configs = new ArrayList<>();

      try (DirectoryStream<Path> stream = Files.newDirectoryStream(CONFIG_DIR, "*.json")) {
         for (Path path : stream) {
            String fileName = path.getFileName().toString();
            configs.add(fileName.substring(0, fileName.length() - 5));
         }
      } catch (IOException var8) {
         var8.printStackTrace();
      }

      return configs;
   }

   public void EyW4CwSFLmTv(JsonObject obj, Setting<?> setting) {
      if (setting instanceof DragSetting drag) {
         JsonObject vec = new JsonObject();
         vec.addProperty("x", drag.position.x);
         vec.addProperty("y", drag.position.y);
         obj.add(setting.getName(), vec);
      } else if (setting instanceof MultiBooleanSetting ms) {
         JsonObject msObj = new JsonObject();

         for (BooleanSetting val : ms.getValues()) {
            msObj.addProperty(val.getName().toLowerCase(), val.getValue());
         }

         obj.add(setting.getName(), msObj);
      } else if (setting instanceof BlockListSetting bl) {
         JsonArray arr = new JsonArray();

         for (String id : bl.getIds()) {
            arr.add(id);
         }

         obj.add(setting.getName(), arr);
      } else if (!(setting instanceof PixelGridSetting grid)) {
         Object value = setting.getValue();
         if (value instanceof Boolean b) {
            obj.addProperty(setting.getName(), b);
         } else if (value instanceof Float f) {
            obj.addProperty(setting.getName(), f);
         } else if (value instanceof String s) {
            obj.addProperty(setting.getName(), s);
         } else if (value instanceof Integer i) {
            obj.addProperty(setting.getName(), i);
         }
      } else {
         JsonArray arr = new JsonArray();

         for (String row : grid.toRows()) {
            arr.add(row);
         }

         obj.add(setting.getName(), arr);
      }
   }

   public void cbqyTaMZp(JsonObject obj, Setting<?> setting) {
      if (obj.has(setting.getName())) {
         JsonElement el = obj.get(setting.getName());
         if (setting instanceof DragSetting drag && el.isJsonObject()) {
            JsonObject vec = el.getAsJsonObject();
            drag.position.set(vec.get("x").getAsFloat(), vec.get("y").getAsFloat());
            drag.targetPosition.set(drag.position);
         } else if (setting instanceof MultiBooleanSetting ms && el.isJsonObject()) {
            JsonObject msObj = el.getAsJsonObject();

            for (BooleanSetting val : ms.getValues()) {
               String key = val.getName().toLowerCase();
               if (msObj.has(key)) {
                  val.set(msObj.get(key).getAsBoolean());
               }
            }
         } else if (setting instanceof BlockListSetting bl && el.isJsonArray()) {
            bl.getIds().clear();

            for (JsonElement e : el.getAsJsonArray()) {
               String id = e.getAsString();
               if (!bl.getIds().contains(id)) {
                  bl.getIds().add(id);
               }
            }
         } else if (setting instanceof PixelGridSetting grid && el.isJsonArray()) {
            List<String> rows = new ArrayList<>();

            for (JsonElement ex : el.getAsJsonArray()) {
               rows.add(ex.getAsString());
            }

            grid.fromRows(rows);
         } else if (setting instanceof BooleanSetting bs) {
            bs.set(el.getAsBoolean());
         } else if (setting instanceof BooleanSettingHud bs) {
            bs.set(el.getAsBoolean());
         } else if (setting instanceof SliderSetting ss) {
            ss.set(el.getAsFloat());
         } else if (setting instanceof ModeSetting ms) {
            ms.set(el.getAsString());
         } else if (setting instanceof ModeSettingHud ms) {
            ms.set(el.getAsString());
         } else if (setting instanceof BindSetting bind) {
            bind.set(el.getAsInt());
         } else if (setting instanceof ColorSetting cs) {
            cs.set(el.getAsInt());
         } else if (setting instanceof StringSetting str) {
            str.set(el.getAsString());
         }
      }
   }
}
