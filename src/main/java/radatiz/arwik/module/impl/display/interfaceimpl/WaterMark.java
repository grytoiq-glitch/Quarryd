package radatiz.arwik.module.impl.display.interfaceimpl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.Identifier;
import radatiz.arwik.Client;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.impl.display.InterFace;
import radatiz.arwik.theme.ThemeColor;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.RollingText;
import radatiz.arwik.utils.render.font.Font;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class WaterMark implements element {
   public static final Identifier LOGO_N_MASK = Identifier.of("client", "textures/hud/logo_n_mask.png");
   public static final int[] LOGO_PURPLE_COLORS = new int[]{-4160260, -7651841, -8510770, -5745161};
   public static final float[] ZERO_RADII = new float[]{0.0F, 0.0F, 0.0F, 0.0F};
   public static float S = 1.0F;
   public static float TEXT = 5.5F * S;
   public static float ICON = 5.0F * S;
   public static float LOGO = 6.0F * S;
   public static float H = 16.0F * S;
   public static float RADIUS = 5.0F * S;
   public static float ICON_X = 6.0F * S;
   public static float ICON_Y = 5.5F * S;
   public static float TEXT_X = 14.0F * S;
   public static float TEXT_Y = 4.4F * S;
   public static float BLOCK = 15.0F * S;
   public static float AFTER_SEP = 7.0F * S;
   public static float AFTER_ICON = 9.0F * S;
   public final RollingText fpsText = new RollingText(3.0F);
   public final RollingText pingText = new RollingText(3.0F);

   @Override
   public void onRender(DragSetting dragSetting, InterFace interFace) {
      float x = dragSetting.position.x;
      float y = dragSetting.position.y;
      S = InterFace.getInstance().sizeHud.getValue() * 1.1F;
      TEXT = 5.5F * S;
      ICON = 5.0F * S;
      LOGO = 6.0F * S;
      H = 16.0F * S;
      RADIUS = 5.0F * S;
      ICON_X = 6.0F * S;
      ICON_Y = 5.5F * S;
      TEXT_X = 14.0F * S;
      TEXT_Y = 4.4F * S;
      BLOCK = 15.0F * S;
      AFTER_SEP = 7.0F * S;
      AFTER_ICON = 9.0F * S;
      Font fonts = Fonts.sf_medium;
      RenderUtil.Render2D.glow(x, y, H, H - 0.5F, ColorUtil.getColor(0, 0.1F), RADIUS, 8.0F, 1.0F);
      RenderUtil.Blur.blur(x, y, H, H, 1.0F, RADIUS, ColorUtil.replAlpha(-16777216, InterFace.getInstance().alphaHUD.getValue()));
      float logoSz = 10.5F * S;
      Client.get()
         .render2D()
         .getTexturePipeline()
         .drawTexture(
            LOGO_N_MASK, x + (H - logoSz) * 0.5F, y + (H - logoSz) * 0.5F, logoSz, logoSz, 0.0F, 0.0F, 1.0F, 1.0F, LOGO_PURPLE_COLORS, ZERO_RADII, 1.0F
         );
      x += 18.5F * S;
      String user = "Leak";
      int pings = 0;
      if (mc.getNetworkHandler() != null) {
         PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
         if (entry != null) {
            pings = entry.getLatency();
         }
      }

      this.fpsText.set(String.valueOf(mc.getCurrentFps()));
      this.pingText.set(String.valueOf(pings));
      float fpsW = this.fpsText.width(fonts, TEXT) + fonts.getWidth("fps", TEXT);
      float pingW = this.pingText.width(fonts, TEXT) + fonts.getWidth("ms", TEXT);
      float w = BLOCK + fonts.getWidth(user, TEXT);
      float w2 = 57.0F * S + fonts.getWidth(user, TEXT) + fpsW + pingW;
      RenderUtil.Render2D.glow(x, y, w2, H - 0.5F, ColorUtil.getColor(0, 0.1F), RADIUS, 8.0F, 1.0F);
      RenderUtil.Blur.blur(x, y, w2, H, 1.0F, RADIUS, ColorUtil.replAlpha(-16777216, InterFace.getInstance().alphaHUD.getValue()));
      Fonts.nightix_2.draw("N", x + ICON_X, y + ICON_Y, ICON, ColorUtil.getClientColor(1));
      fonts.draw(user, x + TEXT_X, y + TEXT_Y, TEXT, ThemeColor.getTextColor());
      float x2 = x + w + 2.0F * S;
      Fonts.icon.draw("C", x2, y + ICON_Y, ICON, ThemeColor.getSeparatorColor());
      x2 += AFTER_SEP;
      Fonts.nightix_2.draw("C", x2, y + ICON_Y, ICON, ThemeColor.getHudColor());
      x2 += AFTER_ICON;
      this.JaPErGaEoa(fonts, this.fpsText, "fps", x2, y + TEXT_Y);
      float x3 = x + w + 20.0F * S + fpsW;
      Fonts.icon.draw("C", x3, y + ICON_Y, ICON, ThemeColor.getSeparatorColor());
      x3 += AFTER_SEP;
      Fonts.nightix_2.draw("S", x3, y + ICON_Y, ICON, ThemeColor.getHudColor());
      x3 += AFTER_ICON;
      this.JaPErGaEoa(fonts, this.pingText, "ms", x3, y + TEXT_Y);
      dragSetting.size.set(18.5F * S + w2, H);
   }

   public float JaPErGaEoa(Font font, RollingText value, String suffix, float x, float y) {
      value.draw(font, x, y, TEXT, ThemeColor.getTextColor());
      float width = value.width(font, TEXT);
      font.draw(suffix, x + width, y, TEXT, ColorUtil.getColor(200));
      return width + font.getWidth(suffix, TEXT);
   }
}
