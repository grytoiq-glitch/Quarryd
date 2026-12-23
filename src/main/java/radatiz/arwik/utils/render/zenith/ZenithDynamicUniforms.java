package radatiz.arwik.utils.render.zenith;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.DynamicUniformStorage;
import net.minecraft.client.gl.DynamicUniformStorage.Uploadable;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public final class ZenithDynamicUniforms {
   public static final String aZt = "ZenithData";
   public static final int aZu = 16;
   public static final List<DynamicUniformStorage<ZenithDynamicUniforms.II1Il11l111II11IIl>> aZv = new ArrayList<>();
   public static final List<DynamicUniformStorage<ZenithDynamicUniforms.II1Il11l111II11IIl>> aZw = new ArrayList<>();
   public static final Map<Integer, DynamicUniformStorage<ZenithDynamicUniforms.II1Il11l111II11IIl>> aZx = new HashMap<>();
   public static final int aZy = 256;
   public static int aZz;
   public static final boolean aZA = !"false".equalsIgnoreCase(System.getProperty("zenith.uniform.cache"));

   public static int IllIIlll1lI1IIl1II11IIl1IIl1I(List<float[]> var0) {
      int[] var1 = new int[var0.size()];

      for (int var2 = 0; var2 < var1.length; var2++) {
         var1[var2] = var0.get(var2).length;
      }

      return I1lIIII1III1lIlIl1l(var1);
   }

   public static int I1lIIII1III1lIlIl1l(int[] var0) {
      Std140SizeCalculator var1 = new Std140SizeCalculator();

      for (int var5 : var0) {
         switch (var5) {
            case 1:
               var1.putFloat();
               break;
            case 2:
               var1.putVec2();
               break;
            case 3:
               var1.putVec3();
               break;
            case 4:
               var1.putVec4();
               break;
            case 16:
               var1.putMat4f();
               break;
            default:
               throw new IllegalArgumentException("Неподдерживаемый размер uniform: " + var5);
         }
      }

      return MathHelper.roundUpToMultiple(var1.get(), 16);
   }

   public static DynamicUniformStorage<ZenithDynamicUniforms.II1Il11l111II11IIl> l11lllllIIIIIII1II1llI1II(String var0, int var1) {
      int var2 = Math.max(256, MathHelper.smallestEncompassingPowerOfTwo(var1));
      DynamicUniformStorage<ZenithDynamicUniforms.II1Il11l111II11IIl> var3 = aZx.get(var2);
      if (var3 == null) {
         var3 = new DynamicUniformStorage("zenith ZenithData x" + var2, var2, 16);
         aZx.put(var2, var3);
         aZv.add(var3);
      }

      return var3;
   }

   public static void II1Il11l111II11IIl(DynamicUniformStorage<ZenithDynamicUniforms.II1Il11l111II11IIl> var0) {
      if (!aZx.containsValue(var0) && aZv.remove(var0)) {
         aZw.add(var0);
      }
   }

   public static GpuBufferSlice II1Il11l111II11IIl(DynamicUniformStorage<ZenithDynamicUniforms.II1Il11l111II11IIl> var0, List<float[]> var1) {
      int[] var2 = new int[var1.size()];
      int var3 = 0;

      for (int var4 = 0; var4 < var2.length; var4++) {
         var2[var4] = var1.get(var4).length;
         var3 += var2[var4];
      }

      float[] var8 = new float[var3];
      int var5 = 0;

      for (float[] var7 : var1) {
         System.arraycopy(var7, 0, var8, var5, var7.length);
         var5 += var7.length;
      }

      return var0.write(new ZenithDynamicUniforms.II1Il11l111II11IIl(var8, var2));
   }

   public static int l1l1lIIIIIIll1lllI11I1l1I() {
      return aZz;
   }

   public static void endFrame() {
      aZz++;
      ZenithPostUniforms.endFrame();

      for (DynamicUniformStorage var1 : aZv) {
         var1.clear();
      }

      for (DynamicUniformStorage var3 : aZw) {
         var3.close();
      }

      aZw.clear();
   }

   @Environment(EnvType.CLIENT)
   public static final class II1Il11l111II11IIl implements Uploadable {
      public static final Matrix4f aZB = new Matrix4f();
      public final float[] aZC;
      public final int[] aZD;

      public II1Il11l111II11IIl(float[] var1, int[] var2) {
         this.aZC = var1;
         this.aZD = var2;
      }

      public boolean II1Il11l111II11IIl(int[] var1, float[] var2) {
         return this.aZD == var1 && Arrays.equals(this.aZC, var2);
      }

      public void write(ByteBuffer buffer) {
         Std140Builder var2 = Std140Builder.intoBuffer(buffer);
         float[] var3 = this.aZC;
         int var4 = 0;

         for (int var8 : this.aZD) {
            switch (var8) {
               case 1:
                  var2.putFloat(var3[var4]);
                  break;
               case 2:
                  var2.putVec2(var3[var4], var3[var4 + 1]);
                  break;
               case 3:
                  var2.putVec3(var3[var4], var3[var4 + 1], var3[var4 + 2]);
                  break;
               case 4:
                  var2.putVec4(var3[var4], var3[var4 + 1], var3[var4 + 2], var3[var4 + 3]);
                  break;
               case 16:
                  var2.putMat4f(aZB.set(var3, var4));
                  break;
               default:
                  throw new IllegalStateException();
            }

            var4 += var8;
         }
      }

      @Override
      public boolean equals(Object var1) {
         return var1 instanceof ZenithDynamicUniforms.II1Il11l111II11IIl var2 && Arrays.equals(this.aZD, var2.aZD) && Arrays.equals(this.aZC, var2.aZC);
      }

      @Override
      public int hashCode() {
         return 31 * Arrays.hashCode(this.aZD) + Arrays.hashCode(this.aZC);
      }
   }
}
