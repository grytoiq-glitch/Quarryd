package radatiz.arwik.utils.render.zenith;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.DynamicUniformStorage;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public abstract class ZenithCustomShader {
   public static final Map<String, Integer> aYI = Map.of("float", 1, "int", 1, "vec2", 2, "ivec2", 2, "vec3", 3, "ivec3", 3, "vec4", 4, "ivec4", 4, "mat4", 16);
   public static final Set<String> aYJ = Set.of("ModelViewMat", "ProjMat", "ColorModulator", "TextureMat", "ModelOffset");
   public final Identifier aYK;
   public final VertexFormat aYL;
   public final Map<String, float[]> aYM = new HashMap<>();
   public final Map<String, ZenithUniformHandle> aYN = new HashMap<>();
   public final String[] aYO;
   public Map<String, Integer> aYP = new LinkedHashMap<>();
   public boolean aYQ;
   public final Set<String> aYR = new HashSet<>();
   public int[] aYS = new int[0];
   public int[] aYT = new int[0];
   public float[][] aYU = new float[0][];
   public Map<String, Integer> aYV = new HashMap<>();
   public float[] aYW = new float[0];
   public int aYX;
   @Nullable
   public ZenithDynamicUniforms.II1Il11l111II11IIl aYY;
   public int aYZ = -1;
   public boolean dirty = true;
   @Nullable
   public GpuBufferSlice aZa;
   public int aZb;
   public final String aZc;
   public String aZd;
   @Nullable
   public DynamicUniformStorage<ZenithDynamicUniforms.II1Il11l111II11IIl> aZe;
   public int aZf;
   @Nullable
   public String[] aZg;
   @Nullable
   public String aZh;

   public ZenithCustomShader(Identifier var1, VertexFormat var2, String[] var3) {
      this.aYK = var1;
      this.aYL = var2;
      this.aYO = var3;
      this.aZc = var1.toString();
      this.aZd = String.join(",", var3);
   }

   public Identifier IIll1III11Il() {
      return this.aYK;
   }

   public VertexFormat IllIlIIIIIII1IllllIl() {
      return this.aYL;
   }

   public ZenithUniformHandle l1l11Il1l11IlllIIllI(String var1) {
      ZenithUniformHandle var2 = this.aYN.get(var1);
      if (var2 == null) {
         var2 = new ZenithUniformHandle(this, var1);
         this.aYN.put(var1, var2);
      }

      return var2;
   }

   public void II1Il11l111II11IIl(String var1, float[] var2) {
      this.aYM.put(var1, var2);
      Integer var3 = this.aYV.get(var1);
      if (var3 != null) {
         this.aYU[var3] = var2;
      }

      this.dirty = true;
   }

   public void markDirty() {
      this.dirty = true;
   }

   public boolean llIllIlIIIlIl1I1l1l(String var1) {
      this.NMqsvoJqnFR();
      return this.aYP.containsKey(var1);
   }

   public RenderPipeline II1Il11l111II11IIl(VertexFormat var1, DrawMode var2, ZenithRenderState.IllI1l1l1 var3) {
      this.NMqsvoJqnFR();
      return ZenithPipelineCache.II1Il11l111II11IIl(this.aYK, this.aZc, this.aZd, var1, var2, var3, this.aZg != null ? this.aZg : this.aYO, !this.aYP.isEmpty());
   }

   @Nullable
   public GpuBufferSlice IlIlII1ll1lII1I() {
      this.NMqsvoJqnFR();
      if (this.aYP.isEmpty()) {
         return null;
      } else {
         boolean var1 = ZenithDynamicUniforms.aZA;
         ZenithDynamicUniforms.II1Il11l111II11IIl var2 = this.aYY;
         if (!var1 || this.dirty || var2 == null) {
            if (this.aYM.size() != this.aYZ) {
               this.YvjmNa();
               this.aYZ = this.aYM.size();
            }

            int[] var3 = this.aYS;
            float[] var4 = this.aYW;

            for (int var5 = 0; var5 < var3.length; var5++) {
               float[] var6 = this.aYU[var5];
               int var7 = var3[var5];
               int var8 = this.aYT[var5];
               int var9 = var6 == null ? 0 : Math.min(var6.length, var7);
               if (var9 > 0) {
                  System.arraycopy(var6, 0, var4, var8, var9);
               }

               for (int var10 = var9; var10 < var7; var10++) {
                  var4[var8 + var10] = 0.0F;
               }
            }

            if (var2 == null || !var2.II1Il11l111II11IIl(var3, var4)) {
               var2 = new ZenithDynamicUniforms.II1Il11l111II11IIl((float[])var4.clone(), var3);
               this.aYY = var2;
               this.aZa = null;
            }

            this.dirty = false;
         }

         int var11 = ZenithDynamicUniforms.l1l1lIIIIIIll1lllI11I1l1I();
         if (var1 && this.aZa != null && this.aZb == var11) {
            return this.aZa;
         } else {
            GpuBufferSlice var12 = this.mtWBkmLNC().write(var2);
            this.aZa = var12;
            this.aZb = var11;
            return var12;
         }
      }
   }

   public void YvjmNa() {
      for (String var2 : this.aYM.keySet()) {
         if (!this.aYP.containsKey(var2) && this.aYR.add(var2)) {
            LogUtils.getLogger().warn("Zenith: в блоке {} шейдера {} нет поля {} — значение никуда не попадёт", new Object[]{"ZenithData", this.aYK, var2});
         }
      }
   }

   public void II1Il11l111II11IIl(RenderPass var1, @Nullable GpuBufferSlice var2) {
      if (var2 != null) {
         var1.setUniform("ZenithData", var2);
      }
   }

   public DynamicUniformStorage<ZenithDynamicUniforms.II1Il11l111II11IIl> mtWBkmLNC() {
      int var1 = this.aYX;
      if (this.aZe == null || this.aZf != var1) {
         if (this.aZe != null) {
            ZenithDynamicUniforms.II1Il11l111II11IIl(this.aZe);
         }

         this.aZf = var1;
         this.aZe = ZenithDynamicUniforms.l11lllllIIIIIII1II1llI1II("zenith ZenithData " + this.aYK, var1);
      }

      return this.aZe;
   }

   public void I11l11IlIIl11lIIII() {
      this.aYQ = false;
      this.NMqsvoJqnFR();
   }

   public void NMqsvoJqnFR() {
      if (!this.aYQ) {
         MinecraftClient var1 = MinecraftClient.getInstance();
         if (var1 != null && var1.getShaderLoader() != null) {
            this.aYP = new LinkedHashMap<>();
            this.aZg = null;
            this.KJtT8tPU(var1);
            this.aZd = String.join(",", this.aZg != null ? this.aZg : this.aYO);
            this.aYQ = this.LHcNxjmDb(var1);
            this.AZYJRm();
         }
      }
   }

   public void AZYJRm() {
      int var1 = this.aYP.size();
      int[] var2 = new int[var1];
      int[] var3 = new int[var1];
      float[][] var4 = new float[var1][];
      HashMap<String, Integer> var5 = new HashMap<>();
      int var6 = 0;
      int var7 = 0;

      for (Entry var9 : this.aYP.entrySet()) {
         var2[var7] = (Integer)var9.getValue();
         var3[var7] = var6;
         var4[var7] = this.aYM.get(var9.getKey());
         var5.put((String)var9.getKey(), var7);
         var6 += var2[var7];
         var7++;
      }

      this.aYS = var2;
      this.aYT = var3;
      this.aYU = var4;
      this.aYV = var5;
      this.aYW = new float[var6];
      this.aYX = var1 == 0 ? 0 : ZenithDynamicUniforms.I1lIIII1III1lIlIl1l(var2);
      this.aYY = null;
      this.aZa = null;
      this.dirty = true;
      this.aYZ = -1;
   }

   public boolean LHcNxjmDb(MinecraftClient var1) {
      String var2 = this.Idvn9J(var1, "fragment", ShaderType.FRAGMENT);
      Map<String, Integer> var3 = DjtLheHUGGCC(var2);
      String var4 = null;
      if (var3.isEmpty()) {
         var4 = this.Idvn9J(var1, "vertex", ShaderType.VERTEX);
         var3 = DjtLheHUGGCC(var4);
      }

      this.aYP.putAll(var3);
      return var2 != null || var4 != null;
   }

   @Nullable
   public String Idvn9J(MinecraftClient var1, String var2, ShaderType var3) {
      String var4 = this.aYK.getPath();
      int var5 = var4.lastIndexOf(47);
      String var6 = var5 < 0 ? var4 : var4.substring(0, var5);
      return var1.getShaderLoader().getSource(Identifier.of(this.aYK.getNamespace(), var6 + "/" + var2), var3);
   }

   public static Map<String, Integer> DjtLheHUGGCC(@Nullable String var0) {
      LinkedHashMap<String, Integer> var1 = new LinkedHashMap<>();
      if (var0 == null) {
         return var1;
      } else {
         int var2 = var0.indexOf("uniform ZenithData");
         if (var2 < 0) {
            return var1;
         } else {
            int var3 = var0.indexOf(123, var2);
            int var4 = var0.indexOf(125, var3);
            if (var3 >= 0 && var4 >= 0) {
               for (String var8 : var0.substring(var3 + 1, var4).split(";")) {
                  ArrayList<String> var9 = new ArrayList<>();
                  StringTokenizer var10 = new StringTokenizer(var8);

                  while (var10.hasMoreTokens()) {
                     var9.add(var10.nextToken());
                  }

                  if (var9.size() >= 2) {
                     Integer var11 = aYI.get(var9.get(var9.size() - 2));
                     if (var11 != null) {
                        var1.put(var9.get(var9.size() - 1), var11);
                     }
                  }
               }

               return CGqLZFgY(var0, var1);
            } else {
               return var1;
            }
         }
      }
   }

   public static Map<String, Integer> CGqLZFgY(String var0, Map<String, Integer> var1) {
      LinkedHashMap<String, Integer> var2 = new LinkedHashMap<>();

      for (Entry var4 : var1.entrySet()) {
         String var5 = (String)var4.getKey();

         for (String var7 : var0.lines().toList()) {
            String var8 = var7.trim();
            if (var8.startsWith("#define ")) {
               StringTokenizer var9 = new StringTokenizer(var8);
               var9.nextToken();
               if (var9.countTokens() >= 2) {
                  String var10 = var9.nextToken();
                  String var11 = var9.nextToken();
                  if (var11.equals(var5 + ".xyz") || var11.equals(var5 + ".rgb")) {
                     var5 = var10;
                     break;
                  }
               }
            }
         }

         var2.put(var5, (Integer)var4.getValue());
      }

      return var2;
   }

   public void KJtT8tPU(MinecraftClient var1) {
      if (var1.getResourceManager() != null) {
         Identifier var2 = Identifier.of(this.aYK.getNamespace(), "shaders/" + this.aYK.getPath() + ".json");
         Optional<Resource> var3 = var1.getResourceManager().getResource(var2);
         if (!var3.isEmpty()) {
            try (BufferedReader var4 = var3.get().getReader()) {
               JsonObject var5 = JsonParser.parseReader(var4).getAsJsonObject();
               JsonArray var6 = var5.getAsJsonArray("samplers");
               if (var6 != null) {
                  String[] var7 = new String[var6.size()];

                  for (int var8 = 0; var8 < var7.length; var8++) {
                     var7[var8] = var6.get(var8).getAsJsonObject().get("name").getAsString();
                  }

                  this.aZg = var7;
                  return;
               }

               return;
            } catch (Exception var111) {
               this.aZh = "не удалось прочитать сэмплеры " + var2 + ": " + var111.getMessage();
            }
         }
      }
   }
}
