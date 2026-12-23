package radatiz.arwik.utils.render.zenith;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.DynamicUniformStorage;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.slf4j.LoggerFactory;
import radatiz.arwik.mixin.PostEffectPassAccessor;
import radatiz.arwik.mixin.PostEffectProcessorAccessor;

@Environment(EnvType.CLIENT)
public final class ZenithPostUniforms {
   public static final String aYn = "ZenithPost";
   public static final int aYo = 5918291;
   public static final Map<String, Integer> aYp = new HashMap<>();
   public static final Map<Identifier, List<List<ZenithPostUniforms.II1Il11l111II11IIl>>> aYq = new HashMap<>();
   public static final Map<PostEffectProcessor, Boolean> aYr = new WeakHashMap<>();
   public static final Map<PostEffectPass, DynamicUniformStorage<ZenithDynamicUniforms.II1Il11l111II11IIl>> aYs = new IdentityHashMap<>();
   public static final Map<PostEffectPass, int[]> aYt = new IdentityHashMap<>();
   public static final Map<PostEffectPass, GpuBufferSlice> aYu = new IdentityHashMap<>();
   public static final Map<PostEffectPass, ZenithPostUniforms.l1I1IlllIlI> aYv = new IdentityHashMap<>();
   public static final List<ZenithPostUniforms.l1I1IlllIlI> aYw = new ArrayList<>();

   public static int ipdyjj(String var0) {
      Integer var1 = aYp.get(var0);
      if (var1 == null) {
         var1 = aYp.size();
         aYp.put(var0, var1);
      }

      return var1;
   }

   public static void II1Il11l111II11IIl(PostEffectProcessor var0, Identifier var1, ZenithPostUniforms.IllI1l1l1 var2) {
      if (var0 != null && !var2.isEmpty()) {
         List<List<ZenithPostUniforms.II1Il11l111II11IIl>> var3 = uO9L3k1n(var1);
         if (!var3.isEmpty()) {
            List<PostEffectPass> var4 = ((PostEffectProcessorAccessor)var0).getPasses();

            for (int var5 = 0; var5 < var4.size() && var5 < var3.size(); var5++) {
               List var6 = var3.get(var5);
               if (!var6.isEmpty()) {
                  PostEffectPass var7 = var4.get(var5);
                  if (((PostEffectPassAccessor)var7).nightshift$uniformBuffers().containsKey("ZenithPost")) {
                     int[] var8 = aYt.get(var7);
                     if (var8 == null) {
                        var8 = new int[var6.size()];

                        for (int var9 = 0; var9 < var8.length; var9++) {
                           var8[var9] = ((ZenithPostUniforms.II1Il11l111II11IIl)var6.get(var9)).size;
                        }

                        aYt.put(var7, var8);
                     }

                     ZenithPostUniforms.l1I1IlllIlI var18 = aYv.get(var7);
                     if (var18 == null) {
                        var18 = new ZenithPostUniforms.l1I1IlllIlI(var8);
                        aYv.put(var7, var18);
                     }

                     float[] var10;
                     ZenithDynamicUniforms.II1Il11l111II11IIl var11;
                     if (var18.Il1I1ll11IIlIIllI1 < 4) {
                        int var12 = var18.Il1I1ll11IIlIIllI1;
                        if (var12 == 0) {
                           aYw.add(var18);
                        }

                        var10 = var18.aYD[var12];
                        if (var10 == null) {
                           var10 = new float[var18.aYC];
                           var18.aYD[var12] = var10;
                           var18.aYE[var12] = new ZenithDynamicUniforms.II1Il11l111II11IIl(var10, var8);
                        }

                        var11 = var18.aYE[var12];
                        var18.Il1I1ll11IIlIIllI1 = var12 + 1;
                     } else {
                        var10 = new float[var18.aYC];
                        var11 = new ZenithDynamicUniforms.II1Il11l111II11IIl(var10, var8);
                     }

                     int var19 = 0;

                     for (int var13 = 0; var13 < var8.length; var13++) {
                        ZenithPostUniforms.II1Il11l111II11IIl var14 = (ZenithPostUniforms.II1Il11l111II11IIl)var6.get(var13);
                        int var15 = var8[var13];
                        int var16 = var2.CfGJpO8x(var14.id, var10, var19, var15);
                        if (var16 < 0) {
                           var16 = Math.min(var14.value.length, var15);
                           System.arraycopy(var14.value, 0, var10, var19, var16);
                        }

                        for (int var17 = var16; var17 < var15; var17++) {
                           var10[var19 + var17] = 0.0F;
                        }

                        var19 += var15;
                     }

                     aYu.put(var7, EuVDn6bbFEXG(var7, var8).write(var11));
                  }
               }
            }
         }
      }
   }

