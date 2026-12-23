package radatiz.arwik.manager;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.utils.animation.satoshi.Animation;
import radatiz.arwik.utils.animation.satoshi.EaseInOutQuad;

@Environment(EnvType.CLIENT)
public class GuiManager {
   public static final File file = new File("C:/nightix/client1_21_11/config", "theme/theme.json");
   public static Theme selectedTheme = Theme.NIGHT;
   public static Theme preSelectedTheme = Theme.NIGHT;
   public static final Animation themeAnimation = new EaseInOutQuad(300, 1.0);
   public Theme currentTheme = Theme.NIGHT;

   public void init() {
      try {
         File parent = file.getParentFile();
         if (parent != null && !parent.exists()) {
            parent.mkdirs();
         }

         if (!file.exists()) {
            file.createNewFile();
            this.AwnFD27gJR4();
         } else {
            this.EEl5irN();
         }
      } catch (Exception var2) {
         var2.printStackTrace();
      }

      selectedTheme = this.currentTheme;
      preSelectedTheme = this.currentTheme;
   }

   public void setGuiTheme(Theme theme) {
      if (theme != null) {
         preSelectedTheme = selectedTheme != null ? selectedTheme : this.currentTheme;
         selectedTheme = theme;
         themeAnimation.reset();
         this.currentTheme = theme;
         this.AwnFD27gJR4();
      }
   }

   public Theme getCurrentTheme() {
      return this.currentTheme;
   }

   public void AwnFD27gJR4() {
      try (FileWriter writer = new FileWriter(file)) {
         Properties props = new Properties();
         props.setProperty("theme", this.currentTheme.name());
         props.store(writer, "GUI Settings");
      } catch (IOException var6) {
         var6.printStackTrace();
      }
   }

   public void EEl5irN() {
      try (FileReader reader = new FileReader(file)) {
         Properties props = new Properties();
         props.load(reader);
         this.currentTheme = Theme.valueOf(props.getProperty("theme", Theme.NIGHT.name()));
      } catch (IllegalArgumentException | IOException var6) {
         var6.printStackTrace();
      }
   }
}
