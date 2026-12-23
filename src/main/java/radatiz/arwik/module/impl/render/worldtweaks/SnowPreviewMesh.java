package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.utils.render.zenith.ZenithParticleBatcher;

@Environment(EnvType.CLIENT)
public final class SnowPreviewMesh {
   public static final float[] baN = new float[]{0.42F, 0.84F, 0.34F};
   public static boolean visible;
   public static final SnowMeshBuffer baO = new SnowMeshBuffer();
   public static int ll1ll1II1I1l1I1II1ll1I1;
   public static int lIl1l1IlIlll1IlIllllll;
   public static int l1lllllIlllIl1I1;

   public static boolean isVisible() {
      return visible && !baO.isEmpty();
   }

   public static boolean isEnabled() {
      return visible;
   }

   public static void l11III1IlII1l1lI111(boolean var0) {
      visible = var0;
   }

   public static SnowMeshBuffer ll1IlllII1llIll1IlIll1I1IIII() {
      return baO;
   }

   public static void l11IllI1I11(int var0, int var1, int var2) {
      ll1ll1II1I1l1I1II1ll1I1 = var0;
      lIl1l1IlIlll1IlIllllll = var1;
      l1lllllIlllIl1I1 = var2;
   }

   public static void II1Il11l111II11IIl(ZenithParticleBatcher var0) {
      if (isVisible()) {
         var0.ll1I1IlIl1ll1lI111I1lIl1I(0.0F);
         float var1 = 0.25F;

         for (int var2 = 0; var2 < baO.ZenithFrustumCapture(); var2++) {
            int var3 = RkmLcJaVFD(baO.ll1lI11I11l1Il1II(var2, 0), baO.I1Il11lI11lIIll1l(var2, 0), baO.ll1l1II1ll1lI1Il(var2, 0));
            int var4 = RkmLcJaVFD(baO.ll1lI11I11l1Il1II(var2, 1), baO.I1Il11lI11lIIll1l(var2, 1), baO.ll1l1II1ll1lI1Il(var2, 1));
            int var5 = RkmLcJaVFD(baO.ll1lI11I11l1Il1II(var2, 2), baO.I1Il11lI11lIIll1l(var2, 2), baO.ll1l1II1ll1lI1Il(var2, 2));
            int var6 = RkmLcJaVFD(baO.ll1lI11I11l1Il1II(var2, 3), baO.I1Il11lI11lIIll1l(var2, 3), baO.ll1l1II1ll1lI1Il(var2, 3));
            var0.II1Il11l111II11IIl(
               baO.I1IlII1l1l1lll(var2, 0) * var1,
               baO.lIllllII11IIIll11I(var2, 0) * var1,
               baO.lIllll1l1II1Il1Il(var2, 0) * var1,
               baO.I1IlII1l1l1lll(var2, 1) * var1,
               baO.lIllllII11IIIll11I(var2, 1) * var1,
               baO.lIllll1l1II1Il1Il(var2, 1) * var1,
               baO.I1IlII1l1l1lll(var2, 2) * var1,
               baO.lIllllII11IIIll11I(var2, 2) * var1,
               baO.lIllll1l1II1Il1Il(var2, 2) * var1,
               baO.I1IlII1l1l1lll(var2, 3) * var1,
               baO.lIllllII11IIIll11I(var2, 3) * var1,
               baO.lIllll1l1II1Il1Il(var2, 3) * var1,
               var3,
               var4,
               var5,
               var6
            );
         }
      }
   }

   public static int RkmLcJaVFD(float var0, float var1, float var2) {
      float var3 = Math.max(0.0F, var0 * baN[0] + var1 * baN[1] + var2 * baN[2]);
      float var4 = 0.42F + 0.58F * var3;
      int var5 = Math.clamp((long)((int)(var4 * 255.0F + 0.5F)), 0, 255);
      return 0xFF000000 | var5 << 16 | var5 << 8 | Math.min(255, var5 + 8);
   }
}
