package radatiz.arwik.screen.dropdown;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2f;
import radatiz.arwik.utils.render.Draw;

@Environment(EnvType.CLIENT)
public final class Img {
   public static String forIcon(int cp) {
      return switch (cp) {
         case 0 -> "textures/gui/dropdown/category/combat.png";
         case 1 -> "textures/gui/dropdown/category/movement.png";
         case 2 -> "textures/gui/dropdown/category/render.png";
         case 3 -> "textures/gui/dropdown/category/player.png";
         case 4 -> "textures/gui/dropdown/category/util.png";
         case 5 -> "textures/gui/dropdown/category/configs.png";
         default -> null;
         case 8 -> "textures/gui/dropdown/search.png";
      };
   }

   public static boolean draw(Matrix3x2f m, String path, float x, float y, float w, float h, int tintArgb) {
      if (path == null) {
         return false;
      } else {
         int a = tintArgb >>> 24 & 0xFF;
         if (a > 1 && !(w <= 0.0F) && !(h <= 0.0F)) {
            float px = Gfx.tx(m, x, y);
            float py = Gfx.ty(m, x, y);
            float pw = w * Gfx.sx(m);
            float ph = h * Gfx.sy(m);
            Draw.texture(Identifier.of("client", path), px, py, pw, ph, tintArgb);
            return true;
         } else {
            return true;
         }
      }
   }
}