   public static DynamicUniformStorage<ZenithDynamicUniforms.II1Il11l111II11IIl> EuVDn6bbFEXG(PostEffectPass var0, int[] var1) {
      DynamicUniformStorage<ZenithDynamicUniforms.II1Il11l111II11IIl> var2 = aYs.get(var0);
      if (var2 == null) {
         var2 = ZenithDynamicUniforms.l11lllllIIIIIII1II1llI1II("zenith ZenithPost", ZenithDynamicUniforms.I1lIIII1III1lIlIl1l(var1));
         aYs.put(var0, var2);
      }

      return var2;
   }

   @Nullable
   public static GpuBufferSlice II1Il11l111II11IIl(PostEffectPass var0) {
      return aYu.isEmpty() ? null : aYu.get(var0);
   }

   public static void endFrame() {
      if (!aYu.isEmpty()) {
         aYu.clear();
      }

      int var0 = 0;

      for (int var1 = aYw.size(); var0 < var1; var0++) {
         aYw.get(var0).Il1I1ll11IIlIIllI1 = 0;
      }

      aYw.clear();
   }

   public static List<List<ZenithPostUniforms.II1Il11l111II11IIl>> uO9L3k1n(Identifier var0) {
      List<List<ZenithPostUniforms.II1Il11l111II11IIl>> var1 = aYq.get(var0);
      if (var1 != null) {
         return var1;
      } else {
         List<List<ZenithPostUniforms.II1Il11l111II11IIl>> var2 = VOCvi2erlhCT(var0);
         aYq.put(var0, var2);
         return var2;
      }
   }

   public static boolean II1Il11l111II11IIl(PostEffectProcessor var0) {
      Boolean var1 = aYr.get(var0);
      if (var1 != null) {
         return var1;
      } else {
         MinecraftClient var2 = MinecraftClient.getInstance();
         boolean var3 = true;

         for (PostEffectPass var5 : ((PostEffectProcessorAccessor)var0).getPasses()) {
            RenderPipeline var6 = ((PostEffectPassAccessor)var5).nightshift$pipeline();
            if (!RenderSystem.getDevice().precompilePipeline(var6, var2.getShaderLoader()::getSource).isValid()) {
               LoggerFactory.getLogger("Zenith/Render").error("Post chain pass {} failed to compile, the chain is skipped", var6.getLocation());
               var3 = false;
               break;
            }
         }

         aYr.put(var0, var3);
         return var3;
      }
   }

   public static void II1I1l11l1l1ll1I1IIll11() {
      aYq.clear();
      aYr.clear();

      for (DynamicUniformStorage var1 : aYs.values()) {
         ZenithDynamicUniforms.II1Il11l111II11IIl(var1);
      }

      aYs.clear();
      aYt.clear();
      aYu.clear();
      aYv.clear();
      aYw.clear();
   }

   public static List<List<ZenithPostUniforms.II1Il11l111II11IIl>> VOCvi2erlhCT(Identifier var0) {
      MinecraftClient var1 = MinecraftClient.getInstance();
      if (var1 != null && var1.getResourceManager() != null) {
         Identifier var2 = Identifier.of(var0.getNamespace(), "post_effect/" + var0.getPath() + ".json");
         Optional<Resource> var3 = var1.getResourceManager().getResource(var2);
         if (var3.isEmpty()) {
            return List.of();
         } else {
            try {
               ArrayList<List<ZenithPostUniforms.II1Il11l111II11IIl>> var13;
               try (BufferedReader var4 = var3.get().getReader()) {
                  JsonObject var5 = JsonParser.parseReader(var4).getAsJsonObject();
                  JsonArray var6 = var5.getAsJsonArray("passes");
                  if (var6 == null) {
                     return List.of();
                  }

                  ArrayList<List<ZenithPostUniforms.II1Il11l111II11IIl>> var7 = new ArrayList<>(var6.size());

                  for (int var8 = 0; var8 < var6.size(); var8++) {
                     var7.add(BHMBnaCMb(var6.get(var8).getAsJsonObject()));
                  }

                  var13 = var7;
               }

               return var13;
            } catch (Exception var12) {
               return List.of();
            }
         }
      } else {
         return List.of();
      }
   }

   public static List<ZenithPostUniforms.II1Il11l111II11IIl> BHMBnaCMb(JsonObject var0) {
      JsonObject var1 = var0.getAsJsonObject("uniforms");
      if (var1 == null) {
         return List.of();
      } else {
         JsonArray var2 = var1.getAsJsonArray("ZenithPost");
         if (var2 == null) {
            return List.of();
         } else {
            ArrayList<ZenithPostUniforms.II1Il11l111II11IIl> var3 = new ArrayList<>(var2.size());

            for (int var4 = 0; var4 < var2.size(); var4++) {
               JsonObject var5 = var2.get(var4).getAsJsonObject();
               String var6 = var5.get("name").getAsString();
               int var7 = HWOfcbbXz(var5.get("type").getAsString());
               var3.add(new ZenithPostUniforms.II1Il11l111II11IIl(var6, ipdyjj(var6), var7, bjtAOIaih(var5.get("value"), var7)));
            }

            return var3;
         }
      }
   }

