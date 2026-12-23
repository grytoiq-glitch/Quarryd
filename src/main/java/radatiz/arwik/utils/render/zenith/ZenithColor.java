package radatiz.arwik.utils.render.zenith;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import radatiz.arwik.utils.colors.ColorUtil;

@Environment(EnvType.CLIENT)
public final class ZenithColor {
   public static final int DEFAULT_RED = pack(255, 85, 85, 255);

   public static int l1Ill111l1ll1IlllIl11(int color) {
      return color >> 16 & 0xFF;
   }

   public static int l1111l1llIlllllllIllI1I(int color) {
      return color >> 8 & 0xFF;
   }

   public static int I1l1I11I1111l11IIl1II(int color) {
      return color & 0xFF;
   }

   public static int Il11I1III1l(int color) {
      return color >> 24 & 0xFF;
   }

   public static float llIll1lI1llIIIlIII1I(int color) {
      return l1Ill111l1ll1IlllIl11(color) / 255.0F;
   }

   public static float l1II1IIlII1I11lIll1lll(int color) {
      return l1111l1llIlllllllIllI1I(color) / 255.0F;
   }

   public static float I1l1II1IIl111IIlI1ll1l111II(int color) {
      return I1l1I11I1111l11IIl1II(color) / 255.0F;
   }

   public static float lllIlIlI1lI1111l(int color) {
      return Il11I1III1l(color) / 255.0F;
   }

   public static int IIl1IlII1III1IIl1IIl(int color, float alphaScale) {
      return pack(l1Ill111l1ll1IlllIl11(color), l1111l1llIlllllllIllI1I(color), I1l1I11I1111l11IIl1II(color), Math.round(Il11I1III1l(color) * alphaScale));
   }

   public static int pack(int r, int g, int b, int a) {
      return MathHelper.clamp(a, 0, 255) << 24 | MathHelper.clamp(r, 0, 255) << 16 | MathHelper.clamp(g, 0, 255) << 8 | MathHelper.clamp(b, 0, 255);
   }

   public static int clientColor(int index) {
      return ColorUtil.getClientColor1(index);
   }
}
