package radatiz.arwik.theme;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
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
import radatiz.arwik.utils.colors.ColorUtil;

@Environment(EnvType.CLIENT)
public class ThemeManager {
   public static final Path THEME_DIR = Path.of("C:/nightix/client1_21_11/theme");
   public static final Path ACTIVE_FILE = THEME_DIR.resolve(".active");
   public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public static ThemeManager instance;
   public static final int MAX_THEMES = 9;
   public final List<Theme> themes = new ArrayList<>();
   public Theme active;

   public static ThemeManager get() {
      if (instance == null) {
         instance = new ThemeManager();
         instance.load();
      }

      return instance;
   }

   public List<Theme> getThemes() {
      return this.themes;
   }

   public Theme getActive() {
      if (this.active == null) {
         this.active = this.themes.isEmpty() ? new Theme("Default") : this.themes.get(0);
         if (this.themes.isEmpty()) {
            this.themes.add(this.active);
         }
      }

      return this.active;
   }

   public void setActive(Theme theme) {
      if (theme != null) {
         this.active = theme;
         this.Acmr3Ch();
      }
   }

   public boolean canCreate() {
      return this.themes.size() < 9;
   }

   public Theme createTheme(String name) {
      if (!this.canCreate()) {
         return this.getActive();
      } else {
         name = this.tjlY9B(name, null);
         Theme base = this.getActive();
         Theme created = base.copy(name);
         this.themes.add(created);
         this.setActive(created);
         this.saveTheme(created);
         return created;
      }
   }

   public void renameTheme(Theme theme, String newName) {
      if (theme != null && !theme.builtin) {
         newName = newName == null ? "" : newName.trim();
         if (!newName.isEmpty() && !newName.equalsIgnoreCase(theme.name)) {
            try {
               Files.deleteIfExists(THEME_DIR.resolve(theme.name + ".json"));
            } catch (IOException var4) {
            }

            theme.name = this.tjlY9B(newName, theme);
            this.saveTheme(theme);
            if (this.active == theme) {
               this.Acmr3Ch();
            }
         }
      }
   }

   public void deleteTheme(Theme theme) {
      if (theme != null && !theme.builtin && this.themes.size() > 1) {
         this.themes.remove(theme);

         try {
            Files.deleteIfExists(THEME_DIR.resolve(theme.name + ".json"));
         } catch (IOException var3) {
         }

         if (this.active == theme) {
            this.active = this.themes.get(0);
            this.Acmr3Ch();
         }
      }
   }

   public static Theme MlWEHFsXaDe(String name, int visual, int hud) {
      Theme t = new Theme(name);
      t.builtin = true;
      t.colors[0] = visual;
      t.colors[5] = hud;
      t.colors[3] = Theme.rgb(255, 255, 255);
      t.colors[4] = Theme.rgb(177, 177, 177);
      t.colors[1] = Theme.rgb(15, 15, 15);
      t.colors[2] = ColorUtil.getColor(255, 255, 255, 15);
      t.colors[6] = ColorUtil.getColor(255, 255, 255, 15);
      t.colors[7] = ColorUtil.getColor(255, 255, 255, 10);
      t.setSlider(0, 0.9F);
      t.setSlider(1, 4.0F);
      t.setBool(0, true);
      t.setBool(1, false);
      return t;
   }

   public void load() {
      this.themes.clear();
      this.themes.add(MlWEHFsXaDe("Blue", Theme.rgb(124, 143, 246), Theme.rgb(143, 161, 250)));
      this.themes.add(MlWEHFsXaDe("Red", Theme.rgb(246, 124, 126), Theme.rgb(246, 124, 126)));

      try {
         Files.createDirectories(THEME_DIR);

         try (DirectoryStream<Path> stream = Files.newDirectoryStream(THEME_DIR, "*.json")) {
            for (Path path : stream) {
               Theme t = this.RcxnQzdiQhy2(path);
               if (t != null && !this.tsXtQtsSdP(t.name, null)) {
                  this.themes.add(t);
               }
            }
         }
      } catch (IOException var7) {
         var7.printStackTrace();
      }

      String activeName = this.TBRUR6TT7mmr();
      this.active = this.themes.stream().filter(tx -> tx.name.equals(activeName)).findFirst().orElse(this.themes.get(0));
   }

