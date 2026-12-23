package radatiz.arwik.utils.render.zenith;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.ShapeIndexBuffer;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import com.mojang.blaze3d.vertex.VertexFormat.IndexType;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GpuDeviceInfo;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.ScissorState;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.ProjectionMatrix2;
import net.minecraft.client.render.BuiltBuffer.DrawParameters;
import net.minecraft.client.util.Window;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class ZenithImmediateDraw {
   public static final Matrix4f aVH = new Matrix4f();
   public static final Vector3f aVI = new Vector3f();
   public static final Vector4f aVJ = new Vector4f();
   @Nullable
   public static ZenithCustomShader aVK;
   @Nullable
   public static Framebuffer aVL;
   public static int aVM;
   @Nullable
   public static ProjectionMatrix2 aVN;
   public static ZenithImmediateDraw.l1I1IlllIlI aVO = ZenithImmediateDraw.l1I1IlllIlI.DEFAULT;
   public static float aVP;
   public static float aVQ;
   @Nullable
   public static ZenithProjBuffer aVR;
   @Nullable
   public static ProjectionMatrix2 aVS;
   public static final Matrix4f aVT = new Matrix4f().setTranslation(0.0F, 0.0F, -11000.0F);
   public static final boolean aVU = !"false".equalsIgnoreCase(System.getProperty("zenith.immediate.batch"));
   public static final boolean aVV = aVU && !"false".equalsIgnoreCase(System.getProperty("zenith.immediate.batch3d"));
   public static final boolean aVW = !"false".equalsIgnoreCase(System.getProperty("zenith.immediate.merge"));
   public static final boolean aVX = !"false".equalsIgnoreCase(System.getProperty("zenith.immediate.statediff"));
   public static final int aVY = 512;
   public static final int aVZ = 8;
   public static final int aWa = 4194304;
   public static final ArrayList<ZenithImmediateDraw.II1Il11l111II11IIl> aWb = new ArrayList<>();
   public static final Reference2ObjectOpenHashMap<VertexFormat, ZenithImmediateDraw.IllI1l1l1> aWc = new Reference2ObjectOpenHashMap();
   public static final ArrayList<ZenithImmediateDraw.IllI1l1l1> aWd = new ArrayList<>();
   public static final DrawMode[] aWe = DrawMode.values();
   public static final int[] aWf = new int[aWe.length];
   public static final GpuBuffer[] aWg = new GpuBuffer[aWe.length];
   public static final IndexType[] aWh = new IndexType[aWe.length];
   public static int akf;
   @Nullable
   public static GpuTextureView aWi;
   @Nullable
   public static GpuTextureView aWj;
   public static boolean IlI1lll1IlIIl11ll;
   public static boolean aWk;
   public static boolean aWl;
   public static final GpuTextureView[] aWm = new GpuTextureView[8];
   public static final GpuSampler[] aWn = new GpuSampler[8];
   public static int aR;
   @Nullable
   public static GpuBufferSlice aWo;
   public static int aWp;
   public static int aWq;
   public static int aWr;
   public static int aWs;
   public static int aWt;
   @Nullable
   public static GpuBufferSlice aWu;
   public static int aWv;
   public static int aWw;
   public static int aWx;
   public static int aWy;
   public static int aWz;
   public static final Matrix4f aWA = new Matrix4f();

   public static void lll111Il1IIIl() {
      aVM++;
      ZenithRenderState.llIl11l1111lI11IlIl();
   }

   public static void Il111Ill1IIIl() {
      if (aVM > 0) {
         if (aVM == 1) {
            flush();
         }

         aVM--;
      }
   }

   public static boolean I111l1IlIII1IIlIl1ll1I1Il11l() {
      return aVM > 0;
   }

   public static void Illll1l1l1Il(Runnable var0) {
      if (aVM <= 0) {
         var0.run();
      } else {
         RenderSystem.backupProjectionMatrix();
         RenderSystem.setProjectionMatrix(lIlIII11l1l1lllI111(), ProjectionType.ORTHOGRAPHIC);
         RenderSystem.getModelViewStack().pushMatrix().set(aVT);

         try {
            var0.run();
         } finally {
            RenderSystem.getModelViewStack().popMatrix();
            RenderSystem.restoreProjectionMatrix();
         }
      }
   }

   public static int l111llllllI1() {
      flush();
      int var0 = aVM;
      aVM = 0;
      return var0;
   }

   public static void lIllIlIIlIlIl1I(int var0) {
      aVM = var0;
   }

   public static void III1IIl1ll1II1IIllllI11IIll11l() {
      aWo = null;
      aWu = null;
      flush();
      aVM = 0;
      aVO = ZenithImmediateDraw.l1I1IlllIlI.DEFAULT;
      RenderSystem.disableScissorForRenderTypeDraws();
      int var0 = 0;

      for (int var1 = aWd.size(); var0 < var1; var0++) {
         aWd.get(var0).aXh = 0L;
      }
   }

   public static void lIIl1llIlI1I11Il1I1Illll(float var0, float var1) {
      aVO = ZenithImmediateDraw.l1I1IlllIlI.PIXEL;
      aVP = Math.max(1.0F, var0);
      aVQ = Math.max(1.0F, var1);
   }

   public static void Il1II1I11IIlIII1I1IIIllII() {
      aVO = ZenithImmediateDraw.l1I1IlllIlI.NDC;
   }

   public static void II1Il11l111II11IIl(@Nullable ZenithCustomShader var0) {
      aVK = var0;
   }

   public static void l11lIlIIll1III1(@Nullable Framebuffer var0) {
      aVL = var0;
   }

   @Nullable
   public static Framebuffer I1lI1lI1l1111llI1IIlI1l1I() {
      flush();
      Framebuffer var0 = aVL;
      aVL = null;
      return var0;
   }

   @Nullable
   public static ZenithCustomShader lI1Ill11lIIlI11II1l11l1I11llll() {
      return aVK;
   }

   public static void II1Il11l111II11IIl(BuiltBuffer var0) {
      if (var0 != null) {
         if (!RenderSystem.isOnRenderThread()) {
            var0.close();
         } else {
            ZenithCustomShader var1 = aVK;
            aVK = null;
            ZenithImmediateDraw.l1I1IlllIlI var2 = aVO;
            aVO = ZenithImmediateDraw.l1I1IlllIlI.DEFAULT;
            Framebuffer var3 = aVL;
            aVL = null;
            String var4 = ZenithRenderState.IIlll1lI1111llll();
            ZenithRenderState.lI1IlI11I1lIII1l11llIllI11l1I();
            BuiltBuffer var5 = var0;

            label57: {
               try {
                  DrawParameters var6 = var0.getDrawParameters();
                  if (var6.indexCount() != 0) {
                     ZVuQo4Ocz(
                        var1, var2, var3, var4, var0.getBuffer(), var0.getSortedBuffer(), var6.format(), var6.mode(), var6.indexCount(), var6.indexType()
                     );
                     break label57;
                  }
               } catch (Throwable var91) {
                  if (var0 != null) {
                     try {
                        var5.close();
                     } catch (Throwable var8) {
                        var91.addSuppressed(var8);
                     }
                  }

                  throw var91;
               }

               if (var0 != null) {
                  var0.close();
               }

               return;
            }

            if (var0 != null) {
               var0.close();
            }

            return;
         }
      }
   }

   public static void II1Il11l111II11IIl(ByteBuffer var0, VertexFormat var1, DrawMode var2, int var3) {
      if (RenderSystem.isOnRenderThread()) {
         ZenithCustomShader var4 = aVK;
         aVK = null;
         ZenithImmediateDraw.l1I1IlllIlI var5 = aVO;
         aVO = ZenithImmediateDraw.l1I1IlllIlI.DEFAULT;
         Framebuffer var6 = aVL;
         aVL = null;
         String var7 = ZenithRenderState.IIlll1lI1111llll();
         ZenithRenderState.lI1IlI11I1lIII1l11llIllI11l1I();
         if (var0 != null && var3 != 0) {
            ZVuQo4Ocz(var4, var5, var6, var7, var0, null, var1, var2, var3, null);
         }
      }
   }

   public static void ZVuQo4Ocz(
      @Nullable ZenithCustomShader var0,
      ZenithImmediateDraw.l1I1IlllIlI var1,
      @Nullable Framebuffer var2,
      @Nullable String var3,
      ByteBuffer var4,
      @Nullable ByteBuffer var5,
      VertexFormat var6,
      DrawMode var7,
      int var8,
      @Nullable IndexType var9
   ) {
      boolean var10 = var1 != ZenithImmediateDraw.l1I1IlllIlI.DEFAULT || aVM > 0;
      Framebuffer var11 = var2 != null ? var2 : MinecraftClient.getInstance().getFramebuffer();
      ZenithRenderState.IllI1l1l1 var12 = ZenithRenderState.l1I1IIIllII1IlII1lII();
      if (var10) {
         boolean var13 = var1 == ZenithImmediateDraw.l1I1IlllIlI.DEFAULT && ZenithRenderState.l1I1Il1ll1l11() && var11.useDepthAttachment;
         var12 = var13 ? var12.l11lIl1lllIlI1lII1lI() : var12.I11I11lI1111ll111();
      }

      RenderPipeline var33 = var0 != null
         ? var0.II1Il11l111II11IIl(var6, var7, var12)
         : ZenithPipelineCache.l1I1IlllIlI(var3 != null ? var3 : ZenithPipelineCache.II1Il11l111II11IIl(var6, var7), var6, var7, var12);
      if (var33 == null) {
         aR++;
      } else {
         GpuTextureView var14 = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : var11.getColorAttachmentView();
         GpuTextureView var15 = var11.useDepthAttachment
            ? (RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : var11.getDepthAttachmentView())
            : null;
         if (aVU && var1 == ZenithImmediateDraw.l1I1IlllIlI.DEFAULT && var5 == null && var14 != null) {
            boolean var16 = aVM <= 0;
            if ((!var16 || IWAQqXpjh2Oz(var33)) && Ht1A4a8M(var4, var7, var8, var33, var0, var14, var15, var16)) {
               return;
            }
         }

         flush();
         GpuBuffer var34 = var33.getVertexFormat().uploadImmediateVertexBuffer(var4);
         GpuBuffer var17;
         IndexType var18;
         if (var5 == null) {
            ShapeIndexBuffer var19 = RenderSystem.getSequentialBuffer(var7);
            var17 = var19.getIndexBuffer(var8);
            var18 = var19.getIndexType();
         } else {
            var17 = var33.getVertexFormat().uploadImmediateIndexBuffer(var5);
            var18 = var9;
         }
         GpuBufferSlice var35 = switch (var1) {
            case DEFAULT -> aVM > 0 ? EICwtsXRh() : OG3XRc2ghuH();
            case PIXEL -> EICwtsXRh();
            case NDC -> RenderSystem.getDynamicUniforms()
               .write(
                  aVH,
                  aVJ.set(
                     ZenithRenderState.lI11ll1l1111l1II(),
                     ZenithRenderState.Illl1l1IlIlIIlI1I1I1lllI1ll111(),
                     ZenithRenderState.Ill1lI11l1l1IIlIII1ll1II1I(),
                     ZenithRenderState.l11lI1IIIII11l1II1I1l1l1I1()
                  ),
                  aVI,
                  aVH
               );
         };
         if (var10) {
            RenderSystem.backupProjectionMatrix();
            RenderSystem.setProjectionMatrix(qfRfhTDWjFl(var1), ProjectionType.ORTHOGRAPHIC);
         }

         try {
            GpuBufferSlice var20 = var0 != null ? var0.IlIlII1ll1lII1I() : null;
            CommandEncoder var21 = RenderSystem.getDevice().createCommandEncoder();
            RenderPass var22 = var21.createRenderPass(() -> "Zenith immediate", var14, OptionalInt.empty(), var15, OptionalDouble.empty());

            try {
               var22.setPipeline(var33);
               ScissorState var23 = RenderSystem.getScissorStateForRenderTypeDraws();
               if (var23.isEnabled()) {
                  var22.enableScissor(var23.getX(), var23.getY(), var23.getWidth(), var23.getHeight());
               }

               RenderSystem.bindDefaultUniforms(var22);
               var22.setUniform("DynamicTransforms", var35);
               if (var0 != null) {
                  var0.II1Il11l111II11IIl(var22, var20);
               }

               Bc7rxA9(var22, var33);
               var22.setVertexBuffer(0, var34);
               var22.setIndexBuffer(var17, var18);
               var22.drawIndexed(0, 0, var8, 1);
            } catch (Throwable var30) {
               if (var22 != null) {
                  try {
                     var22.close();
                  } catch (Throwable var29) {
                     var30.addSuppressed(var29);
                  }
               }

               throw var30;
            }

            if (var22 != null) {
               var22.close();
            }
         } finally {
            if (var10) {
               RenderSystem.restoreProjectionMatrix();
            }
         }
      }
   }

   public static boolean IWAQqXpjh2Oz(RenderPipeline var0) {
      return aVV && (!var0.isWriteDepth() || var0.getDepthTestFunction() == DepthTestFunction.NO_DEPTH_TEST);
   }

   public static ZenithImmediateDraw.IllI1l1l1 Y0WXIN(VertexFormat var0) {
      ZenithImmediateDraw.IllI1l1l1 var1 = (ZenithImmediateDraw.IllI1l1l1)aWc.get(var0);
      if (var1 == null) {
         var1 = new ZenithImmediateDraw.IllI1l1l1(var0);
         aWc.put(var0, var1);
         aWd.add(var1);
      }

      return var1;
   }

   public static boolean Ht1A4a8M(
      ByteBuffer var0,
      DrawMode var1,
      int var2,
      RenderPipeline var3,
      @Nullable ZenithCustomShader var4,
      GpuTextureView var5,
      @Nullable GpuTextureView var6,
      boolean var7
   ) {
      if (!IlI1lll1IlIIl11ll && !aWk) {
         GpuBufferSlice var8 = null;
         if (var7) {
            var8 = RenderSystem.getProjectionMatrixBuffer();
            if (var8 == null) {
               return false;
            }
         }

         if (akf > 0 && (aWi != var5 || aWj != var6)) {
            flush();
         }

         aWk = true;

         try {
            if (akf == aWb.size()) {
               aWb.add(new ZenithImmediateDraw.II1Il11l111II11IIl());
            }

            ZenithImmediateDraw.II1Il11l111II11IIl var9 = aWb.get(akf);
            ZenithImmediateDraw.IllI1l1l1 var10 = Y0WXIN(var3.getVertexFormat());
            var9.aWC = var3;
            var9.aWD = var10;
            var9.aWE = var1;
            var9.aWH = var2;
            var9.aWI = var8;
            var9.aWJ = var7 ? OG3XRc2ghuH() : EICwtsXRh();
            var9.aWK = RenderSystem.getShaderFog();
            var9.aWL = RenderSystem.getGlobalSettingsUniform();
            var9.aWM = RenderSystem.getShaderLights();
            var9.aWN = var4;
            var9.aWO = var4 != null ? var4.IlIlII1ll1lII1I() : null;
            ScissorState var11 = RenderSystem.getScissorStateForRenderTypeDraws();
            var9.aWP = var11.isEnabled();
            if (var9.aWP) {
               var9.aWQ = var11.getX();
               var9.aWR = var11.getY();
               var9.aWS = var11.getWidth();
               var9.aWT = var11.getHeight();
            }

            int var12 = 0;

            for (int var13 = 0; var13 < 8; var13++) {
               GpuTextureView var14 = ZenithRenderState.Ill11lI1lIlllIl(var13);
               if (var14 != null && var3.getSamplers().contains(ZenithPipelineCache.aXY[var13])) {
                  var9.aWV[var12] = var13;
                  var9.aWW[var12] = var14;
                  var9.aWX[var12] = ZenithRenderState.II1lIIlIII1(var13);
                  var12++;
               }
            }

            var9.aWU = var12;
            int var19 = var0.remaining();
            int var20 = var19 / var10.aXe;
            ZenithImmediateDraw.II1Il11l111II11IIl var15 = akf > 0 ? aWb.get(akf - 1) : null;
            if (var15 != null && fHvQLhHm(var15, var9, var20, var19)) {
               var10.l1lll11l1l(var0);
               var15.aWG += var20;
               var15.aWH += var2;
               var9.clear();
            } else {
               var9.aWG = var20;
               var9.aWF = var10.l1lll11l1l(var0);
               aWi = var5;
               aWj = var6;
               akf++;
            }

            if (!var7) {
               aWl = true;
            }
         } finally {
            aWk = false;
         }

         if (akf >= 512) {
            flush();
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean fHvQLhHm(ZenithImmediateDraw.II1Il11l111II11IIl var0, ZenithImmediateDraw.II1Il11l111II11IIl var1, int var2, int var3) {
      if (aVW && var0.aWC == var1.aWC && var0.aWD == var1.aWD && var0.aWE == var1.aWE) {
         ZenithImmediateDraw.IllI1l1l1 var4 = var1.aWD;
         if (var3 == var2 * var4.aXe && (long)var0.aWH + var1.aWH <= 4194304L) {
            switch (var1.aWE) {
               case QUADS:
               case LINES:
                  if ((var2 & 3) != 0 || var1.aWH != var2 / 4 * 6 || (var0.aWG & 3) != 0 || var0.aWH != var0.aWG / 4 * 6) {
                     return false;
                  }
                  break;
               case TRIANGLES:
                  if (var1.aWH != var2 || var0.aWH != var0.aWG) {
                     return false;
                  }
                  break;
               default:
                  return false;
            }

            if (var4.Il1I1ll11IIlIIllI1 != (var0.aWF + var0.aWG) * var4.aXe) {
               return false;
            } else if (var0.aWN != var1.aWN
               || !eBtsY2(var0.aWO, var1.aWO)
               || !eBtsY2(var0.aWI, var1.aWI)
               || !eBtsY2(var0.aWJ, var1.aWJ)
               || !eBtsY2(var0.aWK, var1.aWK)
               || var0.aWL != var1.aWL
               || !eBtsY2(var0.aWM, var1.aWM)) {
               return false;
            } else if (var0.aWP != var1.aWP || var1.aWP && (var0.aWQ != var1.aWQ || var0.aWR != var1.aWR || var0.aWS != var1.aWS || var0.aWT != var1.aWT)) {
               return false;
            } else if (var0.aWU != var1.aWU) {
               return false;
            } else {
               for (int var5 = 0; var5 < var1.aWU; var5++) {
                  if (var0.aWV[var5] != var1.aWV[var5] || var0.aWW[var5] != var1.aWW[var5] || var0.aWX[var5] != var1.aWX[var5]) {
                     return false;
                  }
               }

               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean eBtsY2(@Nullable GpuBufferSlice var0, @Nullable GpuBufferSlice var1) {
      return var0 == var1 || var0 != null && var1 != null && var0.buffer() == var1.buffer() && var0.offset() == var1.offset() && var0.length() == var1.length();
   }

   public static int lII11lIIlI1l111IlIlI1llllI() {
      return aR;
   }

   public static void lIllI11Ill111Il111I1lll() {
      if (akf != 0 && !IlI1lll1IlIIl11ll && !aWk && RenderSystem.isOnRenderThread()) {
         int var0 = GlStateManager.getFrameBuffer(36008);
         int var1 = GlStateManager.getFrameBuffer(36009);
         flush();
         if (var0 == var1) {
            GlStateManager._glBindFramebuffer(36160, var0);
         } else {
            GlStateManager._glBindFramebuffer(36008, var0);
            GlStateManager._glBindFramebuffer(36009, var1);
         }
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void flush() {
      if (akf != 0 && !IlI1lll1IlIIl11ll && RenderSystem.isOnRenderThread()) {
         IlI1lll1IlIIl11ll = true;
         int var0 = akf;
         boolean var26 = false;
         boolean var28 = false /* VF: Semaphore variable */;

         label596: {
            try {
               var28 = true;
               var26 = true;
               GpuDevice var361 = RenderSystem.getDevice();
               CommandEncoder var42 = var361.createCommandEncoder();

               for (int var40 = 0; var40 < var0; var40++) {
                  ZenithImmediateDraw.II1Il11l111II11IIl var4x = aWb.get(var40);
                  int var5 = var4x.aWE.ordinal();
                  aWf[var5] = Math.max(aWf[var5], var4x.aWH);
               }

               for (int var39 = 0; var39 < aWe.length; var39++) {
                  if (aWf[var39] > 0) {
                     ShapeIndexBuffer var42x = RenderSystem.getSequentialBuffer(aWe[var39]);
                     aWg[var39] = var42x.getIndexBuffer(aWf[var39]);
                     aWh[var39] = var42x.getIndexType();
                  }
               }

               int var40 = 0;

               for (int var43 = aWd.size(); var40 < var43; var40++) {
                  ZenithImmediateDraw.IllI1l1l1 var45 = aWd.get(var40);
                  if (var45.Il1I1ll11IIlIIllI1 > 0) {
                     var45.II1Il11l111II11IIl(var361, var42);
                  }
               }

               GpuBufferSlice var41 = aWl ? lIlIII11l1l1lllI111() : null;
               RenderPass var44 = var42.createRenderPass(() -> "Zenith immediate batch", aWi, OptionalInt.empty(), aWj, OptionalDouble.empty());

               try {
                  RenderPipeline var46 = null;
                  GpuBufferSlice var6 = null;
                  GpuBufferSlice var7 = null;
                  GpuBuffer var8 = null;
                  GpuBufferSlice var9 = null;
                  GpuBufferSlice var10 = null;
                  GpuBufferSlice var11 = null;

                  for (int var12 = 0; var12 < var0; var12++) {
                     ZenithImmediateDraw.II1Il11l111II11IIl var13 = aWb.get(var12);
                     if (!aVX || var13.aWC != var46) {
                        var44.setPipeline(var13.aWC);
                        var46 = var13.aWC;
                     }

                     if (var13.aWP) {
                        var44.enableScissor(var13.aWQ, var13.aWR, var13.aWS, var13.aWT);
                     } else {
                        var44.disableScissor();
                     }

                     GpuBufferSlice var14 = var13.aWI != null ? var13.aWI : var41;
                     if (var14 != null && (!aVX || !eBtsY2(var14, var6))) {
                        var44.setUniform("Projection", var14);
                        var6 = var14;
                     }

                     if (var13.aWK != null && (!aVX || !eBtsY2(var13.aWK, var7))) {
                        var44.setUniform("Fog", var13.aWK);
                        var7 = var13.aWK;
                     }

                     if (var13.aWL != null && (!aVX || var13.aWL != var8)) {
                        var44.setUniform("Globals", var13.aWL);
                        var8 = var13.aWL;
                     }

                     if (var13.aWM != null && (!aVX || !eBtsY2(var13.aWM, var9))) {
                        var44.setUniform("Lighting", var13.aWM);
                        var9 = var13.aWM;
                     }

                     if (!aVX || !eBtsY2(var13.aWJ, var10)) {
                        var44.setUniform("DynamicTransforms", var13.aWJ);
                        var10 = var13.aWJ;
                     }

                     if (var13.aWN != null && var13.aWO != null && (!aVX || !eBtsY2(var13.aWO, var11))) {
                        var13.aWN.II1Il11l111II11IIl(var44, var13.aWO);
                        var11 = var13.aWO;
                     }

                     for (int var15 = 0; var15 < var13.aWU; var15++) {
                        int var16 = var13.aWV[var15];
                        GpuTextureView var17 = var13.aWW[var15];
                        GpuSampler var18 = var13.aWX[var15];
                        if (!aVX || aWm[var16] != var17 || aWn[var16] != var18) {
                           var44.bindTexture(ZenithPipelineCache.aXY[var16], var17, var18);
                           aWm[var16] = var17;
                           aWn[var16] = var18;
                        }
                     }

                     int var47 = var13.aWE.ordinal();
                     var44.setVertexBuffer(0, var13.aWD.aXg);
                     var44.setIndexBuffer(aWg[var47], aWh[var47]);
                     var44.drawIndexed(var13.aWD.aXi + var13.aWF, 0, var13.aWH, 1);
                  }
               } catch (Throwable var30) {
                  if (var44 != null) {
                     try {
                        var44.close();
                     } catch (Throwable var29) {
                        var30.addSuppressed(var29);
                     }
                  }

                  throw var30;
               }

               if (var44 != null) {
                  var44.close();
                  var28 = false;
               } else {
                  var28 = false;
               }
               break label596;
            } catch (RuntimeException var31) {
               aR++;
               LoggerFactory.getLogger("NightShift/Render").error("ZenithImmediate.flush failed", var31);
               var26 = false;
               var28 = false;
            } finally {
               if (var28) {
                  if (var26) {
                     for (int var20 = 0; var20 < var0; var20++) {
                        aWb.get(var20).clear();
                     }

                     int var48 = 0;

                     for (int var21 = aWd.size(); var48 < var21; var48++) {
                        aWd.get(var48).Il1I1ll11IIlIIllI1 = 0;
                     }

                     for (int var49 = 0; var49 < aWe.length; var49++) {
                        aWf[var49] = 0;
                        aWg[var49] = null;
                        aWh[var49] = null;
                     }

                     Arrays.fill(aWm, null);
                     Arrays.fill(aWn, null);
                     akf = 0;
                     aWi = null;
                     aWj = null;
                     aWl = false;
                     IlI1lll1IlIIl11ll = false;
                  }
               }
            }

            if (var26) {
               for (int var20 = 0; var20 < var0; var20++) {
                  aWb.get(var20).clear();
               }

               int var48 = 0;

               for (int var21 = aWd.size(); var48 < var21; var48++) {
                  aWd.get(var48).Il1I1ll11IIlIIllI1 = 0;
               }

               for (int var49 = 0; var49 < aWe.length; var49++) {
                  aWf[var49] = 0;
                  aWg[var49] = null;
                  aWh[var49] = null;
               }

               Arrays.fill(aWm, null);
               Arrays.fill(aWn, null);
               akf = 0;
               aWi = null;
               aWj = null;
               aWl = false;
               IlI1lll1IlIIl11ll = false;
            }

            for (int var1 = 0; var1 < var0; var1++) {
               aWb.get(var1).clear();
            }

            int var31 = 0;

            for (int var2 = aWd.size(); var31 < var2; var31++) {
               aWd.get(var31).Il1I1ll11IIlIIllI1 = 0;
            }

            for (int var32 = 0; var32 < aWe.length; var32++) {
               aWf[var32] = 0;
               aWg[var32] = null;
               aWh[var32] = null;
            }

            Arrays.fill(aWm, null);
            Arrays.fill(aWn, null);
            akf = 0;
            aWi = null;
            aWj = null;
            aWl = false;
            IlI1lll1IlIIl11ll = false;
            return;
         }

         if (var26) {
            for (int var20 = 0; var20 < var0; var20++) {
               aWb.get(var20).clear();
            }

            int var48 = 0;

            for (int var21 = aWd.size(); var48 < var21; var48++) {
               aWd.get(var48).Il1I1ll11IIlIIllI1 = 0;
            }

            for (int var49 = 0; var49 < aWe.length; var49++) {
               aWf[var49] = 0;
               aWg[var49] = null;
               aWh[var49] = null;
            }

            Arrays.fill(aWm, null);
            Arrays.fill(aWn, null);
            akf = 0;
            aWi = null;
            aWj = null;
            aWl = false;
            IlI1lll1IlIIl11ll = false;
         }

         for (int var34 = 0; var34 < var0; var34++) {
            aWb.get(var34).clear();
         }

         int var35 = 0;

         for (int var38 = aWd.size(); var35 < var38; var35++) {
            aWd.get(var35).Il1I1ll11IIlIIllI1 = 0;
         }

         for (int var36 = 0; var36 < aWe.length; var36++) {
            aWf[var36] = 0;
            aWg[var36] = null;
            aWh[var36] = null;
         }

         Arrays.fill(aWm, null);
         Arrays.fill(aWn, null);
         akf = 0;
         aWi = null;
         aWj = null;
         aWl = false;
         IlI1lll1IlIIl11ll = false;
      }
   }

   public static GpuBufferSlice EICwtsXRh() {
      float var0 = ZenithRenderState.lI11ll1l1111l1II();
      float var1 = ZenithRenderState.Illl1l1IlIlIIlI1I1I1lllI1ll111();
      float var2 = ZenithRenderState.Ill1lI11l1l1IIlIII1ll1II1I();
      float var3 = ZenithRenderState.l11lI1IIIII11l1II1I1l1l1I1();
      int var4 = Float.floatToRawIntBits(var0);
      int var5 = Float.floatToRawIntBits(var1);
      int var6 = Float.floatToRawIntBits(var2);
      int var7 = Float.floatToRawIntBits(var3);
      int var8 = ZenithDynamicUniforms.l1l1lIIIIIIll1lllI11I1l1I();
      if (ZenithDynamicUniforms.aZA && aWo != null && aWp == var8 && aWq == var4 && aWr == var5 && aWs == var6 && aWt == var7) {
         return aWo;
      } else {
         GpuBufferSlice var9 = RenderSystem.getDynamicUniforms().write(aVT, aVJ.set(var0, var1, var2, var3), aVI, aVH);
         aWo = var9;
         aWp = var8;
         aWq = var4;
         aWr = var5;
         aWs = var6;
         aWt = var7;
         return var9;
      }
   }

   public static GpuBufferSlice OG3XRc2ghuH() {
      Matrix4f var0 = RenderSystem.getModelViewMatrix();
      float var1 = ZenithRenderState.lI11ll1l1111l1II();
      float var2 = ZenithRenderState.Illl1l1IlIlIIlI1I1I1lllI1ll111();
      float var3 = ZenithRenderState.Ill1lI11l1l1IIlIII1ll1II1I();
      float var4 = ZenithRenderState.l11lI1IIIII11l1II1I1l1l1I1();
      int var5 = Float.floatToRawIntBits(var1);
      int var6 = Float.floatToRawIntBits(var2);
      int var7 = Float.floatToRawIntBits(var3);
      int var8 = Float.floatToRawIntBits(var4);
      int var9 = ZenithDynamicUniforms.l1l1lIIIIIIll1lllI11I1l1I();
      if (ZenithDynamicUniforms.aZA && aWu != null && aWv == var9 && aWw == var5 && aWx == var6 && aWy == var7 && aWz == var8 && lOtIERBMOF(aWA, var0)) {
         return aWu;
      } else {
         GpuBufferSlice var10 = RenderSystem.getDynamicUniforms().write(var0, aVJ.set(var1, var2, var3, var4), aVI, aVH);
         aWA.set(var0);
         aWu = var10;
         aWv = var9;
         aWw = var5;
         aWx = var6;
         aWy = var7;
         aWz = var8;
         return var10;
      }
   }

   public static boolean lOtIERBMOF(Matrix4f var0, Matrix4f var1) {
      return Float.floatToRawIntBits(var0.m00()) == Float.floatToRawIntBits(var1.m00())
         && Float.floatToRawIntBits(var0.m01()) == Float.floatToRawIntBits(var1.m01())
         && Float.floatToRawIntBits(var0.m02()) == Float.floatToRawIntBits(var1.m02())
         && Float.floatToRawIntBits(var0.m03()) == Float.floatToRawIntBits(var1.m03())
         && Float.floatToRawIntBits(var0.m10()) == Float.floatToRawIntBits(var1.m10())
         && Float.floatToRawIntBits(var0.m11()) == Float.floatToRawIntBits(var1.m11())
         && Float.floatToRawIntBits(var0.m12()) == Float.floatToRawIntBits(var1.m12())
         && Float.floatToRawIntBits(var0.m13()) == Float.floatToRawIntBits(var1.m13())
         && Float.floatToRawIntBits(var0.m20()) == Float.floatToRawIntBits(var1.m20())
         && Float.floatToRawIntBits(var0.m21()) == Float.floatToRawIntBits(var1.m21())
         && Float.floatToRawIntBits(var0.m22()) == Float.floatToRawIntBits(var1.m22())
         && Float.floatToRawIntBits(var0.m23()) == Float.floatToRawIntBits(var1.m23())
         && Float.floatToRawIntBits(var0.m30()) == Float.floatToRawIntBits(var1.m30())
         && Float.floatToRawIntBits(var0.m31()) == Float.floatToRawIntBits(var1.m31())
         && Float.floatToRawIntBits(var0.m32()) == Float.floatToRawIntBits(var1.m32())
         && Float.floatToRawIntBits(var0.m33()) == Float.floatToRawIntBits(var1.m33());
   }

   public static GpuBufferSlice qfRfhTDWjFl(ZenithImmediateDraw.l1I1IlllIlI var0) {
      return switch (var0) {
         case DEFAULT -> lIlIII11l1l1lllI111();
         case PIXEL -> Zgj8EHfjA(aVP, aVQ);
         case NDC -> rcOtVdTAJq();
      };
   }

   public static GpuBufferSlice rcOtVdTAJq() {
      if (aVR == null) {
         aVR = new ZenithProjBuffer("zenith ndc");
      }

      return aVR.I1lIIII1III1lIlIl1l(aVH);
   }

   public static GpuBufferSlice Zgj8EHfjA(float var0, float var1) {
      if (aVS == null) {
         aVS = new ProjectionMatrix2("zenith pixel", 1000.0F, 21000.0F, true);
      }

      return aVS.set(var0, var1);
   }

   public static GpuBufferSlice lIlIII11l1l1lllI111() {
      if (aVN == null) {
         aVN = new ProjectionMatrix2("zenith gui", 1000.0F, 21000.0F, true);
      }

      Window var0 = MinecraftClient.getInstance().getWindow();
      return aVN.set((float)var0.getFramebufferWidth() / var0.getScaleFactor(), (float)var0.getFramebufferHeight() / var0.getScaleFactor());
   }

   public static void Bc7rxA9(RenderPass var0, RenderPipeline var1) {
      for (int var2 = 0; var2 < 8; var2++) {
         GpuTextureView var3 = ZenithRenderState.Ill11lI1lIlllIl(var2);
         if (var3 != null) {
            String var4 = ZenithPipelineCache.aXY[var2];
            if (var1.getSamplers().contains(var4)) {
               var0.bindTexture(var4, var3, ZenithRenderState.II1lIIlIII1(var2));
            }
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class II1Il11l111II11IIl {
      public RenderPipeline aWC;
      public ZenithImmediateDraw.IllI1l1l1 aWD;
      public DrawMode aWE;
      public int aWF;
      public int aWG;
      public int aWH;
      @Nullable
      public GpuBufferSlice aWI;
      public GpuBufferSlice aWJ;
      public GpuBufferSlice aWK;
      public GpuBuffer aWL;
      public GpuBufferSlice aWM;
      public ZenithCustomShader aWN;
      public GpuBufferSlice aWO;
      public boolean aWP;
      public int aWQ;
      public int aWR;
      public int aWS;
      public int aWT;
      public int aWU;
      public final int[] aWV = new int[8];
      public final GpuTextureView[] aWW = new GpuTextureView[8];
      public final GpuSampler[] aWX = new GpuSampler[8];

      public void clear() {
         this.aWC = null;
         this.aWD = null;
         this.aWI = null;
         this.aWJ = null;
         this.aWK = null;
         this.aWL = null;
         this.aWM = null;
         this.aWN = null;
         this.aWO = null;

         for (int var1 = 0; var1 < this.aWU; var1++) {
            this.aWW[var1] = null;
            this.aWX[var1] = null;
         }

         this.aWU = 0;
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class IllI1l1l1 {
      public static final int aXc = 65536;
      public final VertexFormat aXd;
      public final int aXe;
      public ByteBuffer aXf = MemoryUtil.memAlloc(65536);
      public int Il1I1ll11IIlIIllI1;
      @Nullable
      public GpuBuffer aXg;
      public long aXh;
      public int aXi;

      public IllI1l1l1(VertexFormat var1) {
         this.aXd = var1;
         this.aXe = Math.max(1, var1.getVertexSize());
      }

      public int l1lll11l1l(ByteBuffer var1) {
         int var2 = var1.remaining();
         if (this.Il1I1ll11IIlIIllI1 + var2 > this.aXf.capacity()) {
            int var3 = this.aXf.capacity();

            while (var3 < this.Il1I1ll11IIlIIllI1 + var2) {
               var3 <<= 1;
            }

            this.aXf = MemoryUtil.memRealloc(this.aXf, var3);
         }

         MemoryUtil.memCopy(MemoryUtil.memAddress(var1), MemoryUtil.memAddress0(this.aXf) + this.Il1I1ll11IIlIIllI1, var2);
         int var4 = this.Il1I1ll11IIlIIllI1 / this.aXe;
         this.Il1I1ll11IIlIIllI1 += var2;
         return var4;
      }

      public void II1Il11l111II11IIl(GpuDevice var1, CommandEncoder var2) {
         ByteBuffer var3 = MemoryUtil.memSlice(this.aXf, 0, this.Il1I1ll11IIlIIllI1);
         if (GpuDeviceInfo.get(var1).requiresRecreateOnUploadToBuffer()) {
            if (this.aXg != null && !this.aXg.isClosed()) {
               this.aXg.close();
            }

            this.aXg = var1.createBuffer(() -> "Zenith immediate batch " + this.aXd, 40, var3);
            this.aXh = 0L;
            this.aXi = 0;
         } else {
            if (this.aXg == null || this.aXg.isClosed() || this.aXh + this.Il1I1ll11IIlIIllI1 > this.aXg.size()) {
               long var4 = this.aXg != null && !this.aXg.isClosed() ? this.aXg.size() : 65536L;

               while (var4 < this.Il1I1ll11IIlIIllI1) {
                  var4 <<= 1;
               }

               if (this.aXg != null && !this.aXg.isClosed() && this.aXh > 0L) {
                  var4 <<= 1;
               }

               if (this.aXg != null && !this.aXg.isClosed()) {
                  this.aXg.close();
               }

               this.aXg = var1.createBuffer(() -> "Zenith immediate batch " + this.aXd, 40, var4);
               this.aXh = 0L;
            }

            var2.writeToBuffer(this.aXg.slice(this.aXh, this.Il1I1ll11IIlIIllI1), var3);
            this.aXi = (int)(this.aXh / this.aXe);
            this.aXh = this.aXh + this.Il1I1ll11IIlIIllI1;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum l1I1IlllIlI {
      DEFAULT,
      PIXEL,
      NDC;
   }
}
