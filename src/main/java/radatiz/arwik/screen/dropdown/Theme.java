package radatiz.arwik.screen.dropdown;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.utils.colors.ColorUtil;

@Environment(EnvType.CLIENT)
public final class Theme {
   public static boolean glow = true;
   public static boolean blur = true;

   public static int accent1() {
      return ColorUtil.client();
   }

   public static int accent2() {
      int c = ColorUtil.client();
      return ColorUtil.interpolateColor2(c, -1, 0.25F);
   }
}