   public void saveTheme(Theme theme) {
      if (theme != null && !theme.builtin) {
         try {
            Files.createDirectories(THEME_DIR);
            JsonObject root = new JsonObject();
            root.addProperty("name", theme.name);

            for (int i = 0; i < 8; i++) {
               root.addProperty(cAKatxc(i), theme.colors[i]);
            }

            for (int i = 0; i < theme.sliders.length; i++) {
               root.addProperty(Utzmwz(i), theme.sliders[i]);
            }

            for (int i = 0; i < theme.booleans.length; i++) {
               root.addProperty(wVMxXBb(i), theme.booleans[i]);
            }

            Path file = THEME_DIR.resolve(theme.name + ".json");

            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file.toFile()), StandardCharsets.UTF_8)) {
               GSON.toJson(root, writer);
            }
         } catch (IOException var9) {
            var9.printStackTrace();
         }
      }
   }

   public void saveActive() {
      this.saveTheme(this.getActive());
   }

   public Theme RcxnQzdiQhy2(Path path) {
      try {
         Theme var13;
         try (Reader reader = new InputStreamReader(new FileInputStream(path.toFile()), StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            String name = root.has("name") ? root.get("name").getAsString() : ERBzqFDAWq4b(path.getFileName().toString());
            Theme t = new Theme(name);

            for (int i = 0; i < 8; i++) {
               String k = cAKatxc(i);
               if (root.has(k)) {
                  t.colors[i] = root.get(k).getAsInt();
               }
            }

            for (int ix = 0; ix < t.sliders.length; ix++) {
               String k = Utzmwz(ix);
               if (root.has(k)) {
                  t.setSlider(ix, root.get(k).getAsFloat());
               }
            }

            for (int ixx = 0; ixx < t.booleans.length; ixx++) {
               String k = wVMxXBb(ixx);
               if (root.has(k)) {
                  t.setBool(ixx, root.get(k).getAsBoolean());
               }
            }

            var13 = t;
         }

         return var13;
      } catch (Exception var10) {
         var10.printStackTrace();
         return null;
      }
   }

   public void Acmr3Ch() {
      try {
         Files.createDirectories(THEME_DIR);
         Files.write(ACTIVE_FILE, this.getActive().name.getBytes(StandardCharsets.UTF_8));
      } catch (IOException var2) {
      }
   }

   public String TBRUR6TT7mmr() {
      try {
         if (Files.exists(ACTIVE_FILE)) {
            return new String(Files.readAllBytes(ACTIVE_FILE), StandardCharsets.UTF_8).trim();
         }
      } catch (IOException var2) {
      }

      return null;
   }

   public String tjlY9B(String base, Theme exclude) {
      if (base == null || base.isBlank()) {
         base = "Theme";
      }

      base = base.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
      if (base.isEmpty()) {
         base = "Theme";
      }

      String name = base;
      int n = 1;

      while (this.tsXtQtsSdP(name, exclude)) {
         name = base + " " + ++n;
      }

      return name;
   }

   public boolean tsXtQtsSdP(String name, Theme exclude) {
      return this.themes.stream().anyMatch(t -> t != exclude && t.name.equalsIgnoreCase(name));
   }

   public static String cAKatxc(int i) {
      return switch (i) {
         case 0 -> "accent";
         case 1 -> "background";
         case 2 -> "outline";
         case 3 -> "text";
         case 4 -> "text2";
         case 5 -> "element";
         case 6 -> "separator";
         case 7 -> "lightbg";
         default -> "c" + i;
      };
   }

   public static String Utzmwz(int i) {
      return switch (i) {
         case 0 -> "opacity";
         case 1 -> "blur";
         default -> "s" + i;
      };
   }

   public static String wVMxXBb(int i) {
      return switch (i) {
         case 0 -> "shadow";
         case 1 -> "distortion";
         default -> "b" + i;
      };
   }

   public static String ERBzqFDAWq4b(String fileName) {
      int dot = fileName.lastIndexOf(46);
      return dot > 0 ? fileName.substring(0, dot) : fileName;
   }
}
