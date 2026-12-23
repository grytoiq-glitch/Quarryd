package radatiz.arwik.module.impl.render.worldtweaks;

import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage.Format;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class WeatherCoverTexture extends AbstractTexture {
   public static final Identifier bgR = Identifier.of("zenith", "weather_cover");
   public static final Identifier bgS = bgR.withPath(var0 -> "textures/effect/" + var0 + ".png");
   public static final WeatherCoverTexture bgT = new WeatherCoverTexture();
   public static boolean II1Illl11l1I1lIlIIIIllI1IIllI;
   public int IIlll1lI11lllI1lIlI1llIllI1;
   public ByteBuffer bgU;
   public WeatherCoverGrid bgV;
   public long bgW;
   public int bgX;
   public int bgY;
   public boolean lllllI1l11111l11Il;
   public int ll1ll1II1I1l1I1II1ll1I1;
   public int l1lllllIlllIl1I1;

   public static void lIIl1lI11ll111() {
      if (!II1Illl11l1I1lIlIIIIllI1IIllI) {
         MinecraftClient var0 = MinecraftClient.getInstance();
         if (var0 != null && var0.getTextureManager() != null) {
            var0.getTextureManager().registerTexture(bgS, bgT);
            II1Illl11l1I1lIlIIIIllI1IIllI = true;
         }
      }
   }

   public static void l1I1IlllIlI(@Nullable WeatherCoverGrid var0) {
      bgT.Uy7f15ldQO(var0);
   }

   public static boolean IIIllIlIIIll11lll() {
      return bgT.lllllI1l11111l11Il;
   }

   public static int originX() {
      return bgT.ll1ll1II1I1l1I1II1ll1I1;
   }

   public static int originZ() {
      return bgT.l1lllllIlllIl1I1;
   }

   public static int lllIlIl111l11I() {
      return bgT.IIlll1lI11lllI1lIlI1llIllI1;
   }

   public void Uy7f15ldQO(@Nullable WeatherCoverGrid var1) {
      if (var1 == null) {
         this.lllllI1l11111l11Il = false;
         this.Z6ASggMH(1);
      } else {
         int var2 = var1.I1IlIlII1lI1lI11lIl1IIIII() * 2 + 1;
         this.Z6ASggMH(var2);
         if (var1 == this.bgV
            && var1.lI111l1l1I1l1() == this.bgW
            && var1.llIIl11llIlI11lIlIl1() == this.bgX
            && var1.IlIlI111I111III11I1Il1I1l1l11I() == this.bgY) {
            this.lllllI1l11111l11Il = true;
         } else {
            this.bgU.clear();
            var1.lIIl11l111lIIl1ll(this.bgU);
            this.bgU.flip();
            RenderSystem.getDevice()
               .createCommandEncoder()
               .writeToTexture(this.glTexture, this.bgU, Format.RGBA, 0, 0, 0, 0, this.IIlll1lI11lllI1lIlI1llIllI1, this.IIlll1lI11lllI1lIlI1llIllI1);
            this.bgV = var1;
            this.bgW = var1.lI111l1l1I1l1();
            this.bgX = var1.llIIl11llIlI11lIlIl1();
            this.bgY = var1.IlIlI111I111III11I1Il1I1l1l11I();
            this.ll1ll1II1I1l1I1II1ll1I1 = var1.llIIl11llIlI11lIlIl1() - var1.I1IlIlII1lI1lI11lIl1IIIII();
            this.l1lllllIlllIl1I1 = var1.IlIlI111I111III11I1Il1I1l1l11I() - var1.I1IlIlII1lI1lI11lIl1IIIII();
            this.lllllI1l11111l11Il = true;
         }
      }
   }

   public void Z6ASggMH(int var1) {
      if (this.glTexture == null || this.IIlll1lI11lllI1lIlI1llIllI1 != var1) {
         super.close();
         if (this.bgU != null) {
            MemoryUtil.memFree(this.bgU);
         }

         GpuDevice var2 = RenderSystem.getDevice();
         this.glTexture = var2.createTexture("zenith weather cover", 5, TextureFormat.RGBA8, var1, var1, 1, 1);
         this.glTextureView = var2.createTextureView(this.glTexture);
         this.IIlll1lI11lllI1lIlI1llIllI1 = var1;
         this.bgU = MemoryUtil.memAlloc(var1 * var1 * 4);
         MemoryUtil.memSet(this.bgU, 0);
         var2.createCommandEncoder().writeToTexture(this.glTexture, this.bgU, Format.RGBA, 0, 0, 0, 0, var1, var1);
         this.bgV = null;
      }
   }

   public GpuTextureView getGlTextureView() {
      if (this.glTextureView == null) {
         this.Z6ASggMH(Math.max(1, this.IIlll1lI11lllI1lIlI1llIllI1));
      }

      return this.glTextureView;
   }

   public void close() {
      super.close();
      this.bgV = null;
      this.lllllI1l11111l11Il = false;
   }
}