   public static int HWOfcbbXz(String var0) {
      return switch (var0) {
         case "vec2", "ivec2" -> 2;
         case "vec3", "ivec3" -> 3;
         case "vec4", "ivec4" -> 4;
         default -> 1;
      };
   }

   public static float[] bjtAOIaih(JsonElement var0, int var1) {
      float[] var2 = new float[var1];
      if (var0 == null) {
         return var2;
      } else {
         if (var0.isJsonArray()) {
            JsonArray var3 = var0.getAsJsonArray();

            for (int var4 = 0; var4 < var1 && var4 < var3.size(); var4++) {
               var2[var4] = var3.get(var4).getAsFloat();
            }
         } else {
            var2[0] = var0.getAsFloat();
         }

         return var2;
      }
   }

   @Environment(EnvType.CLIENT)
   public record II1Il11l111II11IIl(String name, int id, int size, float[] value) {
   }

   @Environment(EnvType.CLIENT)
   public static final class IllI1l1l1 {
      public static final float[] aYF = new float[0];
      public static final byte[] aYG = new byte[0];
      public float[] III11Il1ll1l111I1I = aYF;
      public byte[] aYH = aYG;
      public int count;

      public ZenithPostUniforms.IllI1l1l1 l1IIl11lI(String var1, float var2) {
         int var3 = this.w7JXnGOuZLI0(var1, 1);
         this.III11Il1ll1l111I1I[var3] = var2;
         return this;
      }

      public ZenithPostUniforms.IllI1l1l1 IllI1l1l1(String var1, float var2, float var3) {
         int var4 = this.w7JXnGOuZLI0(var1, 2);
         this.III11Il1ll1l111I1I[var4] = var2;
         this.III11Il1ll1l111I1I[var4 + 1] = var3;
         return this;
      }

      public ZenithPostUniforms.IllI1l1l1 IllI1l1l1(String var1, float var2, float var3, float var4) {
         int var5 = this.w7JXnGOuZLI0(var1, 3);
         this.III11Il1ll1l111I1I[var5] = var2;
         this.III11Il1ll1l111I1I[var5 + 1] = var3;
         this.III11Il1ll1l111I1I[var5 + 2] = var4;
         return this;
      }

      public ZenithPostUniforms.IllI1l1l1 l1I1IlllIlI(String var1, float var2, float var3, float var4, float var5) {
         int var6 = this.w7JXnGOuZLI0(var1, 4);
         this.III11Il1ll1l111I1I[var6] = var2;
         this.III11Il1ll1l111I1I[var6 + 1] = var3;
         this.III11Il1ll1l111I1I[var6 + 2] = var4;
         this.III11Il1ll1l111I1I[var6 + 3] = var5;
         return this;
      }

      public boolean isEmpty() {
         return this.count == 0;
      }

      public int w7JXnGOuZLI0(String var1, int var2) {
         int var3 = ZenithPostUniforms.ipdyjj(var1);
         if (var3 >= this.aYH.length) {
            int var4 = Math.max(var3 + 1, ZenithPostUniforms.aYp.size());
            this.III11Il1ll1l111I1I = Arrays.copyOf(this.III11Il1ll1l111I1I, var4 * 4);
            this.aYH = Arrays.copyOf(this.aYH, var4);
         }

         if (this.aYH[var3] == 0) {
            this.count++;
         }

         this.aYH[var3] = (byte)var2;
         return var3 * 4;
      }

      public int CfGJpO8x(int var1, float[] var2, int var3, int var4) {
         if (var1 >= this.aYH.length) {
            return -1;
         } else {
            byte var5 = this.aYH[var1];
            if (var5 == 0) {
               return -1;
            } else {
               int var6 = Math.min(var5, var4);
               int var7 = var1 * 4;

               for (int var8 = 0; var8 < var6; var8++) {
                  var2[var3 + var8] = this.III11Il1ll1l111I1I[var7 + var8];
               }

               return var6;
            }
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class l1I1IlllIlI {
      public static final int aYB = 4;
      public final int aYC;
      public final float[][] aYD = new float[4][];
      public final ZenithDynamicUniforms.II1Il11l111II11IIl[] aYE = new ZenithDynamicUniforms.II1Il11l111II11IIl[4];
      public int Il1I1ll11IIlIIllI1;

      public l1I1IlllIlI(int[] var1) {
         int var2 = 0;

         for (int var6 : var1) {
            var2 += var6;
         }

         this.aYC = var2;
      }
   }
}
