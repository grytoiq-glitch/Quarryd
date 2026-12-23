package radatiz.arwik.mixin;

import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.SpriteContents;
import net.minecraft.client.texture.SpriteDimensions;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import radatiz.arwik.module.impl.render.worldtweaks.SpriteContentsSnowExt;
import radatiz.arwik.module.impl.render.worldtweaks.WinterSnowTextures;

@Environment(EnvType.CLIENT)
@Mixin({SpriteContents.class})
public abstract class SpriteContentsMixin implements SpriteContentsSnowExt {
   @Shadow
   @Final
   private NativeImage image;
   @Shadow
   NativeImage[] mipmapLevelsImages;
   @Unique
   private NativeImage nightshift$plain;
   @Unique
   private NativeImage nightshift$snowy;
   @Unique
   private boolean nightshift$snowShown;

   @Shadow
   public abstract boolean isAnimated();

   @Shadow
   public abstract void generateMipmaps(int var1);

   @Inject(
      method = {"<init>(Lnet/minecraft/util/Identifier;Lnet/minecraft/client/texture/SpriteDimensions;Lnet/minecraft/client/texture/NativeImage;Ljava/util/Optional;Ljava/util/List;Ljava/util/Optional;)V"},
      at = {@At("RETURN")}
   )
   private void nightshift$snowCap(
      Identifier id, SpriteDimensions dimensions, NativeImage image, Optional<?> metadata, List<?> animations, Optional<?> extra, CallbackInfo ci
   ) {
      if (!this.isAnimated() && WinterSnowTextures.IlIlll1llI1I11l11l111I1l1(id)) {
         this.nightshift$plain = nightshift$copy(this.image);
         this.nightshift$snowy = nightshift$copy(this.image);
         WinterSnowTextures.l1I1IlllIlI(id, this.nightshift$snowy);
         if (WinterSnowTextures.enabled) {
            this.image.copyFrom(this.nightshift$snowy);
            this.nightshift$snowShown = true;
         }
      }
   }

   @Override
   public boolean nightshift$showSnow(boolean snow, int mipLevel) {
      if (this.nightshift$plain != null && this.nightshift$snowy != null && this.nightshift$snowShown != snow) {
         this.image.copyFrom(snow ? this.nightshift$snowy : this.nightshift$plain);
         NativeImage[] levels = this.mipmapLevelsImages;

         for (int i = 1; i < levels.length; i++) {
            if (levels[i] != this.image) {
               levels[i].close();
            }
         }

         this.mipmapLevelsImages = new NativeImage[]{this.image};
         this.generateMipmaps(mipLevel);
         this.nightshift$snowShown = snow;
         return true;
      } else {
         return false;
      }
   }

   @Inject(
      method = {"close"},
      at = {@At("TAIL")}
   )
   private void nightshift$closeSnow(CallbackInfo ci) {
      if (this.nightshift$plain != null) {
         this.nightshift$plain.close();
         this.nightshift$plain = null;
      }

      if (this.nightshift$snowy != null) {
         this.nightshift$snowy.close();
         this.nightshift$snowy = null;
      }
   }

   @Unique
   private static NativeImage nightshift$copy(NativeImage src) {
      NativeImage copy = new NativeImage(src.getFormat(), src.getWidth(), src.getHeight(), false);
      copy.copyFrom(src);
      return copy;
   }
}
