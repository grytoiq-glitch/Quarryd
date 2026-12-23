package radatiz.arwik.module.impl.render.worldtweaks;

import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SkyPreset {
   public final String bdH;
   public final SkyPreset.l1I1IlllIlI[] bdI;
   public final float bdJ;
   public static final SkyPreset bdK = new SkyPreset(
      "clear",
      new SkyPreset.l1I1IlllIlI[]{
         new SkyPreset.l1I1IlllIlI(
            0.0F,
            new float[]{0.018F, 0.03F, 0.075F},
            new float[]{0.055F, 0.08F, 0.15F},
            new float[]{0.02F, 0.028F, 0.05F},
            new float[]{0.13F, 0.16F, 0.235F},
            new float[]{0.04F, 0.052F, 0.085F},
            0.22F,
            0.35F,
            1.05F,
            0.018F,
            0.16F,
            new float[]{0.07F, 0.1F, 0.18F},
            0.8F,
            0.42F,
            0.0F,
            0.22F,
            0.02F,
            0.3F,
            0.72F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            4.8F,
            new float[]{0.055F, 0.105F, 0.235F},
            new float[]{0.28F, 0.26F, 0.33F},
            new float[]{0.055F, 0.07F, 0.105F},
            new float[]{0.43F, 0.43F, 0.52F},
            new float[]{0.15F, 0.165F, 0.23F},
            0.24F,
            0.28F,
            1.05F,
            0.019F,
            0.3F,
            new float[]{0.34F, 0.31F, 0.38F},
            0.34F,
            0.16F,
            0.0F,
            0.08F,
            0.022F,
            0.35F,
            0.8F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            6.3F,
            new float[]{0.14F, 0.265F, 0.545F},
            new float[]{0.98F, 0.64F, 0.43F},
            new float[]{0.12F, 0.115F, 0.145F},
            new float[]{1.0F, 0.815F, 0.67F},
            new float[]{0.4F, 0.39F, 0.5F},
            0.28F,
            0.18F,
            1.05F,
            0.02F,
            0.42F,
            new float[]{0.98F, 0.68F, 0.48F},
            0.05F,
            0.02F,
            0.0F,
            0.02F,
            0.032F,
            0.95F,
            0.92F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            8.0F,
            new float[]{0.15F, 0.35F, 0.74F},
            new float[]{0.76F, 0.83F, 0.93F},
            new float[]{0.23F, 0.29F, 0.38F},
            new float[]{1.0F, 0.985F, 0.955F},
            new float[]{0.62F, 0.685F, 0.805F},
            0.3F,
            0.1F,
            1.05F,
            0.02F,
            0.26F,
            new float[]{0.72F, 0.8F, 0.92F},
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.03F,
            0.85F,
            1.02F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            12.0F,
            new float[]{0.095F, 0.315F, 0.8F},
            new float[]{0.73F, 0.86F, 0.985F},
            new float[]{0.25F, 0.32F, 0.42F},
            new float[]{1.0F, 1.0F, 1.0F},
            new float[]{0.66F, 0.74F, 0.865F},
            0.32F,
            0.07F,
            1.0F,
            0.021F,
            0.2F,
            new float[]{0.76F, 0.865F, 0.965F},
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.03F,
            0.88F,
            1.08F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            16.8F,
            new float[]{0.135F, 0.335F, 0.735F},
            new float[]{0.8F, 0.83F, 0.91F},
            new float[]{0.235F, 0.29F, 0.375F},
            new float[]{1.0F, 0.975F, 0.93F},
            new float[]{0.64F, 0.69F, 0.8F},
            0.3F,
            0.11F,
            1.05F,
            0.02F,
            0.28F,
            new float[]{0.82F, 0.82F, 0.9F},
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.03F,
            0.88F,
            1.0F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            18.3F,
            new float[]{0.13F, 0.23F, 0.5F},
            new float[]{1.0F, 0.58F, 0.36F},
            new float[]{0.115F, 0.105F, 0.135F},
            new float[]{1.0F, 0.76F, 0.6F},
            new float[]{0.395F, 0.36F, 0.46F},
            0.28F,
            0.2F,
            1.05F,
            0.02F,
            0.46F,
            new float[]{1.0F, 0.62F, 0.41F},
            0.06F,
            0.03F,
            0.0F,
            0.03F,
            0.032F,
            0.95F,
            0.9F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            20.5F,
            new float[]{0.045F, 0.08F, 0.195F},
            new float[]{0.2F, 0.18F, 0.275F},
            new float[]{0.045F, 0.058F, 0.09F},
            new float[]{0.33F, 0.34F, 0.44F},
            new float[]{0.11F, 0.125F, 0.185F},
            0.24F,
            0.3F,
            1.05F,
            0.019F,
            0.26F,
            new float[]{0.25F, 0.24F, 0.33F},
            0.48F,
            0.22F,
            0.0F,
            0.14F,
            0.022F,
            0.34F,
            0.78F,
            0.0F
         )
      }
   );
   public static final SkyPreset bdL = new SkyPreset(
      "storm",
      new SkyPreset.l1I1IlllIlI[]{
         new SkyPreset.l1I1IlllIlI(
            0.0F,
            new float[]{0.022F, 0.028F, 0.036F},
            new float[]{0.052F, 0.06F, 0.07F},
            new float[]{0.016F, 0.02F, 0.026F},
            new float[]{0.115F, 0.13F, 0.15F},
            new float[]{0.026F, 0.032F, 0.04F},
            0.97F,
            0.9F,
            1.55F,
            0.036F,
            0.44F,
            new float[]{0.06F, 0.068F, 0.08F},
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.05F,
            0.66F,
            0.26F
         ),
         new SkyPreset.l1I1IlllIlI(
            4.8F,
            new float[]{0.048F, 0.055F, 0.066F},
            new float[]{0.105F, 0.11F, 0.125F},
            new float[]{0.03F, 0.035F, 0.042F},
            new float[]{0.2F, 0.215F, 0.24F},
            new float[]{0.05F, 0.058F, 0.07F},
            0.96F,
            0.88F,
            1.55F,
            0.036F,
            0.48F,
            new float[]{0.115F, 0.12F, 0.135F},
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.06F,
            0.72F,
            0.24F
         ),
         new SkyPreset.l1I1IlllIlI(
            6.3F,
            new float[]{0.085F, 0.092F, 0.105F},
            new float[]{0.25F, 0.195F, 0.175F},
            new float[]{0.05F, 0.055F, 0.065F},
            new float[]{0.34F, 0.315F, 0.315F},
            new float[]{0.08F, 0.085F, 0.098F},
            0.97F,
            0.86F,
            1.55F,
            0.038F,
            0.56F,
            new float[]{0.245F, 0.205F, 0.19F},
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.08F,
            0.8F,
            0.28F
         ),
         new SkyPreset.l1I1IlllIlI(
            8.0F,
            new float[]{0.135F, 0.155F, 0.175F},
            new float[]{0.265F, 0.29F, 0.31F},
            new float[]{0.07F, 0.08F, 0.092F},
            new float[]{0.45F, 0.48F, 0.51F},
            new float[]{0.092F, 0.105F, 0.122F},
            0.97F,
            0.85F,
            1.55F,
            0.038F,
            0.52F,
            new float[]{0.265F, 0.29F, 0.312F},
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.1F,
            0.88F,
            0.3F
         ),
         new SkyPreset.l1I1IlllIlI(
            12.0F,
            new float[]{0.16F, 0.185F, 0.205F},
            new float[]{0.31F, 0.34F, 0.36F},
            new float[]{0.082F, 0.094F, 0.108F},
            new float[]{0.51F, 0.545F, 0.575F},
            new float[]{0.1F, 0.115F, 0.135F},
            0.98F,
            0.85F,
            1.6F,
            0.04F,
            0.55F,
            new float[]{0.305F, 0.335F, 0.358F},
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.1F,
            0.92F,
            0.34F
         ),
         new SkyPreset.l1I1IlllIlI(
            16.8F,
            new float[]{0.14F, 0.158F, 0.176F},
            new float[]{0.28F, 0.3F, 0.318F},
            new float[]{0.072F, 0.082F, 0.095F},
            new float[]{0.47F, 0.495F, 0.522F},
            new float[]{0.094F, 0.107F, 0.125F},
            0.97F,
            0.86F,
            1.55F,
            0.039F,
            0.54F,
            new float[]{0.278F, 0.298F, 0.318F},
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.09F,
            0.88F,
            0.32F
         ),
         new SkyPreset.l1I1IlllIlI(
            18.3F,
            new float[]{0.082F, 0.088F, 0.1F},
            new float[]{0.255F, 0.19F, 0.165F},
            new float[]{0.048F, 0.053F, 0.062F},
            new float[]{0.33F, 0.3F, 0.298F},
            new float[]{0.078F, 0.082F, 0.094F},
            0.97F,
            0.87F,
            1.55F,
            0.038F,
            0.58F,
            new float[]{0.25F, 0.2F, 0.18F},
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.08F,
            0.8F,
            0.3F
         ),
         new SkyPreset.l1I1IlllIlI(
            20.5F,
            new float[]{0.04F, 0.046F, 0.056F},
            new float[]{0.09F, 0.095F, 0.108F},
            new float[]{0.026F, 0.03F, 0.037F},
            new float[]{0.175F, 0.188F, 0.21F},
            new float[]{0.042F, 0.049F, 0.06F},
            0.97F,
            0.89F,
            1.55F,
            0.037F,
            0.46F,
            new float[]{0.098F, 0.104F, 0.118F},
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.06F,
            0.7F,
            0.28F
         )
      }
   );
   public static final SkyPreset bdM = new SkyPreset(
      "stars",
      new SkyPreset.l1I1IlllIlI[]{
         new SkyPreset.l1I1IlllIlI(
            0.0F,
            new float[]{0.012F, 0.02F, 0.058F},
            new float[]{0.05F, 0.078F, 0.15F},
            new float[]{0.014F, 0.02F, 0.04F},
            new float[]{0.3F, 0.36F, 0.5F},
            new float[]{0.055F, 0.075F, 0.13F},
            0.34F,
            0.38F,
            1.2F,
            0.014F,
            0.18F,
            new float[]{0.07F, 0.105F, 0.195F},
            1.15F,
            1.0F,
            0.0F,
            0.55F,
            0.024F,
            0.6F,
            0.7F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            4.8F,
            new float[]{0.02F, 0.032F, 0.082F},
            new float[]{0.09F, 0.115F, 0.195F},
            new float[]{0.02F, 0.028F, 0.05F},
            new float[]{0.34F, 0.395F, 0.53F},
            new float[]{0.065F, 0.085F, 0.145F},
            0.34F,
            0.36F,
            1.2F,
            0.014F,
            0.22F,
            new float[]{0.105F, 0.13F, 0.21F},
            1.05F,
            0.92F,
            0.0F,
            0.48F,
            0.024F,
            0.58F,
            0.74F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            6.3F,
            new float[]{0.03F, 0.048F, 0.11F},
            new float[]{0.195F, 0.165F, 0.225F},
            new float[]{0.026F, 0.034F, 0.058F},
            new float[]{0.43F, 0.43F, 0.52F},
            new float[]{0.08F, 0.095F, 0.155F},
            0.34F,
            0.34F,
            1.2F,
            0.015F,
            0.28F,
            new float[]{0.185F, 0.165F, 0.23F},
            0.98F,
            0.86F,
            0.0F,
            0.44F,
            0.026F,
            0.66F,
            0.78F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            8.0F,
            new float[]{0.04F, 0.062F, 0.145F},
            new float[]{0.15F, 0.185F, 0.3F},
            new float[]{0.032F, 0.042F, 0.07F},
            new float[]{0.48F, 0.52F, 0.64F},
            new float[]{0.09F, 0.11F, 0.175F},
            0.34F,
            0.34F,
            1.2F,
            0.015F,
            0.26F,
            new float[]{0.15F, 0.185F, 0.295F},
            0.95F,
            0.84F,
            0.0F,
            0.44F,
            0.026F,
            0.7F,
            0.82F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            12.0F,
            new float[]{0.048F, 0.075F, 0.175F},
            new float[]{0.175F, 0.215F, 0.345F},
            new float[]{0.036F, 0.048F, 0.078F},
            new float[]{0.545F, 0.59F, 0.715F},
            new float[]{0.1F, 0.122F, 0.19F},
            0.34F,
            0.32F,
            1.2F,
            0.016F,
            0.24F,
            new float[]{0.175F, 0.215F, 0.335F},
            0.9F,
            0.8F,
            0.0F,
            0.42F,
            0.028F,
            0.74F,
            0.86F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            16.8F,
            new float[]{0.042F, 0.066F, 0.152F},
            new float[]{0.155F, 0.19F, 0.308F},
            new float[]{0.033F, 0.044F, 0.072F},
            new float[]{0.5F, 0.54F, 0.66F},
            new float[]{0.092F, 0.112F, 0.178F},
            0.34F,
            0.33F,
            1.2F,
            0.015F,
            0.26F,
            new float[]{0.155F, 0.19F, 0.3F},
            0.95F,
            0.84F,
            0.0F,
            0.44F,
            0.026F,
            0.7F,
            0.82F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            18.3F,
            new float[]{0.03F, 0.048F, 0.112F},
            new float[]{0.2F, 0.16F, 0.22F},
            new float[]{0.026F, 0.034F, 0.058F},
            new float[]{0.43F, 0.42F, 0.51F},
            new float[]{0.08F, 0.095F, 0.155F},
            0.34F,
            0.34F,
            1.2F,
            0.015F,
            0.3F,
            new float[]{0.19F, 0.16F, 0.225F},
            1.0F,
            0.88F,
            0.0F,
            0.48F,
            0.026F,
            0.66F,
            0.78F,
            0.0F
         ),
         new SkyPreset.l1I1IlllIlI(
            20.5F,
            new float[]{0.018F, 0.028F, 0.075F},
            new float[]{0.07F, 0.098F, 0.175F},
            new float[]{0.018F, 0.025F, 0.046F},
            new float[]{0.33F, 0.385F, 0.52F},
            new float[]{0.062F, 0.082F, 0.14F},
            0.34F,
            0.37F,
            1.2F,
            0.014F,
            0.2F,
            new float[]{0.09F, 0.118F, 0.2F},
            1.1F,
            0.96F,
            0.0F,
            0.52F,
            0.024F,
            0.6F,
            0.72F,
            0.0F
         )
      }
   );
   public static final SkyPreset bdN = NIxNEgcPPz("cumulus", bdK, 0.0F, var0 -> {
      boolean var1 = !var0.lll1II1IlIlI1();
      var0.bea = var1 ? 0.56F : 0.34F;
      var0.lll1llIlIl1IIIIl1l1Illl = 1.22F;
      var0.beb = Math.max(var0.beb, 0.14F);
      var0.speed = 0.028F;
      var0.bec *= 1.1F;
      var0.bdY = QoNIZAsyKjHo(var0.bdY, 1.03F, 1.03F, 1.03F);
      var0.bee *= 0.7F;
   });
   public static final SkyPreset bdO = NIxNEgcPPz("cirrus", bdK, 0.85F, var0 -> {
      var0.bea *= 0.35F;
      var0.bdV = QoNIZAsyKjHo(var0.bdV, 0.92F, 0.96F, 1.05F);
      var0.bec *= 0.9F;
   });
   public static final SkyPreset bdP = NIxNEgcPPz("overcast", bdK, 0.0F, var0 -> {
      var0.bdV = Aun097stkBK2(var0.bdV, 0.85F, 0.84F);
      var0.bdW = Aun097stkBK2(var0.bdW, 0.8F, 0.86F);
      var0.bdX = Aun097stkBK2(var0.bdX, 0.8F, 0.86F);
      var0.bdY = Aun097stkBK2(var0.bdY, 0.7F, 0.86F);
      var0.bdZ = Aun097stkBK2(var0.bdZ, 0.6F, 0.82F);
      var0.bed = Aun097stkBK2(var0.bed, 0.8F, 0.88F);
      var0.bea = 0.96F;
      var0.beb = 0.4F;
      var0.lll1llIlIl1IIIIl1l1Illl = 1.45F;
      var0.speed = 0.022F;
      var0.bec = Math.max(var0.bec, 0.6F);
      var0.bee = 0.0F;
      var0.bef = 0.0F;
      var0.beh = 0.0F;
      var0.bei = 0.0F;
      var0.bej = 0.12F;
      var0.bek *= 0.92F;
   });
   public static final SkyPreset bdQ = NIxNEgcPPz("golden", bdK, 0.25F, var0 -> {
      if (!var0.lll1II1IlIlI1()) {
         var0.bdW = QoNIZAsyKjHo(var0.bdW, 1.22F, 0.97F, 0.7F);
         var0.bdV = QoNIZAsyKjHo(var0.bdV, 1.06F, 0.94F, 0.84F);
         var0.bed = y9WaiS(var0.bed, 1.0F, 0.7F, 0.42F, 0.55F);
         var0.bdY = QoNIZAsyKjHo(var0.bdY, 1.08F, 0.9F, 0.7F);
         var0.bec *= 1.5F;
         var0.bej *= 1.25F;
      }

      var0.bea = Math.max(var0.bea, 0.36F);
   });
   public static final SkyPreset bdR = NIxNEgcPPz("aurora", bdK, 0.0F, var0 -> {
      var0.bdV = QoNIZAsyKjHo(var0.bdV, 0.84F, 0.94F, 1.08F);
      var0.bea *= 0.45F;
      var0.beg = var0.lll1II1IlIlI1() ? 0.9F : 0.1F;
      var0.bee = Math.min(1.2F, var0.bee * 1.25F);
      var0.bef = Math.min(1.2F, var0.bef * 1.15F);
   });
   public static final SkyPreset bdS = NIxNEgcPPz("haze", bdK, 0.15F, var0 -> {
      if (!var0.lll1II1IlIlI1()) {
         var0.bdW = y9WaiS(var0.bdW, 0.94F, 0.88F, 0.76F, 0.4F);
         var0.bdV = y9WaiS(var0.bdV, 0.42F, 0.56F, 0.78F, 0.35F);
         var0.bed = y9WaiS(var0.bed, 0.98F, 0.9F, 0.76F, 0.5F);
         var0.bec = Math.max(var0.bec, 0.85F);
         var0.bej *= 1.1F;
      }

      var0.bea *= 0.4F;
      var0.bee *= 0.45F;
      var0.bef *= 0.35F;
   });
   public static final SkyPreset bdT = NIxNEgcPPz("frosty", bdK, 0.2F, var0 -> {
      var0.bdV = QoNIZAsyKjHo(var0.bdV, 0.76F, 0.94F, 1.18F);
      var0.bdW = QoNIZAsyKjHo(var0.bdW, 0.9F, 0.98F, 1.08F);
      var0.bed = QoNIZAsyKjHo(var0.bed, 0.88F, 0.97F, 1.1F);
      var0.bec *= 0.6F;
      var0.bea *= 0.5F;
      var0.bee = Math.min(1.3F, var0.bee * 1.3F);
      var0.bef = Math.min(1.3F, var0.bef * 1.3F);
      var0.bek *= 1.04F;
      var0.bej *= 1.1F;
   });

   public SkyPreset(String var1, SkyPreset.l1I1IlllIlI[] var2) {
      this(var1, var2, 0.0F);
   }

   public SkyPreset(String var1, SkyPreset.l1I1IlllIlI[] var2, float var3) {
      this.bdH = var1;
      this.bdI = var2;
      this.bdJ = var3;
   }

   public static SkyPreset NIxNEgcPPz(String var0, SkyPreset var1, float var2, Consumer<SkyPreset.II1Il11l111II11IIl> var3) {
      SkyPreset.l1I1IlllIlI[] var4 = new SkyPreset.l1I1IlllIlI[var1.bdI.length];

      for (int var5 = 0; var5 < var4.length; var5++) {
         SkyPreset.II1Il11l111II11IIl var6 = new SkyPreset.II1Il11l111II11IIl(var1.bdI[var5]);
         var3.accept(var6);
         var4[var5] = var6.l1lI1III1llI111I1lIlll();
      }

      return new SkyPreset(var0, var4, var2);
   }

   public static float[] QoNIZAsyKjHo(float[] var0, float var1, float var2, float var3) {
      return new float[]{var0[0] * var1, var0[1] * var2, var0[2] * var3};
   }

   public static float[] y9WaiS(float[] var0, float var1, float var2, float var3, float var4) {
      return new float[]{var0[0] + (var1 - var0[0]) * var4, var0[1] + (var2 - var0[1]) * var4, var0[2] + (var3 - var0[2]) * var4};
   }

   public static float[] Aun097stkBK2(float[] var0, float var1, float var2) {
      float var3 = var0[0] * 0.2126F + var0[1] * 0.7152F + var0[2] * 0.0722F;
      return new float[]{
         (var0[0] + (var3 * 0.96F - var0[0]) * var1) * var2,
         (var0[1] + (var3 * 0.99F - var0[1]) * var1) * var2,
         (var0[2] + (var3 * 1.05F - var0[2]) * var1) * var2
      };
   }

   public static SkyPreset lIl1lllI1IlIl11lI1llllIll(String var0) {
      return switch (var0) {
         case "clear" -> bdK;
         case "cumulus" -> bdN;
         case "cirrus" -> bdO;
         case "overcast" -> bdP;
         case "storm" -> bdL;
         case "golden" -> bdQ;
         case "stars" -> bdM;
         case "aurora" -> bdR;
         case "haze" -> bdS;
         case "frosty" -> bdT;
         default -> null;
      };
   }

   public static SkyPreset l1I1IlllIlI(Season var0, WeatherPreset var1, float var2, boolean var3, float var4, float var5) {
      if (var1 == WeatherPreset.bjm || var1 == WeatherPreset.bjn || var1 == WeatherPreset.bjq) {
         return null;
      } else if (var1.biP == 1) {
         return var3 ? bdL : bdP;
      } else {
         Season var6 = var0 != null ? var0 : Season.SUMMER;
         if (var1.biP == 2) {
            if (var1.biQ * var5 > 0.01F) {
               return bdP;
            } else {
               return var4 < 0.25F ? bdR : bdT;
            }
         } else {
            boolean var7 = var1 == WeatherPreset.bjp;
            boolean var8 = var2 >= 12.0F && var2 <= 18.0F;

            return switch (var6) {
               case WINTER -> var7 ? bdP : (var4 < 0.2F ? bdR : bdT);
               case SPRING -> var7 ? bdN : (var4 < 0.45F ? bdO : bdK);
               case SUMMER -> var7 ? bdN : (var4 < 0.35F ? bdN : (var4 < 0.55F && var8 ? bdS : (var4 < 0.75F ? bdO : bdK)));
               case AUTUMN -> var7 ? bdP : (var4 < 0.35F ? bdQ : (var4 < 0.65F ? bdO : bdK));
            };
         }
      }
   }

   public SkyPreset.l1I1IlllIlI IlII1lIIlllIlll11IIl11lIl1ll(float var1) {
      float var2 = var1 % 24.0F;
      if (var2 < 0.0F) {
         var2 += 24.0F;
      }

      int var3 = 0;

      while (var3 < this.bdI.length && this.bdI[var3].hour() <= var2) {
         var3++;
      }

      SkyPreset.l1I1IlllIlI var4 = this.bdI[var3 % this.bdI.length];
      SkyPreset.l1I1IlllIlI var5 = this.bdI[(var3 - 1 + this.bdI.length) % this.bdI.length];
      float var6 = GSB3D1(var5.hour(), var4.hour());
      float var7 = var6 <= 0.0F ? 0.0F : Math.clamp(GSB3D1(var5.hour(), var2) / var6, 0.0F, 1.0F);
      var7 = var7 * var7 * (3.0F - 2.0F * var7);
      return new SkyPreset.l1I1IlllIlI(
         var2,
         qnDM2s2(var5.zenith(), var4.zenith(), var7),
         qnDM2s2(var5.horizon(), var4.horizon(), var7),
         qnDM2s2(var5.nadir(), var4.nadir(), var7),
         qnDM2s2(var5.cloudLit(), var4.cloudLit(), var7),
         qnDM2s2(var5.cloudShadow(), var4.cloudShadow(), var7),
         Jbmw8Py(var5.cover(), var4.cover(), var7),
         Jbmw8Py(var5.dark(), var4.dark(), var7),
         Jbmw8Py(var5.scale(), var4.scale(), var7),
         Jbmw8Py(var5.speed(), var4.speed(), var7),
         Jbmw8Py(var5.haze(), var4.haze(), var7),
         qnDM2s2(var5.hazeColor(), var4.hazeColor(), var7),
         Jbmw8Py(var5.stars(), var4.stars(), var7),
         Jbmw8Py(var5.band(), var4.band(), var7),
         Jbmw8Py(var5.aurora(), var4.aurora(), var7),
         Jbmw8Py(var5.meteors(), var4.meteors(), var7),
         Jbmw8Py(var5.discSize(), var4.discSize(), var7),
         Jbmw8Py(var5.glare(), var4.glare(), var7),
         Jbmw8Py(var5.exposure(), var4.exposure(), var7),
         Jbmw8Py(var5.lightning(), var4.lightning(), var7)
      );
   }

   public static float GSB3D1(float var0, float var1) {
      float var2 = var1 - var0;
      return var2 <= 0.0F ? var2 + 24.0F : var2;
   }

   public static float Jbmw8Py(float var0, float var1, float var2) {
      return var0 + (var1 - var0) * var2;
   }

   public static float[] qnDM2s2(float[] var0, float[] var1, float var2) {
      return new float[]{Jbmw8Py(var0[0], var1[0], var2), Jbmw8Py(var0[1], var1[1], var2), Jbmw8Py(var0[2], var1[2], var2)};
   }

   @Environment(EnvType.CLIENT)
   public static final class II1Il11l111II11IIl {
      public float hour;
      public float[] bdV;
      public float[] bdW;
      public float[] bdX;
      public float[] bdY;
      public float[] bdZ;
      public float bea;
      public float beb;
      public float lll1llIlIl1IIIIl1l1Illl;
      public float speed;
      public float bec;
      public float[] bed;
      public float bee;
      public float bef;
      public float beg;
      public float beh;
      public float bei;
      public float bej;
      public float bek;
      public float bel;

      public II1Il11l111II11IIl(SkyPreset.l1I1IlllIlI var1) {
         this.hour = var1.hour();
         this.bdV = (float[])var1.zenith().clone();
         this.bdW = (float[])var1.horizon().clone();
         this.bdX = (float[])var1.nadir().clone();
         this.bdY = (float[])var1.cloudLit().clone();
         this.bdZ = (float[])var1.cloudShadow().clone();
         this.bea = var1.cover();
         this.beb = var1.dark();
         this.lll1llIlIl1IIIIl1l1Illl = var1.scale();
         this.speed = var1.speed();
         this.bec = var1.haze();
         this.bed = (float[])var1.hazeColor().clone();
         this.bee = var1.stars();
         this.bef = var1.band();
         this.beg = var1.aurora();
         this.beh = var1.meteors();
         this.bei = var1.discSize();
         this.bej = var1.glare();
         this.bek = var1.exposure();
         this.bel = var1.lightning();
      }

      public boolean lll1II1IlIlI1() {
         return this.bee > 0.25F;
      }

      public SkyPreset.l1I1IlllIlI l1lI1III1llI111I1lIlll() {
         return new SkyPreset.l1I1IlllIlI(
            this.hour,
            this.bdV,
            this.bdW,
            this.bdX,
            this.bdY,
            this.bdZ,
            this.bea,
            this.beb,
            this.lll1llIlIl1IIIIl1l1Illl,
            this.speed,
            this.bec,
            this.bed,
            this.bee,
            this.bef,
            this.beg,
            this.beh,
            this.bei,
            this.bej,
            this.bek,
            this.bel
         );
      }
   }

   @Environment(EnvType.CLIENT)
   public record l1I1IlllIlI(
      float hour,
      float[] zenith,
      float[] horizon,
      float[] nadir,
      float[] cloudLit,
      float[] cloudShadow,
      float cover,
      float dark,
      float scale,
      float speed,
      float haze,
      float[] hazeColor,
      float stars,
      float band,
      float aurora,
      float meteors,
      float discSize,
      float glare,
      float exposure,
      float lightning
   ) {
   }
}
