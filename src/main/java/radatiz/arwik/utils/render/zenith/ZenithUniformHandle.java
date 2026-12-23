package radatiz.arwik.utils.render.zenith;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ZenithUniformHandle {
   public final ZenithCustomShader aZq;
   public final String aZr;
   public float[] aZs;

   public ZenithUniformHandle(ZenithCustomShader var1, String var2) {
      this.aZq = var1;
      this.aZr = var2;
   }

   public String name() {
      return this.aZr;
   }

   public float[] dFDoTvhG(int var1) {
      float[] var2 = this.aZs;
      if (var2 == null || var2.length != var1) {
         var2 = new float[var1];
         this.aZs = var2;
         this.aZq.II1Il11l111II11IIl(this.aZr, var2);
      }

      return var2;
   }

   public void Illll1l1l1Il(float var1) {
      this.dFDoTvhG(1)[0] = var1;
      this.aZq.markDirty();
   }

   public void l1I1IlllIlI(float var1, float var2) {
      float[] var3 = this.dFDoTvhG(2);
      var3[0] = var1;
      var3[1] = var2;
      this.aZq.markDirty();
   }

   public void Illlll11I11I1IllI1l1II1I111(float var1, float var2, float var3) {
      float[] var4 = this.dFDoTvhG(3);
      var4[0] = var1;
      var4[1] = var2;
      var4[2] = var3;
      this.aZq.markDirty();
   }

   public void IIlIlll11I1III1IIlIl111111ll(float var1, float var2, float var3, float var4) {
      float[] var5 = this.dFDoTvhG(4);
      var5[0] = var1;
      var5[1] = var2;
      var5[2] = var3;
      var5[3] = var4;
      this.aZq.markDirty();
   }

   public void set(int var1) {
      this.Illll1l1l1Il(var1);
   }

   public void IllIIlIlllIIIIl1lIIl(int var1, int var2) {
      this.l1I1IlllIlI(var1, var2);
   }

   public void IIl1Il1lI1lIl111lIll1lllI11ll(float[] var1) {
      System.arraycopy(var1, 0, this.dFDoTvhG(var1.length), 0, var1.length);
      this.aZq.markDirty();
   }
}
