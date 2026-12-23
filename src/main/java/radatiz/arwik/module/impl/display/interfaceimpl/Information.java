package radatiz.arwik.module.impl.display.interfaceimpl;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.impl.display.InterFace;
import radatiz.arwik.theme.ThemeColor;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.ServerUtil;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.RollingText;
import radatiz.arwik.utils.render.font.Font;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class Information implements element {
   public static float S = 1.0F;
   public static float TEXT = 5.5F * S;
   public static float ICON = 4.5F * S;
   public static float H = 16.0F * S;
   public static float RADIUS = 5.0F * S;
   public static float ICON_X = 6.0F * S;
   public static float ICON_Y = 5.7F * S;
   public static float TEXT_X = 14.0F * S;
   public static float TEXT_Y = 4.4F * S;
   public static float BLOCK = 15.0F * S;
   public static float AFTER_SEP = 7.0F * S;
   public static float AFTER_ICON = 9.0F * S;
   public static final String SEPARATOR = " ; ";
   public final RollingText coordX = new RollingText(3.0F);
   public final RollingText coordY = new RollingText(3.0F);
   public final RollingText coordZ = new RollingText(3.0F);
   public final RollingText bpsText = new RollingText(3.0F);
   public final RollingText tpsText = new RollingText(3.0F);

   @Override
   public void onRender(DragSetting dragSetting, InterFace interFace) {
      S = InterFace.getInstance().sizeHud.getValue() * 1.1F;
      TEXT = 5.5F * S;
      ICON = 4.5F * S;
      H = 16.0F * S;
      RADIUS = 5.0F * S;
      ICON_X = 6.0F * S;
      ICON_Y = 5.7F * S;
      TEXT_X = 14.0F * S;
      TEXT_Y = 4.4F * S;
      BLOCK = 15.0F * S;
      AFTER_SEP = 7.0F * S;
      AFTER_ICON = 9.0F * S;
      float x = dragSetting.position.x;
      float y = dragSetting.position.y;
      double dx = mc.player.getX() - mc.player.lastX;
      double dz = mc.player.getZ() - mc.player.lastZ;
      float bps = (float)(Math.sqrt(dx * dx + dz * dz) * 20.0);
      Font fonts = Fonts.sf_regular;
      this.coordX.set(String.valueOf((int)mc.player.getX()));
      this.coordY.set(String.valueOf((int)mc.player.getY()));
      this.coordZ.set(String.valueOf((int)mc.player.getZ()));
      this.bpsText.set(String.format(Locale.US, "%.1f", bps));
      this.tpsText.set(String.format(Locale.US, "%.1f", ServerUtil.TPS));
      float coordsW = this.coordX.width(fonts, TEXT)
         + this.coordY.width(fonts, TEXT)
         + this.coordZ.width(fonts, TEXT)
         + fonts.getWidth("xyz", TEXT)
         + fonts.getWidth(" ; ", TEXT) * 2.0F;
      float bpsW = this.bpsText.width(fonts, TEXT) + fonts.getWidth("bps", TEXT);
      float tpsW = this.tpsText.width(fonts, TEXT) + fonts.getWidth("tps", TEXT);
      float w = BLOCK + coordsW;
      float w2 = 57.0F * S + coordsW + bpsW + tpsW;
      RenderUtil.Render2D.glow(x, y, w2, H - 0.5F, ColorUtil.getColor(0, 0.1F), RADIUS, 8.0F, 1.0F);
      RenderUtil.Blur.blur(x, y, w2, H, 1.0F, RADIUS, ColorUtil.replAlpha(-16777216, InterFace.getInstance().alphaHUD.getValue()));
      Fonts.nightix_2.draw("W", x + ICON_X, y + ICON_Y, ICON, ColorUtil.getClientColor(1));
      float cursor = x + TEXT_X;
      cursor += this.rDzwb2RQ(fonts, this.coordX, "x", cursor, y + TEXT_Y);
      cursor += this.PAWFUIMlAg(fonts, cursor, y + TEXT_Y);
      cursor += this.rDzwb2RQ(fonts, this.coordY, "y", cursor, y + TEXT_Y);
      cursor += this.PAWFUIMlAg(fonts, cursor, y + TEXT_Y);
      cursor += this.rDzwb2RQ(fonts, this.coordZ, "z", cursor, y + TEXT_Y);
      float x2 = x + w + 2.0F * S;
      Fonts.icon.draw("C", x2, y + ICON_Y, ICON, ThemeColor.getSeparatorColor());
      x2 += AFTER_SEP;
      Fonts.nightix_2.draw("H", x2, y + ICON_Y, ICON, ThemeColor.getHudColor());
      x2 += AFTER_ICON;
      this.rDzwb2RQ(fonts, this.bpsText, "bps", x2, y + TEXT_Y);
      float x3 = x + w + 20.0F * S + bpsW;
      Fonts.icon.draw("C", x3, y + ICON_Y, ICON, ThemeColor.getSeparatorColor());
      x3 += AFTER_SEP;
      Fonts.nightix_2.draw("V", x3, y + ICON_Y, ICON, ThemeColor.getHudColor());
      x3 += AFTER_ICON;
      this.rDzwb2RQ(fonts, this.tpsText, "tps", x3, y + TEXT_Y);
      dragSetting.size.set(w2, H);
   }

   public float rDzwb2RQ(Font font, RollingText value, String suffix, float x, float y) {
      value.draw(font, x, y, TEXT, ThemeColor.getTextColor());
      float width = value.width(font, TEXT);
      font.draw(suffix, x + width, y, TEXT, ColorUtil.getColor(220));
      return width + font.getWidth(suffix, TEXT);
   }

   public float PAWFUIMlAg(Font font, float x, float y) {
      font.draw(" ; ", x, y, TEXT, ThemeColor.getDarkTextColor());
      return font.getWidth(" ; ", TEXT);
   }
}
