package radatiz.arwik.utils.render.zenith;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class ZenithPipelineCache {
   public static final String aXP = "core/position_color";
   public static final String aXQ = "core/position_tex_color";
   public static final String aXR = "core/rendertype_lines";
   public static final Map<ZenithPipelineCache.II1Il11l111II11IIl, RenderPipeline> aXS = new ConcurrentHashMap<>();
   public static final ZenithPipelineCache.l1I1IlllIlI[] aXT = new ZenithPipelineCache.l1I1IlllIlI[256];
   public static volatile int l1I11llI1I11I11;
   public static final String[] aXU = new String[]{"Sampler0"};
   public static final String[] aXV = new String[0];
   public static final String aXW = "Sampler0";
   public static final String aXX = "";
   public static final String[] aXY = new String[]{"Sampler0", "Sampler1", "Sampler2", "Sampler3", "Sampler4", "Sampler5", "Sampler6", "Sampler7"};

   public static int Qddmqj2eF5K(String var0, VertexFormat var1, DrawMode var2, ZenithRenderState.IllI1l1l1 var3) {
      int var4 = System.identityHashCode(var0);
      var4 = var4 * 31 + System.identityHashCode(var1);
      var4 = var4 * 31 + System.identityHashCode(var3);
      var4 = var4 * 31 + var2.ordinal();
      return (var4 ^ var4 >>> 16) & aXT.length - 1;
   }

   @Nullable
   public static RenderPipeline YQwgrdoz(
      int var0, int var1, String var2, VertexFormat var3, DrawMode var4, ZenithRenderState.IllI1l1l1 var5, String var6, boolean var7
   ) {
      ZenithPipelineCache.l1I1IlllIlI var8 = aXT[var0];
      return var8 != null
            && var8.generation == var1
            && var8.shader == var2
            && var8.format == var3
            && var8.mode == var4
            && var8.state == var5
            && var8.samplers == var6
            && var8.params == var7
         ? var8.pipeline
         : null;
   }

   public static RenderPipeline l1I1IlllIlI(String var0, VertexFormat var1, DrawMode var2, ZenithRenderState.IllI1l1l1 var3) {
      boolean var4 = WbMu1ZUhOnu3(var1);
      return A8PPZJguWF(var0, var1, var2, var3, var4 ? aXU : aXV, var4 ? "Sampler0" : "");
   }

   public static RenderPipeline II1Il11l111II11IIl(String var0, VertexFormat var1, DrawMode var2, ZenithRenderState.IllI1l1l1 var3, String[] var4) {
      return A8PPZJguWF(var0, var1, var2, var3, var4, String.join(",", var4));
   }

   public static RenderPipeline A8PPZJguWF(String var0, VertexFormat var1, DrawMode var2, ZenithRenderState.IllI1l1l1 var3, String[] var4, String var5) {
      int var6 = l1I11llI1I11I11;
      int var7 = var2 == null ? -1 : Qddmqj2eF5K(var0, var1, var2, var3);
      if (var7 >= 0) {
         RenderPipeline var8 = YQwgrdoz(var7, var6, var0, var1, var2, var3, var5, false);
         if (var8 != null) {
            return var8;
         }
      }

      ZenithPipelineCache.II1Il11l111II11IIl var10 = new ZenithPipelineCache.II1Il11l111II11IIl(var0, var1, var2, var3, var5, false);
      RenderPipeline var9 = aXS.get(var10);
      if (var9 == null) {
         var9 = aXS.computeIfAbsent(var10, var1x -> xEbe0GA(var1x, var4, null, false));
      }

      if (var7 >= 0 && var9 != null) {
         aXT[var7] = new ZenithPipelineCache.l1I1IlllIlI(var6, var0, var1, var2, var3, var5, false, var9);
      }

      return var9;
   }

   @Nullable
   public static RenderPipeline II1Il11l111II11IIl(
      Identifier var0, VertexFormat var1, DrawMode var2, ZenithRenderState.IllI1l1l1 var3, String[] var4, boolean var5
   ) {
      return II1Il11l111II11IIl(var0, var0.toString(), String.join(",", var4), var1, var2, var3, var4, var5);
   }

   @Nullable
   public static RenderPipeline II1Il11l111II11IIl(
      Identifier var0, String var1, String var2, VertexFormat var3, DrawMode var4, ZenithRenderState.IllI1l1l1 var5, String[] var6, boolean var7
   ) {
      int var8 = l1I11llI1I11I11;
      int var9 = var4 == null ? -1 : Qddmqj2eF5K(var1, var3, var4, var5);
      if (var9 >= 0) {
         RenderPipeline var10 = YQwgrdoz(var9, var8, var1, var3, var4, var5, var2, var7);
         if (var10 != null) {
            return var10;
         }
      }

      ZenithPipelineCache.II1Il11l111II11IIl var12 = new ZenithPipelineCache.II1Il11l111II11IIl(var1, var3, var4, var5, var2, var7);
      RenderPipeline var11 = aXS.get(var12);
      if (var11 == null) {
         if (!I1I1lI111lII1(var0)) {
            return null;
         }

         var11 = xEbe0GA(var12, var6, var0, var7);
         aXS.put(var12, var11);
      }

      if (var9 >= 0 && var11 != null) {
         aXT[var9] = new ZenithPipelineCache.l1I1IlllIlI(var8, var1, var3, var4, var5, var2, var7, var11);
      }

      return var11;
   }

   public static RenderPipeline xEbe0GA(ZenithPipelineCache.II1Il11l111II11IIl var0, String[] var1, Identifier var2, boolean var3) {
      Identifier var4;
      Identifier var5;
      if (var2 != null) {
         String var6 = var2.getPath();
         int var7 = var6.lastIndexOf(47);
         var6 = var7 < 0 ? var6 : var6.substring(0, var7);
         var5 = Identifier.of(var2.getNamespace(), var6 + "/fragment");
         Identifier var8 = Identifier.of(var2.getNamespace(), var6 + "/vertex");
         boolean var9 = var0.format().contains(VertexFormatElement.UV0);
         var4 = OoopefktL(var8, ".vsh") ? var8 : Identifier.of(var2.getNamespace(), "core/" + (var9 ? "position_texture_color" : "position_color"));
      } else {
         var4 = Identifier.ofVanilla(var0.shader());
         var5 = var4;
      }

      Builder var12 = RenderPipeline.builder(new Snippet[0])
         .withLocation(Identifier.of("zenith", exNyasUn8Wa(var0)))
         .withVertexShader(var4)
         .withFragmentShader(var5)
         .withVertexFormat(var0.format(), var0.mode())
         .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
         .withUniform("Projection", UniformType.UNIFORM_BUFFER)
         .withCull(var0.state().cull())
         .withDepthTestFunction(var0.state().depthTest())
         .withDepthWrite(var0.state().depthWrite());

      for (String var10 : var1) {
         var12.withSampler(var10);
      }

      if (ozGocEd2hYkp(var4, var5, "minecraft:fog.glsl")) {
         var12.withUniform("Fog", UniformType.UNIFORM_BUFFER);
      }

      if (ozGocEd2hYkp(var4, var5, "minecraft:light.glsl")) {
         var12.withUniform("Lighting", UniformType.UNIFORM_BUFFER);
      }

      if (var3) {
         var12.withUniform("ZenithData", UniformType.UNIFORM_BUFFER);
      }

      BlendFunction var14 = var0.state().lI111Illl111lll1l1I();
      if (var14 != null) {
         var12.withBlend(var14);
      } else {
         var12.withoutBlend();
      }

      return var12.build();
   }

   public static void invalidate() {
      l1I11llI1I11I11++;
      aXS.clear();
      Arrays.fill(aXT, null);
   }

   public static boolean I1I1lI111lII1(Identifier var0) {
      MinecraftClient var1 = MinecraftClient.getInstance();
      if (var1 != null && var1.getShaderLoader() != null) {
         String var2 = var0.getPath();
         int var3 = var2.lastIndexOf(47);
         var2 = var3 < 0 ? var2 : var2.substring(0, var3);
         Identifier var4 = Identifier.of(var0.getNamespace(), var2 + "/fragment");
         return var1.getShaderLoader().getSource(var4, ShaderType.FRAGMENT) != null;
      } else {
         return false;
      }
   }

   public static boolean ozGocEd2hYkp(Identifier var0, Identifier var1, String var2) {
      return c9zbYNc6(var0, ShaderType.VERTEX).contains(var2) || c9zbYNc6(var1, ShaderType.FRAGMENT).contains(var2);
   }

   public static String c9zbYNc6(Identifier var0, ShaderType var1) {
      MinecraftClient var2 = MinecraftClient.getInstance();
      if (var2 != null && var2.getShaderLoader() != null) {
         String var3 = var2.getShaderLoader().getSource(var0, var1);
         return var3 == null ? "" : var3;
      } else {
         return "";
      }
   }

   public static boolean OoopefktL(Identifier var0, String var1) {
      MinecraftClient var2 = MinecraftClient.getInstance();
      return var2 != null && var2.getResourceManager() != null
         ? var2.getResourceManager().getResource(Identifier.of(var0.getNamespace(), "shaders/" + var0.getPath() + var1)).isPresent()
         : false;
   }

   public static String exNyasUn8Wa(ZenithPipelineCache.II1Il11l111II11IIl var0) {
      String var1 = var0.shader().replace(':', '_').replace('/', '_').toLowerCase(Locale.ROOT);
      return "pipeline/" + var1 + "_" + Integer.toHexString(var0.hashCode() & 2147483647);
   }

   public static String[] l1I1IlllIlI(VertexFormat var0) {
      return WbMu1ZUhOnu3(var0) ? new String[]{"Sampler0"} : new String[0];
   }

   public static boolean WbMu1ZUhOnu3(VertexFormat var0) {
      return var0 == VertexFormats.POSITION_TEXTURE_COLOR || var0 == VertexFormats.POSITION_TEXTURE || var0 == VertexFormats.POSITION_TEXTURE_COLOR_LIGHT;
   }

   public static String II1Il11l111II11IIl(VertexFormat var0, DrawMode var1) {
      if (var1 != DrawMode.LINES && var1 != DrawMode.DEBUG_LINE_STRIP) {
         return var0 != VertexFormats.POSITION_TEXTURE_COLOR && var0 != VertexFormats.POSITION_TEXTURE ? "core/position_color" : "core/position_tex_color";
      } else {
         return var0 == VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH ? "core/rendertype_lines" : "core/position_color";
      }
   }

   @Environment(EnvType.CLIENT)
   public record II1Il11l111II11IIl(String shader, VertexFormat format, DrawMode mode, ZenithRenderState.IllI1l1l1 state, String samplers, boolean params) {
   }

   @Environment(EnvType.CLIENT)
   public record l1I1IlllIlI(
      int generation,
      String shader,
      VertexFormat format,
      DrawMode mode,
      ZenithRenderState.IllI1l1l1 state,
      String samplers,
      boolean params,
      RenderPipeline pipeline
   ) {
   }
}
