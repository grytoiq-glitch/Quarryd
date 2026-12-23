package radatiz.arwik.module.impl.render.worldtweaks;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.Identifier;
import radatiz.arwik.mixin.SpriteAtlasTextureAccessor;

@Environment(EnvType.CLIENT)
public final class WinterSnowTextures {
   public static volatile boolean enabled;
   public static final float aIW = 3.2F;
   public static final int aIX = 16777215;
   public static final int aIY = 14213872;
   public static final String[] aIZ = new String[]{
      "leaves",
      "grass",
      "fern",
      "bush",
      "sapling",
      "vine",
      "flower",
      "tulip",
      "orchid",
      "dandelion",
      "poppy",
      "allium",
      "bluet",
      "daisy",
      "cornflower",
      "lily",
      "rose",
      "peony",
      "lilac",
      "sunflower",
      "azalea",
      "petals",
      "mushroom",
      "wheat",
      "carrots",
      "potatoes",
      "beetroots",
      "sugar_cane",
      "bamboo",
      "moss_carpet"
   };
   public static final String[] aJa = new String[]{
      "grass_block",
      "grass_path",
      "short_grass_top",
      "seagrass",
      "kelp",
      "weeping_vines",
      "twisting_vines",
      "cave_vines",
      "_planks",
      "_mosaic",
      "_block",
      "_stem",
      "_door",
      "_trapdoor",
      "_fence",
      "_pot",
      "_inside",
      "chorus"
   };
   public static final float aJb = 0.8F;
   public static int aJc;

   public static boolean IlIlll1llI1I11l11l111I1l1(Identifier var0) {
      if (var0 != null && "minecraft".equals(var0.getNamespace())) {
         String var1 = var0.getPath();
         if (!var1.startsWith("block/")) {
            return false;
         } else {
            for (String var5 : aJa) {
               if (var1.contains(var5)) {
                  return false;
               }
            }

            for (String var9 : aIZ) {
               if (var1.contains(var9)) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public static void l1I1IlllIlI(Identifier var0, NativeImage var1) {
      int var2 = var1.getWidth();
      int var3 = var1.getHeight();
      if (var2 > 0 && var3 > 0) {
         aJc++;
         boolean var4 = var0.getPath().contains("leaves");
         if (var4) {
            for (int var5 = 0; var5 < var2; var5++) {
               for (int var6 = 0; var6 < var3; var6++) {
                  int var7 = var1.getColorArgb(var5, var6);
                  if (var7 >>> 24 > 16) {
                     int var8 = hEZCOnDdmT(14213872, 16777215, ThuYMQfEjdRe(lpaN5977QM(var0), var5, var6));
                     var1.setColorArgb(var5, var6, var7 & 0xFF000000 | zGF61a38aG(var7, var8, 0.8F));
                  }
               }
            }
         }

         float var18 = var2 / 16.0F;
         long var19 = lpaN5977QM(var0);

         for (int var20 = 0; var20 < var2; var20++) {
            int var9 = -1;

            for (int var10 = 0; var10 < var3; var10++) {
               if (var1.getColorArgb(var20, var10) >>> 24 > 128) {
                  var9 = var10;
                  break;
               }
            }

            if (var9 >= 0) {
               float var21 = ThuYMQfEjdRe(var19, var20, 0) + 0.5F * ThuYMQfEjdRe(var19, var20, 7);
               int var11 = Math.max(1, Math.round(3.2F * var18 * (0.55F + 0.75F * var21)));

               for (int var12 = 0; var12 < var11; var12++) {
                  int var13 = var9 + var12;
                  if (var13 >= var3) {
                     break;
                  }

                  int var14 = var1.getColorArgb(var20, var13);
                  int var15 = var14 >>> 24;
                  if (var15 <= 128) {
                     break;
                  }

                  int var16 = hEZCOnDdmT(14213872, 16777215, ThuYMQfEjdRe(var19, var20, var13 + 3));
                  float var17 = var12 == var11 - 1 ? 0.45F : 1.0F;
                  var1.setColorArgb(var20, var13, var15 << 24 | zGF61a38aG(var14, var16, var17));
               }
            }
         }
      }
   }

   public static void ll1lI11I11l1Il1II(boolean var0) {
      MinecraftClient var1 = MinecraftClient.getInstance();
      if (var1 != null
         && var1.getTextureManager() != null
         && var1.getTextureManager().getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE) instanceof SpriteAtlasTexture var3) {
         SpriteAtlasTextureAccessor var4 = (SpriteAtlasTextureAccessor)var3;
         int var5 = var4.nightshift$mipLevel();
         ArrayList<Sprite> var6 = new ArrayList<>();

         for (Sprite var8 : var4.nightshift$sprites().values()) {
            if (var8.getContents() instanceof SpriteContentsSnowExt var9 && var9.nightshift$showSnow(var0, var5)) {
               var6.add(var8);
            }
         }

         if (!var6.isEmpty()) {
            List<Sprite> var14 = var4.nightshift$spritesToLoad();
            var4.nightshift$setSpritesToLoad(var6);

            try {
               var4.nightshift$upload();
            } finally {
               var4.nightshift$setSpritesToLoad(var14);
            }
         }
      }
   }

   public static long lpaN5977QM(Identifier var0) {
      return var0.hashCode() * -7046029254386353131L;
   }

   public static int hEZCOnDdmT(int var0, int var1, float var2) {
      int var3 = urBmDxDv(var0 >> 16, var1 >> 16, var2);
      int var4 = urBmDxDv(var0 >> 8, var1 >> 8, var2);
      int var5 = urBmDxDv(var0, var1, var2);
      return var3 << 16 | var4 << 8 | var5;
   }

   public static int zGF61a38aG(int var0, int var1, float var2) {
      int var3 = urBmDxDv(var0 >> 16, var1 >> 16, var2);
      int var4 = urBmDxDv(var0 >> 8, var1 >> 8, var2);
      int var5 = urBmDxDv(var0, var1, var2);
      return var3 << 16 | var4 << 8 | var5;
   }

   public static int urBmDxDv(int var0, int var1, float var2) {
      int var3 = var0 & 0xFF;
      int var4 = var1 & 0xFF;
      return Math.clamp((long)((int)(var3 + (var4 - var3) * var2 + 0.5F)), 0, 255);
   }

   public static float ThuYMQfEjdRe(long var0, int var2, int var3) {
      long var4 = var0 ^ var2 * -6752110988234923001L ^ var3 * -6939452855193903323L;
      var4 ^= var4 >>> 29;
      var4 *= -4658895280553007687L;
      var4 ^= var4 >>> 32;
      return (float)(var4 >>> 40) / 1.6777216E7F;
   }
}
