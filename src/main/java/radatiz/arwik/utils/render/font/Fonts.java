package radatiz.arwik.utils.render.font;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Fonts {
   public static final Map<String, String> FONT_REGISTRY = new LinkedHashMap<>();
   public static final Font sf_bold = QJRDiw("sf_bold", "sf_bold");
   public static final Font sf_medium = QJRDiw("sf_medium", "sf_medium");
   public static final Font sf_regular = QJRDiw("sf_regular", "sf_regular");
   public static final Font icon = QJRDiw("nightix", "nightix");
   public static final Font category = QJRDiw("category", "category");
   public static final Font gui = QJRDiw("icongui", "icongui");
   public static final Font nightix_2 = QJRDiw("nightix_2", "nightix_2");

   public static Font QJRDiw(String name, String path) {
      FONT_REGISTRY.put(name, path);
      return new Font(name);
   }

   public static Map<String, String> getRegistry() {
      return FONT_REGISTRY;
   }
}
