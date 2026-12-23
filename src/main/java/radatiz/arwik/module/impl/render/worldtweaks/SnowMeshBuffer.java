package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SnowMeshBuffer {
   public float[] IlIII1I1IlIlIIl11lIlI = new float[3072];
   public float[] Illll1Ill1l1I1I1Ill1I = new float[3072];
   public int baV;

   public void clear() {
      this.baV = 0;
   }

   public int ZenithFrustumCapture() {
      return this.baV;
   }

   public boolean isEmpty() {
      return this.baV == 0;
   }

   public void l11lIlIIll1III1(float[] var1, float[] var2) {
      this.OSweNWvQerDW(this.baV + 1);
      System.arraycopy(var1, 0, this.IlIII1I1IlIlIIl11lIlI, this.baV * 12, 12);
      System.arraycopy(var2, 0, this.Illll1Ill1l1I1I1Ill1I, this.baV * 12, 12);
      this.baV++;
   }

   public float I1IlII1l1l1lll(int var1, int var2) {
      return this.IlIII1I1IlIlIIl11lIlI[var1 * 12 + var2 * 3];
   }

   public float lIllllII11IIIll11I(int var1, int var2) {
      return this.IlIII1I1IlIlIIl11lIlI[var1 * 12 + var2 * 3 + 1];
   }

   public float lIllll1l1II1Il1Il(int var1, int var2) {
      return this.IlIII1I1IlIlIIl11lIlI[var1 * 12 + var2 * 3 + 2];
   }

   public float ll1lI11I11l1Il1II(int var1, int var2) {
      return this.Illll1Ill1l1I1I1Ill1I[var1 * 12 + var2 * 3];
   }

   public float I1Il11lI11lIIll1l(int var1, int var2) {
      return this.Illll1Ill1l1I1I1Ill1I[var1 * 12 + var2 * 3 + 1];
   }

   public float ll1l1II1ll1lI1Il(int var1, int var2) {
      return this.Illll1Ill1l1I1I1Ill1I[var1 * 12 + var2 * 3 + 2];
   }

   public long ll1Il1l111lIlI1llI() {
      return this.IlIII1I1IlIlIIl11lIlI.length * 4L + this.Illll1Ill1l1I1I1Ill1I.length * 4L;
   }

   public void OSweNWvQerDW(int var1) {
      if (var1 * 12 > this.IlIII1I1IlIlIIl11lIlI.length) {
         int var2 = Math.max(this.IlIII1I1IlIlIIl11lIlI.length * 2, var1 * 12);
         float[] var3 = new float[var2];
         float[] var4 = new float[var2];
         System.arraycopy(this.IlIII1I1IlIlIIl11lIlI, 0, var3, 0, this.baV * 12);
         System.arraycopy(this.Illll1Ill1l1I1I1Ill1I, 0, var4, 0, this.baV * 12);
         this.IlIII1I1IlIlIIl11lIlI = var3;
         this.Illll1Ill1l1I1I1Ill1I = var4;
      }
   }
}
