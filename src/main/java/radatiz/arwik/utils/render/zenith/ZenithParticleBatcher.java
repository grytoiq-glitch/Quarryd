package radatiz.arwik.utils.render.zenith;

import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public final class ZenithParticleBatcher {
   public static final Identifier aGl = Identifier.of("zenith", "visuals/jumpcircle/glowboost.png");
   public static final float aGm = 1.7F;
   public static final boolean aGn = !FabricLoader.getInstance().isModLoaded("sodium");
   public double aGo;
   public double aGp;
   public double aGq;
   public double aGr;
   public double aGs;
   public double aGt;
   public double aGu;
   public double aGv;
   public double aGw;
   public double aGx;
   public double aGy;
   public double aGz;
   public float aGA;
   public boolean aGB;
   public float[] aGC = new float[24576];
   public int[] aGD = new int[4096];
   public int aGE;
   public float[] aGF = new float[12288];
   public int[] aGG = new int[2048];
   public int aGH;
   public float[] aGI = new float[16384];
   public int[] aGJ = new int[4096];
   public int I111IlIll1I1llII1l11;
   public float[] aGK = new float[16384];
   public int[] aGL = new int[4096];
   public int aGM;
   public float[] aGN = new float[12288];
   public int[] aGO = new int[1024];
   public int aGP;
   public float[] aGQ = new float[24576];
   public int[] aGR = new int[8192];
   public int aGS;
   public float[] aGT = new float[12288];
   public int[] aGU = new int[1024];
   public int aGV;
   public float[] aGW = new float[20480];
   public int[] aGX = new int[4096];
   public int aGY;
   public float[] aGZ = new float[49152];
   public float[] aHa = new float[16384];
   public int[] aHb = new int[4096];
   public int[] aHc = new int[4096];
   public int aHd;
   public final Identifier[] aHe = new Identifier[8];
   public int aHf;
   public int aHg;
   public final Vector3f aHh = new Vector3f();
   public final Vector3f aHi = new Vector3f();
   public static final double aHj = Math.toRadians(18.0);
   public static final double aHk = Math.cos(Math.toRadians(1.0));
   public boolean aHl;
   public double aHm;
   public double aHn;

   public void II1Il11l111II11IIl(Camera var1, float var2) {
      Vec3d var3 = var1.getCameraPos();
      this.aGo = var3.x;
      this.aGp = var3.y;
      this.aGq = var3.z;
      this.Kw8XAPb(var1.getPitch(), var1.getYaw());
      this.aGA = Math.max(0.0F, var2);
      this.aGB = false;
      this.aHl = false;
      this.dQBO6ZMgh();
   }

   public void I1II1lIII(float var1, float var2, float var3) {
      this.aGo = 0.0;
      this.aGp = 0.0;
      this.aGq = 0.0;
      this.Kw8XAPb(var1, var2);
      this.aGA = Math.max(0.0F, var3);
      this.aGB = false;
      this.aHl = false;
      this.dQBO6ZMgh();
   }

   public void Kw8XAPb(float var1, float var2) {
      float var3 = var1 * (float) (Math.PI / 180.0);
      float var4 = -var2 * (float) (Math.PI / 180.0);
      float var5 = MathHelper.cos(var3);
      this.aGx = MathHelper.sin(var4) * var5;
      this.aGy = -MathHelper.sin(var3);
      this.aGz = MathHelper.cos(var4) * var5;
      double var6 = -this.aGz;
      double var8 = this.aGx;
      double var10 = Math.sqrt(var6 * var6 + var8 * var8);
      if (var10 < 1.0E-6) {
         var6 = 1.0;
         var8 = 0.0;
         var10 = 1.0;
      }

      this.aGr = var6 / var10;
      this.aGs = 0.0;
      this.aGt = var8 / var10;
      this.aGu = this.aGs * this.aGz - this.aGt * this.aGy;
      this.aGv = this.aGt * this.aGx - this.aGr * this.aGz;
      this.aGw = this.aGr * this.aGy - this.aGs * this.aGx;
   }

   public void dQBO6ZMgh() {
      this.aGE = 0;
      this.aGH = 0;
      this.I111IlIll1I1llII1l11 = 0;
      this.aGM = 0;
      this.aGP = 0;
      this.aGS = 0;
      this.aGV = 0;
      this.aGY = 0;
      this.aHd = 0;
      this.aHf = 0;
      this.aHg = 0;
      Arrays.fill(this.aHe, null);
   }

   public double Il1llIIlll11I111ll1Il11l111() {
      return this.aGr;
   }

   public double Il1IIlIIlII1IIII111Illlll() {
      return this.aGs;
   }

   public double lIIlllII1() {
      return this.aGt;
   }

   public double ll11111lIll111lII1lIlIl() {
      return this.aGu;
   }

   public double II111IIIll1l() {
      return this.aGv;
   }

   public double IlIlI1IlIl11llIIIIlII1III11II() {
      return this.aGw;
   }

   public double I1l11lIlI1lll1lI1l11() {
      return this.aGx;
   }

   public double llI1Ill1l11lIIlIll1lIl11ll() {
      return this.aGy;
   }

   public double I1l1lIl1111() {
      return this.aGz;
   }

   public double l11I1llIlIlllIllI11Ill1() {
      return this.aGo;
   }

   public double Ill1lIII1lI11lI11l1I() {
      return this.aGp;
   }

   public double I1lIlI1llll1I1II1llII1() {
      return this.aGq;
   }

   public float llII11lll11IIII1lIlllI1IlI() {
      return this.aGA;
   }

   public void ll1I1IlIl1ll1lI111I1lIl1I(float var1) {
      this.aGA = Math.max(0.0F, var1);
   }

   public void lIllll1l1II1Il1Il(boolean var1) {
      this.aGB = var1;
   }

   public boolean isEmpty() {
      return this.aGE == 0
         && this.aGH == 0
         && this.I111IlIll1I1llII1l11 == 0
         && this.aGM == 0
         && this.aGP == 0
         && this.aGS == 0
         && this.aGV == 0
         && this.aGY == 0
         && this.aHd == 0;
   }

   public void IlIIIIlllI1lll() {
      this.aHl = false;
      MinecraftClient var1 = MinecraftClient.getInstance();
      Frustum var2 = ZenithFrustumCapture.IIII1l1I11l1Il1IlII();
      ClientPlayerEntity var3 = var1.player;
      if (var2 != null && var3 != null && !(var3.nauseaIntensity > 0.0F) && !(var3.lastNauseaIntensity > 0.0F) && !var3.hasStatusEffect(StatusEffects.NAUSEA)) {
         double var4 = 1.0;
         double var6 = 0.0;
         double var8 = 0.0;
         double var10 = 0.0;

         for (Vector4f var15 : var2.getBoundaryPoints()) {
            double var16 = Math.sqrt(var15.x * var15.x + var15.y * var15.y + var15.z * var15.z);
            if (!(var16 > 1.0E-6) || !Double.isFinite(var16)) {
               return;
            }

            double var18 = var15.x / var16;
            double var20 = var15.y / var16;
            double var22 = var15.z / var16;
            var4 = Math.min(var4, var18 * this.aGx + var20 * this.aGy + var22 * this.aGz);
            var6 += var18;
            var8 += var20;
            var10 += var22;
         }

         double var24 = Math.sqrt(var6 * var6 + var8 * var8 + var10 * var10);
         if (!(var24 < 1.0E-6) && !((var6 * this.aGx + var8 * this.aGy + var10 * this.aGz) / var24 < aHk)) {
            double var25 = Math.acos(Math.clamp(var4, -1.0, 1.0));
            double var28 = ZenithFovTracker.lIIlIlllIII1();
            double var29 = (double)var1.getWindow().getFramebufferWidth() / Math.max(1, var1.getWindow().getFramebufferHeight());
            var25 = Math.max(var25, Math.atan(var28 * Math.sqrt(1.0 + var29 * var29)));
            var25 += aHj;
            if (var25 < 1.5607963267948965) {
               this.aHm = Math.cos(var25);
               this.aHn = Math.sin(var25);
               this.aHl = true;
            }
         }
      }
   }

   public boolean ll1llI11II1I11() {
      return this.aHl;
   }

   public double lIII1lIllllIlI1II1l() {
      return this.aHm;
   }

   public double IllI1I1IIl111() {
      return this.aHn;
   }

   public boolean IlIlll1llI1I11l11l111I1l1(double var1, double var3, double var5, double var7) {
      if (!this.aHl) {
         return false;
      } else {
         double var9 = var1 - this.aGo;
         double var11 = var3 - this.aGp;
         double var13 = var5 - this.aGq;
         double var15 = var9 * this.aGx + var11 * this.aGy + var13 * this.aGz;
         double var17 = var7 + var15 * this.aHn;
         if (var17 < 0.0) {
            return true;
         } else {
            double var19 = var9 * var9 + var11 * var11 + var13 * var13 - var15 * var15;
            return var19 * this.aHm * this.aHm > var17 * var17;
         }
      }
   }

   public void II1Il11l111II11IIl(double var1, double var3, double var5, double var7, double var9, double var11, int var13) {
      if (var13 >>> 24 != 0) {
         float var14 = (float)(var1 - this.aGo);
         float var15 = (float)(var3 - this.aGp);
         float var16 = (float)(var5 - this.aGq);
         float var17 = (float)(var7 - this.aGo);
         float var18 = (float)(var9 - this.aGp);
         float var19 = (float)(var11 - this.aGq);
         if (this.aGA > 0.05F) {
            if ((this.aGH + 1) * 6 > this.aGF.length) {
               this.aGF = Arrays.copyOf(this.aGF, this.aGF.length * 2);
            }

            if (this.aGH >= this.aGG.length) {
               this.aGG = Arrays.copyOf(this.aGG, this.aGG.length * 2);
            }

            int var20 = this.aGH * 6;
            this.aGF[var20] = var14;
            this.aGF[var20 + 1] = var15;
            this.aGF[var20 + 2] = var16;
            this.aGF[var20 + 3] = var17;
            this.aGF[var20 + 4] = var18;
            this.aGF[var20 + 5] = var19;
            this.aGG[this.aGH++] = ZenithColor.IIl1IlII1III1IIl1IIl(var13, 0.2F + 0.1F * this.aGA);
         }

         if ((this.aGE + 1) * 6 > this.aGC.length) {
            this.aGC = Arrays.copyOf(this.aGC, this.aGC.length * 2);
         }

         if (this.aGE >= this.aGD.length) {
            this.aGD = Arrays.copyOf(this.aGD, this.aGD.length * 2);
         }

         int var21 = this.aGE * 6;
         this.aGC[var21] = var14;
         this.aGC[var21 + 1] = var15;
         this.aGC[var21 + 2] = var16;
         this.aGC[var21 + 3] = var17;
         this.aGC[var21 + 4] = var18;
         this.aGC[var21 + 5] = var19;
         this.aGD[this.aGE++] = var13;
      }
   }

   public void II1Il11l111II11IIl(
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      double var19,
      double var21,
      double var23,
      int var25
   ) {
      if (var25 >>> 24 != 0) {
         if ((this.aGP + 1) * 12 > this.aGN.length) {
            this.aGN = Arrays.copyOf(this.aGN, this.aGN.length * 2);
         }

         if (this.aGP >= this.aGO.length) {
            this.aGO = Arrays.copyOf(this.aGO, this.aGO.length * 2);
         }

         this.aGP = this.x2viDQ2v(this.aGN, this.aGO, this.aGP, var1, var3, var5, var7, var9, var11, var13, var15, var17, var19, var21, var23, var25);
      }
   }

   public void l1I1IlllIlI(
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      double var19,
      double var21,
      double var23,
      int var25
   ) {
      if (var25 >>> 24 != 0) {
         if ((this.aGV + 1) * 12 > this.aGT.length) {
            this.aGT = Arrays.copyOf(this.aGT, this.aGT.length * 2);
         }

         if (this.aGV >= this.aGU.length) {
            this.aGU = Arrays.copyOf(this.aGU, this.aGU.length * 2);
         }

         this.aGV = this.x2viDQ2v(this.aGT, this.aGU, this.aGV, var1, var3, var5, var7, var9, var11, var13, var15, var17, var19, var21, var23, var25);
      }
   }

   public void II1Il11l111II11IIl(
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      double var19,
      double var21,
      double var23,
      int var25,
      int var26,
      int var27,
      int var28
   ) {
      if ((var25 | var26 | var27 | var28) >>> 24 != 0) {
         if ((this.aGS + 1) * 12 > this.aGQ.length) {
            this.aGQ = Arrays.copyOf(this.aGQ, this.aGQ.length * 2);
         }

         if ((this.aGS + 1) * 4 > this.aGR.length) {
            this.aGR = Arrays.copyOf(this.aGR, this.aGR.length * 2);
         }

         int var29 = this.aGS * 12;
         this.aGQ[var29] = (float)(var1 - this.aGo);
         this.aGQ[var29 + 1] = (float)(var3 - this.aGp);
         this.aGQ[var29 + 2] = (float)(var5 - this.aGq);
         this.aGQ[var29 + 3] = (float)(var7 - this.aGo);
         this.aGQ[var29 + 4] = (float)(var9 - this.aGp);
         this.aGQ[var29 + 5] = (float)(var11 - this.aGq);
         this.aGQ[var29 + 6] = (float)(var13 - this.aGo);
         this.aGQ[var29 + 7] = (float)(var15 - this.aGp);
         this.aGQ[var29 + 8] = (float)(var17 - this.aGq);
         this.aGQ[var29 + 9] = (float)(var19 - this.aGo);
         this.aGQ[var29 + 10] = (float)(var21 - this.aGp);
         this.aGQ[var29 + 11] = (float)(var23 - this.aGq);
         int var30 = this.aGS * 4;
         this.aGR[var30] = var25;
         this.aGR[var30 + 1] = var26;
         this.aGR[var30 + 2] = var27;
         this.aGR[var30 + 3] = var28;
         this.aGS++;
      }
   }

   public int x2viDQ2v(
      float[] var1,
      int[] var2,
      int var3,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      double var16,
      double var18,
      double var20,
      double var22,
      double var24,
      double var26,
      int var28
   ) {
      int var29 = var3 * 12;
      var1[var29] = (float)(var4 - this.aGo);
      var1[var29 + 1] = (float)(var6 - this.aGp);
      var1[var29 + 2] = (float)(var8 - this.aGq);
      var1[var29 + 3] = (float)(var10 - this.aGo);
      var1[var29 + 4] = (float)(var12 - this.aGp);
      var1[var29 + 5] = (float)(var14 - this.aGq);
      var1[var29 + 6] = (float)(var16 - this.aGo);
      var1[var29 + 7] = (float)(var18 - this.aGp);
      var1[var29 + 8] = (float)(var20 - this.aGq);
      var1[var29 + 9] = (float)(var22 - this.aGo);
      var1[var29 + 10] = (float)(var24 - this.aGp);
      var1[var29 + 11] = (float)(var26 - this.aGq);
      var2[var3] = var28;
      return var3 + 1;
   }

   public void II1Il11l111II11IIl(double var1, double var3, double var5, double var7, int var9, long var10, float var12, int var13, boolean var14) {
      if (var13 >>> 24 != 0 && !(var7 <= 5.0E-4)) {
         int var15 = Math.max(5, var9);
         double var16 = 0.0;
         double var18 = 0.0;

         for (int var20 = 0; var20 <= var15; var20++) {
            int var21 = var20 % var15;
            double var22 = var21 * (Math.PI * 2) / var15;
            double var24 = 1.0 - var12 * 0.5 + var12 * II1Il11l111II11IIl(var10, var21, 11);
            double var26 = var1 + Math.cos(var22) * var7 * var24;
            double var28 = var5 + Math.sin(var22) * var7 * var24;
            if (var20 > 0) {
               if (var14) {
                  this.l1I1IlllIlI(var1, var3, var5, var16, var3, var18, var26, var3, var28, var1, var3, var5, var13);
               } else {
                  this.II1Il11l111II11IIl(var1, var3, var5, var16, var3, var18, var26, var3, var28, var1, var3, var5, var13);
               }
            }

            var16 = var26;
            var18 = var28;
         }
      }
   }

   public void II1Il11l111II11IIl(double var1, double var3, double var5, double var7, double var9, int var11, int var12, boolean var13) {
      if (var12 >>> 24 != 0 && !(var7 <= 5.0E-4)) {
         int var14 = Math.max(6, var11);
         double var15 = Math.max(0.0, var7 - var9 * 0.5);
         double var17 = var7 + var9 * 0.5;
         double var19 = 1.0;
         double var21 = 0.0;

         for (int var23 = 1; var23 <= var14; var23++) {
            double var24 = var23 * (Math.PI * 2) / var14;
            double var26 = Math.cos(var24);
            double var28 = Math.sin(var24);
            if (var13) {
               this.l1I1IlllIlI(
                  var1 + var19 * var15,
                  var3,
                  var5 + var21 * var15,
                  var1 + var26 * var15,
                  var3,
                  var5 + var28 * var15,
                  var1 + var26 * var17,
                  var3,
                  var5 + var28 * var17,
                  var1 + var19 * var17,
                  var3,
                  var5 + var21 * var17,
                  var12
               );
            } else {
               this.II1Il11l111II11IIl(
                  var1 + var19 * var15,
                  var3,
                  var5 + var21 * var15,
                  var1 + var26 * var15,
                  var3,
                  var5 + var28 * var15,
                  var1 + var26 * var17,
                  var3,
                  var5 + var28 * var17,
                  var1 + var19 * var17,
                  var3,
                  var5 + var21 * var17,
                  var12
               );
            }

            var19 = var26;
            var21 = var28;
         }
      }
   }

   public void II1Il11l111II11IIl(double var1, double var3, double var5, float var7, float var8, int var9) {
      if (var9 >>> 24 != 0 && !(var7 <= 0.0F)) {
         if ((this.aGY + 1) * 5 > this.aGW.length) {
            this.aGW = Arrays.copyOf(this.aGW, this.aGW.length * 2);
         }

         if (this.aGY >= this.aGX.length) {
            this.aGX = Arrays.copyOf(this.aGX, this.aGX.length * 2);
         }

         int var10 = this.aGY * 5;
         this.aGW[var10] = (float)(var1 - this.aGo);
         this.aGW[var10 + 1] = (float)(var3 - this.aGp);
         this.aGW[var10 + 2] = (float)(var5 - this.aGq);
         this.aGW[var10 + 3] = var7;
         this.aGW[var10 + 4] = var8;
         this.aGX[this.aGY++] = var9;
      }
   }

   public void l11lIlIIll1III1(Identifier var1) {
      for (int var2 = 0; var2 < this.aHf; var2++) {
         if (this.aHe[var2] == var1) {
            this.aHg = var2;
            return;
         }
      }

      if (this.aHf == this.aHe.length) {
         this.aHg = this.aHf - 1;
         this.aHe[this.aHg] = var1;
      } else {
         this.aHe[this.aHf] = var1;
         this.aHg = this.aHf++;
      }
   }

   public void II1Il11l111II11IIl(
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      double var19,
      double var21,
      double var23,
      float var25,
      float var26,
      float var27,
      float var28,
      int var29
   ) {
      if (var29 >>> 24 != 0) {
         this.xnKyuYPc();
         int var30 = this.aHd * 12;
         this.aGZ[var30] = (float)(var1 - this.aGo);
         this.aGZ[var30 + 1] = (float)(var3 - this.aGp);
         this.aGZ[var30 + 2] = (float)(var5 - this.aGq);
         this.aGZ[var30 + 3] = (float)(var7 - this.aGo);
         this.aGZ[var30 + 4] = (float)(var9 - this.aGp);
         this.aGZ[var30 + 5] = (float)(var11 - this.aGq);
         this.aGZ[var30 + 6] = (float)(var13 - this.aGo);
         this.aGZ[var30 + 7] = (float)(var15 - this.aGp);
         this.aGZ[var30 + 8] = (float)(var17 - this.aGq);
         this.aGZ[var30 + 9] = (float)(var19 - this.aGo);
         this.aGZ[var30 + 10] = (float)(var21 - this.aGp);
         this.aGZ[var30 + 11] = (float)(var23 - this.aGq);
         this.JGtdrZG(var25, var26, var27, var28, var29);
      }
   }

   public void II1Il11l111II11IIl(
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      float var15,
      float var16,
      float var17,
      float var18,
      int var19
   ) {
      double var20 = var7 * var13;
      double var22 = var9 * var13;
      double var24 = -var9 * var11;
      double var26 = var7 * var11;
      this.II1Il11l111II11IIl(
         var1 - var24 + var20,
         var3,
         var5 - var26 + var22,
         var1 + var24 + var20,
         var3,
         var5 + var26 + var22,
         var1 + var24 - var20,
         var3,
         var5 + var26 - var22,
         var1 - var24 - var20,
         var3,
         var5 - var26 - var22,
         var15,
         var16,
         var17,
         var18,
         var19
      );
   }

   public void xnKyuYPc() {
      if ((this.aHd + 1) * 12 > this.aGZ.length) {
         this.aGZ = Arrays.copyOf(this.aGZ, this.aGZ.length * 2);
         this.aHa = Arrays.copyOf(this.aHa, this.aHa.length * 2);
         this.aHb = Arrays.copyOf(this.aHb, this.aHb.length * 2);
         this.aHc = Arrays.copyOf(this.aHc, this.aHc.length * 2);
      }
   }

   public void JGtdrZG(float var1, float var2, float var3, float var4, int var5) {
      int var6 = this.aHd * 4;
      this.aHa[var6] = var1;
      this.aHa[var6 + 1] = var2;
      this.aHa[var6 + 2] = var3;
      this.aHa[var6 + 3] = var4;
      this.aHc[this.aHd] = this.aHg;
      this.aHb[this.aHd++] = var5;
   }

   public void II1Il11l111II11IIl(
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      float var13,
      float var14,
      float var15,
      float var16,
      float var17,
      float var18,
      int var19
   ) {
      if (var19 >>> 24 != 0 && !(var13 <= 0.0F) && !(var14 <= 0.0F)) {
         double var20 = Math.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
         if (!(var20 < 1.0E-6)) {
            double var22 = var7 / var20 * var13;
            double var24 = var9 / var20 * var13;
            double var26 = var11 / var20 * var13;
            double var28 = var9 / var20 * this.aGz - var11 / var20 * this.aGy;
            double var30 = var11 / var20 * this.aGx - var7 / var20 * this.aGz;
            double var32 = var7 / var20 * this.aGy - var9 / var20 * this.aGx;
            double var34 = Math.sqrt(var28 * var28 + var30 * var30 + var32 * var32);
            if (!(var34 < 1.0E-4)) {
               double var36 = var28 / var34 * var14;
               double var38 = var30 / var34 * var14;
               double var40 = var32 / var34 * var14;
               this.xnKyuYPc();
               int var42 = this.aHd * 12;
               float var43 = (float)(var1 - this.aGo);
               float var44 = (float)(var3 - this.aGp);
               float var45 = (float)(var5 - this.aGq);
               this.aGZ[var42] = (float)(var43 - var36 + var22);
               this.aGZ[var42 + 1] = (float)(var44 - var38 + var24);
               this.aGZ[var42 + 2] = (float)(var45 - var40 + var26);
               this.aGZ[var42 + 3] = (float)(var43 + var36 + var22);
               this.aGZ[var42 + 4] = (float)(var44 + var38 + var24);
               this.aGZ[var42 + 5] = (float)(var45 + var40 + var26);
               this.aGZ[var42 + 6] = (float)(var43 + var36 - var22);
               this.aGZ[var42 + 7] = (float)(var44 + var38 - var24);
               this.aGZ[var42 + 8] = (float)(var45 + var40 - var26);
               this.aGZ[var42 + 9] = (float)(var43 - var36 - var22);
               this.aGZ[var42 + 10] = (float)(var44 - var38 - var24);
               this.aGZ[var42 + 11] = (float)(var45 - var40 - var26);
               this.JGtdrZG(var15, var16, var17, var18, var19);
            }
         }
      }
   }

   public void II1Il11l111II11IIl(double var1, double var3, double var5, float var7, int var8, float var9) {
      if (!(this.aGA <= 0.02F) && !(var7 < 0.001F)) {
         float var10 = var9 * Math.min(1.5F, this.aGA);
         if (!(var10 < 0.01F)) {
            this.RMv9oqz(var1, var3, var5, var7 * 2.1F, ZenithColor.IIl1IlII1III1IIl1IIl(var8, Math.min(1.0F, var10 * 0.22F)));
            this.RMv9oqz(var1, var3, var5, var7, ZenithColor.IIl1IlII1III1IIl1IIl(var8, Math.min(1.0F, var10 * 0.55F)));
         }
      }
   }

   public void l1I1IlllIlI(double var1, double var3, double var5, float var7, int var8, float var9) {
      if (!(var7 < 0.001F) && !(var9 < 0.002F)) {
         int var10 = ZenithColor.IIl1IlII1III1IIl1IIl(var8, Math.min(1.0F, var9));
         if (var10 >>> 24 != 0) {
            if ((this.aGM + 1) * 4 > this.aGK.length) {
               this.aGK = Arrays.copyOf(this.aGK, this.aGK.length * 2);
            }

            if (this.aGM >= this.aGL.length) {
               this.aGL = Arrays.copyOf(this.aGL, this.aGL.length * 2);
            }

            int var11 = this.aGM * 4;
            this.aGK[var11] = (float)(var1 - this.aGo);
            this.aGK[var11 + 1] = (float)(var3 - this.aGp);
            this.aGK[var11 + 2] = (float)(var5 - this.aGq);
            this.aGK[var11 + 3] = var7;
            this.aGL[this.aGM++] = var10;
         }
      }
   }

   public void RMv9oqz(double var1, double var3, double var5, float var7, int var8) {
      if (var8 >>> 24 != 0) {
         if ((this.I111IlIll1I1llII1l11 + 1) * 4 > this.aGI.length) {
            this.aGI = Arrays.copyOf(this.aGI, this.aGI.length * 2);
         }

         if (this.I111IlIll1I1llII1l11 >= this.aGJ.length) {
            this.aGJ = Arrays.copyOf(this.aGJ, this.aGJ.length * 2);
         }

         int var9 = this.I111IlIll1I1llII1l11 * 4;
         this.aGI[var9] = (float)(var1 - this.aGo);
         this.aGI[var9 + 1] = (float)(var3 - this.aGp);
         this.aGI[var9 + 2] = (float)(var5 - this.aGq);
         this.aGI[var9 + 3] = var7;
         this.aGJ[this.I111IlIll1I1llII1l11++] = var8;
      }
   }

   public void l1lll11l1l(MatrixStack var1) {
      if (!this.isEmpty()) {
         Entry var2 = var1.peek();
         boolean var3 = this.aGB;
         ZenithImmediateDraw.flush();
         GL11.glDepthRange(0.0, var3 ? 0.01 : 1.0);

         try {
            this.SboAw4(var2);
            this.dM1Qjqf(var2);
            this.bPbc7y(var2);
            this.TuQFcmSiiipg(var2);
            this.sPobvjk(var2);
            this.RJ4W7rwyXXFV(var2);
            this.FuugzW(var2);
         } finally {
            if (var3) {
               ZenithImmediateDraw.flush();
            }

            GL11.glDepthRange(0.0, 1.0);
            this.dQBO6ZMgh();
            ZenithRenderState.llIl11l1111lI11IlIl();
         }
      }
   }

   public void SboAw4(Entry var1) {
      if (this.aGP != 0 || this.aGS != 0) {
         ZenithRenderState.I1lll11lI1ll1IIllIIl1111();
         ZenithRenderState.I1lIIllI1l11I1();
         ZenithRenderState.lII1lI1Il1l11II1III1Il1I();
         ZenithRenderState.l1IIllII1ll();
         ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(false);
         ZenithRenderState.setShader("core/position_color");
         if (this.aGP > 0) {
            this.amskYMSmu(var1, this.aGN, this.aGO, this.aGP);
         }

         if (this.aGS > 0) {
            ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(true);
            this.k7ThREbI(var1);
            ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(false);
         }

         ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(true);
         ZenithRenderState.ll1II1IlII1();
         ZenithRenderState.l11I11II1lIl1IIllI1I1l111();
      }
   }

   public void k7ThREbI(Entry var1) {
      BufferBuilder var2 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      Matrix4f var3 = var1.getPositionMatrix();
      if (aGn) {
         float m00 = var3.m00();
         float m01 = var3.m01();
         float m02 = var3.m02();
         float m10 = var3.m10();
         float m11 = var3.m11();
         float m12 = var3.m12();
         float m20 = var3.m20();
         float m21 = var3.m21();
         float m22 = var3.m22();
         float m30 = var3.m30();
         float m31 = var3.m31();
         float m32 = var3.m32();

         for (int var4 = 0; var4 < this.aGS; var4++) {
            int var5 = var4 * 12;
            int var6 = var4 * 4;
            f2PWTtlSHotQ(var2, m00, m01, m02, m10, m11, m12, m20, m21, m22, m30, m31, m32, this.aGQ[var5], this.aGQ[var5 + 1], this.aGQ[var5 + 2])
               .color(this.aGR[var6]);
            f2PWTtlSHotQ(var2, m00, m01, m02, m10, m11, m12, m20, m21, m22, m30, m31, m32, this.aGQ[var5 + 3], this.aGQ[var5 + 4], this.aGQ[var5 + 5])
               .color(this.aGR[var6 + 1]);
            f2PWTtlSHotQ(var2, m00, m01, m02, m10, m11, m12, m20, m21, m22, m30, m31, m32, this.aGQ[var5 + 6], this.aGQ[var5 + 7], this.aGQ[var5 + 8])
               .color(this.aGR[var6 + 2]);
            f2PWTtlSHotQ(var2, m00, m01, m02, m10, m11, m12, m20, m21, m22, m30, m31, m32, this.aGQ[var5 + 9], this.aGQ[var5 + 10], this.aGQ[var5 + 11])
               .color(this.aGR[var6 + 3]);
         }
      } else {
         for (int var4 = 0; var4 < this.aGS; var4++) {
            int var5 = var4 * 12;
            int var6 = var4 * 4;
            var2.vertex(var3, this.aGQ[var5], this.aGQ[var5 + 1], this.aGQ[var5 + 2]).color(this.aGR[var6]);
            var2.vertex(var3, this.aGQ[var5 + 3], this.aGQ[var5 + 4], this.aGQ[var5 + 5]).color(this.aGR[var6 + 1]);
            var2.vertex(var3, this.aGQ[var5 + 6], this.aGQ[var5 + 7], this.aGQ[var5 + 8]).color(this.aGR[var6 + 2]);
            var2.vertex(var3, this.aGQ[var5 + 9], this.aGQ[var5 + 10], this.aGQ[var5 + 11]).color(this.aGR[var6 + 3]);
         }
      }

      BuiltBuffer var7 = var2.endNullable();
      if (var7 != null) {
         ZenithImmediateDraw.II1Il11l111II11IIl(var7);
      }
   }

   public void dM1Qjqf(Entry var1) {
      if (this.aGV != 0) {
         ZenithRenderState.I1lll11lI1ll1IIllIIl1111();
         ZenithRenderState.II1Il11l111II11IIl(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE);
         ZenithRenderState.lII1lI1Il1l11II1III1Il1I();
         ZenithRenderState.l1IIllII1ll();
         ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(false);
         ZenithRenderState.setShader("core/position_color");
         this.amskYMSmu(var1, this.aGT, this.aGU, this.aGV);
         ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(true);
         ZenithRenderState.ll1II1IlII1();
         ZenithRenderState.l11I11II1lIl1IIllI1I1l111();
         ZenithRenderState.I1lIIllI1l11I1();
      }
   }

   public void amskYMSmu(Entry var1, float[] var2, int[] var3, int var4) {
      BufferBuilder var5 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      Matrix4f var6 = var1.getPositionMatrix();

      for (int var7 = 0; var7 < var4; var7++) {
         int var8 = var7 * 12;
         int var9 = var3[var7];
         this.KHMEkS(var5, var6, var2[var8], var2[var8 + 1], var2[var8 + 2]).color(var9);
         this.KHMEkS(var5, var6, var2[var8 + 3], var2[var8 + 4], var2[var8 + 5]).color(var9);
         this.KHMEkS(var5, var6, var2[var8 + 6], var2[var8 + 7], var2[var8 + 8]).color(var9);
         this.KHMEkS(var5, var6, var2[var8 + 9], var2[var8 + 10], var2[var8 + 11]).color(var9);
      }

      BuiltBuffer var10 = var5.endNullable();
      if (var10 != null) {
         ZenithImmediateDraw.II1Il11l111II11IIl(var10);
      }
   }

   public void bPbc7y(Entry var1) {
      if (this.aHd != 0) {
         ZenithRenderState.I1lll11lI1ll1IIllIIl1111();
         ZenithRenderState.I1lIIllI1l11I1();
         ZenithRenderState.lII1lI1Il1l11II1III1Il1I();
         ZenithRenderState.l1IIllII1ll();
         ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(false);
         int var2 = 0;

         while (var2 < this.aHd) {
            int var3 = this.aHc[var2];
            int var4 = var2 + 1;

            while (var4 < this.aHd && this.aHc[var4] == var3) {
               var4++;
            }

            this.uA5CQFx2(var1, var2, var4, this.aHe[var3]);
            var2 = var4;
         }

         ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(true);
         ZenithRenderState.ll1II1IlII1();
         ZenithRenderState.l11I11II1lIl1IIllI1I1l111();
      }
   }

   public void uA5CQFx2(Entry var1, int var2, int var3, Identifier var4) {
      boolean var5 = var4 != null;
      if (var5) {
         ZenithRenderState.setShader("core/position_tex_color");
         ZenithRenderState.II1Il11l111II11IIl(0, var4);
      } else {
         ZenithRenderState.setShader("core/position_color");
      }

      BufferBuilder var6 = Tessellator.getInstance().begin(DrawMode.QUADS, var5 ? VertexFormats.POSITION_TEXTURE_COLOR : VertexFormats.POSITION_COLOR);
      Matrix4f var7 = var1.getPositionMatrix();
      if (aGn) {
         float m00 = var7.m00();
         float m01 = var7.m01();
         float m02 = var7.m02();
         float m10 = var7.m10();
         float m11 = var7.m11();
         float m12 = var7.m12();
         float m20 = var7.m20();
         float m21 = var7.m21();
         float m22 = var7.m22();
         float m30 = var7.m30();
         float m31 = var7.m31();
         float m32 = var7.m32();

         for (int var8 = var2; var8 < var3; var8++) {
            int var9 = var8 * 12;
            int var10 = this.aHb[var8];
            if (var5) {
               int var11 = var8 * 4;
               float var12 = this.aHa[var11];
               float var13 = this.aHa[var11 + 1];
               float var14 = this.aHa[var11 + 2];
               float var15 = this.aHa[var11 + 3];
               f2PWTtlSHotQ(var6, m00, m01, m02, m10, m11, m12, m20, m21, m22, m30, m31, m32, this.aGZ[var9], this.aGZ[var9 + 1], this.aGZ[var9 + 2])
                  .texture(var12, var13)
                  .color(var10);
               f2PWTtlSHotQ(var6, m00, m01, m02, m10, m11, m12, m20, m21, m22, m30, m31, m32, this.aGZ[var9 + 3], this.aGZ[var9 + 4], this.aGZ[var9 + 5])
                  .texture(var14, var13)
                  .color(var10);
               f2PWTtlSHotQ(var6, m00, m01, m02, m10, m11, m12, m20, m21, m22, m30, m31, m32, this.aGZ[var9 + 6], this.aGZ[var9 + 7], this.aGZ[var9 + 8])
                  .texture(var14, var15)
                  .color(var10);
               f2PWTtlSHotQ(var6, m00, m01, m02, m10, m11, m12, m20, m21, m22, m30, m31, m32, this.aGZ[var9 + 9], this.aGZ[var9 + 10], this.aGZ[var9 + 11])
                  .texture(var12, var15)
                  .color(var10);
            } else {
               f2PWTtlSHotQ(var6, m00, m01, m02, m10, m11, m12, m20, m21, m22, m30, m31, m32, this.aGZ[var9], this.aGZ[var9 + 1], this.aGZ[var9 + 2])
                  .color(var10);
               f2PWTtlSHotQ(var6, m00, m01, m02, m10, m11, m12, m20, m21, m22, m30, m31, m32, this.aGZ[var9 + 3], this.aGZ[var9 + 4], this.aGZ[var9 + 5])
                  .color(var10);
               f2PWTtlSHotQ(var6, m00, m01, m02, m10, m11, m12, m20, m21, m22, m30, m31, m32, this.aGZ[var9 + 6], this.aGZ[var9 + 7], this.aGZ[var9 + 8])
                  .color(var10);
               f2PWTtlSHotQ(var6, m00, m01, m02, m10, m11, m12, m20, m21, m22, m30, m31, m32, this.aGZ[var9 + 9], this.aGZ[var9 + 10], this.aGZ[var9 + 11])
                  .color(var10);
            }
         }
      } else {
         for (int var8x = var2; var8x < var3; var8x++) {
            int var9 = var8x * 12;
            int var10 = this.aHb[var8x];
            if (var5) {
               int var11 = var8x * 4;
               float var12 = this.aHa[var11];
               float var13 = this.aHa[var11 + 1];
               float var14 = this.aHa[var11 + 2];
               float var15 = this.aHa[var11 + 3];
               var6.vertex(var7, this.aGZ[var9], this.aGZ[var9 + 1], this.aGZ[var9 + 2]).texture(var12, var13).color(var10);
               var6.vertex(var7, this.aGZ[var9 + 3], this.aGZ[var9 + 4], this.aGZ[var9 + 5]).texture(var14, var13).color(var10);
               var6.vertex(var7, this.aGZ[var9 + 6], this.aGZ[var9 + 7], this.aGZ[var9 + 8]).texture(var14, var15).color(var10);
               var6.vertex(var7, this.aGZ[var9 + 9], this.aGZ[var9 + 10], this.aGZ[var9 + 11]).texture(var12, var15).color(var10);
            } else {
               var6.vertex(var7, this.aGZ[var9], this.aGZ[var9 + 1], this.aGZ[var9 + 2]).color(var10);
               var6.vertex(var7, this.aGZ[var9 + 3], this.aGZ[var9 + 4], this.aGZ[var9 + 5]).color(var10);
               var6.vertex(var7, this.aGZ[var9 + 6], this.aGZ[var9 + 7], this.aGZ[var9 + 8]).color(var10);
               var6.vertex(var7, this.aGZ[var9 + 9], this.aGZ[var9 + 10], this.aGZ[var9 + 11]).color(var10);
            }
         }
      }

      BuiltBuffer var16 = var6.endNullable();
      if (var16 != null) {
         ZenithImmediateDraw.II1Il11l111II11IIl(var16);
      }
   }

   public void TuQFcmSiiipg(Entry var1) {
      if (this.aGY != 0) {
         ZenithRenderState.I1lll11lI1ll1IIllIIl1111();
         ZenithRenderState.I1lIIllI1l11I1();
         ZenithRenderState.lII1lI1Il1l11II1III1Il1I();
         ZenithRenderState.l1IIllII1ll();
         ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(false);
         ZenithRenderState.setShader("core/position_color");
         BufferBuilder var2 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
         Matrix4f var3 = var1.getPositionMatrix();

         for (int var4 = 0; var4 < this.aGY; var4++) {
            int var5 = var4 * 5;
            float var6 = this.aGW[var5];
            float var7 = this.aGW[var5 + 1];
            float var8 = this.aGW[var5 + 2];
            float var9 = this.aGW[var5 + 3];
            float var10 = this.aGW[var5 + 4];
            int var11 = this.aGX[var4];
            float var12 = MathHelper.cos(var10) * var9;
            float var13 = MathHelper.sin(var10) * var9;
            float var14 = (float)(this.aGr * var12 + this.aGu * var13);
            float var15 = (float)(this.aGs * var12 + this.aGv * var13);
            float var16 = (float)(this.aGt * var12 + this.aGw * var13);
            float var17 = (float)(this.aGu * var12 - this.aGr * var13);
            float var18 = (float)(this.aGv * var12 - this.aGs * var13);
            float var19 = (float)(this.aGw * var12 - this.aGt * var13);
            this.KHMEkS(var2, var3, var6 + var14, var7 + var15, var8 + var16).color(var11);
            this.KHMEkS(var2, var3, var6 + var17, var7 + var18, var8 + var19).color(var11);
            this.KHMEkS(var2, var3, var6 - var14, var7 - var15, var8 - var16).color(var11);
            this.KHMEkS(var2, var3, var6 - var17, var7 - var18, var8 - var19).color(var11);
         }

         BuiltBuffer var20 = var2.endNullable();
         if (var20 != null) {
            ZenithImmediateDraw.II1Il11l111II11IIl(var20);
         }

         ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(true);
         ZenithRenderState.ll1II1IlII1();
         ZenithRenderState.l11I11II1lIl1IIllI1I1l111();
      }
   }

   public void sPobvjk(Entry var1) {
      if (this.aGM != 0) {
         ZenithRenderState.I1lll11lI1ll1IIllIIl1111();
         ZenithRenderState.I1lIIllI1l11I1();
         ZenithRenderState.lII1lI1Il1l11II1III1Il1I();
         ZenithRenderState.l1IIllII1ll();
         ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(false);
         ZenithRenderState.setShader("core/position_tex_color");
         ZenithRenderState.II1Il11l111II11IIl(0, aGl);
         BufferBuilder var2 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
         Matrix4f var3 = var1.getPositionMatrix();

         for (int var4 = 0; var4 < this.aGM; var4++) {
            int var5 = var4 * 4;
            float var6 = this.aGK[var5];
            float var7 = this.aGK[var5 + 1];
            float var8 = this.aGK[var5 + 2];
            float var9 = this.aGK[var5 + 3];
            int var10 = this.aGL[var4];
            float var11 = (float)(this.aGr * var9);
            float var12 = (float)(this.aGs * var9);
            float var13 = (float)(this.aGt * var9);
            float var14 = (float)(this.aGu * var9);
            float var15 = (float)(this.aGv * var9);
            float var16 = (float)(this.aGw * var9);
            this.KHMEkS(var2, var3, var6 + var11 - var14, var7 + var12 - var15, var8 + var13 - var16).texture(0.0F, 1.0F).color(var10);
            this.KHMEkS(var2, var3, var6 - var11 - var14, var7 - var12 - var15, var8 - var13 - var16).texture(1.0F, 1.0F).color(var10);
            this.KHMEkS(var2, var3, var6 - var11 + var14, var7 - var12 + var15, var8 - var13 + var16).texture(1.0F, 0.0F).color(var10);
            this.KHMEkS(var2, var3, var6 + var11 + var14, var7 + var12 + var15, var8 + var13 + var16).texture(0.0F, 0.0F).color(var10);
         }

         BuiltBuffer var17 = var2.endNullable();
         if (var17 != null) {
            ZenithImmediateDraw.II1Il11l111II11IIl(var17);
         }

         ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(true);
         ZenithRenderState.ll1II1IlII1();
         ZenithRenderState.l11I11II1lIl1IIllI1I1l111();
      }
   }

   public void RJ4W7rwyXXFV(Entry var1) {
      if (this.I111IlIll1I1llII1l11 != 0) {
         ZenithRenderState.I1lll11lI1ll1IIllIIl1111();
         ZenithRenderState.lII1lI1Il1l11II1III1Il1I();
         ZenithRenderState.II1Il11l111II11IIl(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE);
         ZenithRenderState.l1IIllII1ll();
         ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(false);
         ZenithRenderState.setShader("core/position_tex_color");
         ZenithRenderState.II1Il11l111II11IIl(0, aGl);
         BufferBuilder var2 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
         Matrix4f var3 = var1.getPositionMatrix();

         for (int var4 = 0; var4 < this.I111IlIll1I1llII1l11; var4++) {
            int var5 = var4 * 4;
            float var6 = this.aGI[var5];
            float var7 = this.aGI[var5 + 1];
            float var8 = this.aGI[var5 + 2];
            float var9 = this.aGI[var5 + 3];
            int var10 = this.aGJ[var4];
            float var11 = (float)(this.aGr * var9);
            float var12 = (float)(this.aGs * var9);
            float var13 = (float)(this.aGt * var9);
            float var14 = (float)(this.aGu * var9);
            float var15 = (float)(this.aGv * var9);
            float var16 = (float)(this.aGw * var9);
            this.KHMEkS(var2, var3, var6 + var11 - var14, var7 + var12 - var15, var8 + var13 - var16).texture(0.0F, 1.0F).color(var10);
            this.KHMEkS(var2, var3, var6 - var11 - var14, var7 - var12 - var15, var8 - var13 - var16).texture(1.0F, 1.0F).color(var10);
            this.KHMEkS(var2, var3, var6 - var11 + var14, var7 - var12 + var15, var8 - var13 + var16).texture(1.0F, 0.0F).color(var10);
            this.KHMEkS(var2, var3, var6 + var11 + var14, var7 + var12 + var15, var8 + var13 + var16).texture(0.0F, 0.0F).color(var10);
         }

         BuiltBuffer var17 = var2.endNullable();
         if (var17 != null) {
            ZenithImmediateDraw.II1Il11l111II11IIl(var17);
         }

         ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(true);
         ZenithRenderState.ll1II1IlII1();
         ZenithRenderState.l11I11II1lIl1IIllI1I1l111();
         ZenithRenderState.I1lIIllI1l11I1();
      }
   }

   public void FuugzW(Entry var1) {
      if (this.aGE != 0 || this.aGH != 0) {
         ZenithImmediateDraw.flush();
         GL11.glEnable(2848);
         GL11.glHint(3154, 4354);
         GL11.glEnable(2881);

         try {
            ZenithRenderState.I1lll11lI1ll1IIllIIl1111();
            ZenithRenderState.lII1lI1Il1l11II1III1Il1I();
            ZenithRenderState.l1IIllII1ll();
            ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(false);
            ZenithRenderState.II1Il11l111II11IIl(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_CONSTANT_ALPHA);
            ZenithRenderState.setShader("core/rendertype_lines");
            BufferBuilder var3 = Tessellator.getInstance().begin(DrawMode.LINES, VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH);
            if (this.aGH > 0) {
               ZenithRenderState.I1l11l1lI1l1I(5.44F);
               this.oaPspx(var3, var1, this.aGF, this.aGG, this.aGH);
            }

            if (this.aGE > 0) {
               ZenithRenderState.I1l11l1lI1l1I(1.7F);
               this.oaPspx(var3, var1, this.aGC, this.aGD, this.aGE);
            }

            BuiltBuffer var5 = var3.endNullable();
            if (var5 != null) {
               ZenithImmediateDraw.II1Il11l111II11IIl(var5);
            }
         } finally {
            ZenithRenderState.IlllI1l1llII1II1II1llllII1I1l(true);
            ZenithRenderState.ll1II1IlII1();
            ZenithRenderState.l11I11II1lIl1IIllI1I1l111();
            ZenithRenderState.I1lIIllI1l11I1();
            ZenithRenderState.I1l11l1lI1l1I(1.0F);
            ZenithImmediateDraw.flush();
            GL11.glDisable(2881);
            GL11.glDisable(2848);
         }
      }
   }

   public void oaPspx(VertexConsumer var1, Entry var2, float[] var3, int[] var4, int var5) {
      float var6 = ZenithRenderState.lII111lllIl1Il1I1IIlllI();
      Matrix4f var7 = var2.getPositionMatrix();

      for (int var8 = 0; var8 < var5; var8++) {
         int var9 = var8 * 6;
         float var10 = var3[var9];
         float var11 = var3[var9 + 1];
         float var12 = var3[var9 + 2];
         float var13 = var3[var9 + 3];
         float var14 = var3[var9 + 4];
         float var15 = var3[var9 + 5];
         int var16 = var4[var8];
         float var17 = var13 - var10;
         float var18 = var14 - var11;
         float var19 = var15 - var12;
         float var20 = var17 * var17 + var18 * var18 + var19 * var19;
         float var21 = var20 > 1.0E-12F ? 1.0F / (float)Math.sqrt(var20) : 1.0F;
         float var22 = var17 * var21;
         float var23 = var18 * var21;
         float var24 = var19 * var21;
         if (aGn) {
            var2.transformNormal(var22, var23, var24, this.aHi);
            float var25 = this.aHi.x;
            float var26 = this.aHi.y;
            float var27 = this.aHi.z;
            var7.transformPosition(var10, var11, var12, this.aHh);
            var1.vertex(this.aHh.x, this.aHh.y, this.aHh.z).color(var16).normal(var25, var26, var27).lineWidth(var6);
            var7.transformPosition(var13, var14, var15, this.aHh);
            var1.vertex(this.aHh.x, this.aHh.y, this.aHh.z).color(var16).normal(var25, var26, var27).lineWidth(var6);
         } else {
            var1.vertex(var7, var10, var11, var12).color(var16).normal(var2, var22, var23, var24).lineWidth(var6);
            var1.vertex(var7, var13, var14, var15).color(var16).normal(var2, var22, var23, var24).lineWidth(var6);
         }
      }
   }

   public VertexConsumer KHMEkS(BufferBuilder var1, Matrix4f var2, float var3, float var4, float var5) {
      if (aGn) {
         var2.transformPosition(var3, var4, var5, this.aHh);
         return var1.vertex(this.aHh.x, this.aHh.y, this.aHh.z);
      } else {
         return var1.vertex(var2, var3, var4, var5);
      }
   }

   public static VertexConsumer f2PWTtlSHotQ(
      BufferBuilder buf,
      float m00,
      float m01,
      float m02,
      float m10,
      float m11,
      float m12,
      float m20,
      float m21,
      float m22,
      float m30,
      float m31,
      float m32,
      float x,
      float y,
      float z
   ) {
      return buf.vertex(
         Math.fma(m00, x, Math.fma(m10, y, Math.fma(m20, z, m30))),
         Math.fma(m01, x, Math.fma(m11, y, Math.fma(m21, z, m31))),
         Math.fma(m02, x, Math.fma(m12, y, Math.fma(m22, z, m32)))
      );
   }

   public static float easeOut(float var0) {
      float var1 = 1.0F - var0;
      return 1.0F - var1 * var1 * var1;
   }

   public static float I1lllIIlIlll(float var0) {
      return l11lllllIIIIIII1II1llI1II(var0, 0.1F, 0.45F);
   }

   public static float l11lllllIIIIIII1II1llI1II(float var0, float var1, float var2) {
      float var3 = var0 < var1 ? var0 / var1 : 1.0F;
      float var4 = var0 > var2 ? (1.0F - var0) / (1.0F - var2) : 1.0F;
      return var3 * var4 * var4;
   }

   public static float II1Il11l111II11IIl(long var0, int var2, int var3) {
      long var4 = var0 * -7046029254386353131L + var2 * -4658895280553007687L + var3 * -7723592293110705685L;
      var4 ^= var4 >>> 30;
      var4 *= -4658895280553007687L;
      var4 ^= var4 >>> 27;
      var4 *= -7723592293110705685L;
      var4 ^= var4 >>> 31;
      return (float)(var4 >>> 40) / 1.6777216E7F;
   }
}
