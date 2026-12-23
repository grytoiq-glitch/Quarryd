package radatiz.arwik.utils.render;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public class ItemRender {
   public static final MinecraftClient mc = MinecraftClient.getInstance();
   public static final Map<String, ItemRender.CachedSprite> SPRITE_CACHE = new ConcurrentHashMap<>();
   public static final Random RANDOM = Random.create();
   public static final int FORCED_GUI_SCALE = 2;

   public static int DeXEKMk() {
      int scale = (Integer)mc.options.getGuiScale().getValue();
      if (scale == 0) {
         scale = mc.getWindow().calculateScaleFactor(0, mc.forcesUnicodeFont());
      }

      return scale;
   }

   public static float cu1WpTCMkyW() {
      return 2.0F / DeXEKMk();
   }

   public static boolean isBlockItem(ItemStack stack) {
      return stack.getItem() instanceof BlockItem;
   }

   public static boolean isPotionItem(ItemStack stack) {
      return stack.getItem() == Items.POTION
         || stack.getItem() == Items.SPLASH_POTION
         || stack.getItem() == Items.LINGERING_POTION
         || stack.getItem() == Items.TIPPED_ARROW;
   }

   public static boolean hasGlint(ItemStack stack) {
      return stack.hasGlint();
   }

   public static boolean needsContextRender(ItemStack stack) {
      return isBlockItem(stack) || isPotionItem(stack) || hasGlint(stack);
   }

   public static void drawItem(ItemStack stack, float x, float y, float scale, float alpha) {
      drawItem(stack, x, y, scale, alpha, -1);
   }

   public static void drawItem(ItemStack stack, float x, float y, float scale, float alpha, int tintColor) {
      if (!stack.isEmpty() && !(alpha <= 0.01F)) {
         if (!needsContextRender(stack)) {
            Sprite sprite = eCBo2oRLvZG9(stack);
            if (sprite != null) {
               int color = rGwrKpXAcWl(tintColor, alpha);
               float size = 16.0F * scale;
               Render2D.drawSprite(sprite, x, y, size, size, color, true);
            }
         }
      }
   }

   public static void drawBlockItem(DrawContext context, ItemStack stack, float x, float y, float scale, float alpha) {
      if (!stack.isEmpty() && !(alpha <= 0.01F)) {
         float compensation = cu1WpTCMkyW();
         float finalScale = scale * compensation;
         float size = 16.0F * scale;
         float centerX = x + size / 2.0F;
         float centerY = y + size / 2.0F;
         Matrix3x2fStack matrices = context.getMatrices();
         matrices.pushMatrix();
         matrices.translate(centerX, centerY);
         matrices.scale(finalScale, finalScale);
         matrices.translate(-8.0F, -8.0F);
         context.drawItem(stack, 0, 0);
         matrices.popMatrix();
      }
   }

   public static void drawItemWithContext(DrawContext context, ItemStack stack, float x, float y, float scale, float alpha) {
      if (!stack.isEmpty() && !(alpha <= 0.01F)) {
         float compensation = cu1WpTCMkyW();
         float finalScale = scale * compensation;
         float size = 16.0F * scale;
         float centerX = x + size / 2.0F;
         float centerY = y + size / 2.0F;
         Matrix3x2fStack matrices = context.getMatrices();
         matrices.pushMatrix();
         matrices.translate(centerX, centerY);
         matrices.scale(finalScale, finalScale);
         matrices.translate(-8.0F, -8.0F);
         context.drawItem(stack, 0, 0);
         matrices.popMatrix();
      }
   }

   public static void drawItemCentered(ItemStack stack, float centerX, float centerY, float scale, float alpha) {
      float size = 16.0F * scale;
      float x = centerX - size / 2.0F;
      float y = centerY - size / 2.0F;
      drawItem(stack, x, y, scale, alpha);
   }

   public static void drawItemCenteredWithContext(DrawContext context, ItemStack stack, float centerX, float centerY, float scale, float alpha) {
      float size = 16.0F * scale;
      float x = centerX - size / 2.0F;
      float y = centerY - size / 2.0F;
      drawItemWithContext(context, stack, x, y, scale, alpha);
   }

   public static Sprite eCBo2oRLvZG9(ItemStack stack) {
      String cacheKey = Woym6iiee(stack);
      ItemRender.CachedSprite cached = SPRITE_CACHE.get(cacheKey);
      if (cached != null) {
         return cached.sprite;
      } else {
         try {
            ItemRenderState state = new ItemRenderState();
            mc.getItemModelManager().clearAndUpdate(state, stack, ItemDisplayContext.GUI, mc.world, null, 0);
            Sprite sprite = state.getParticleSprite(RANDOM);
            if (sprite != null) {
               SPRITE_CACHE.put(cacheKey, new ItemRender.CachedSprite(sprite));
               return sprite;
            }
         } catch (Exception var5) {
         }

         return null;
      }
   }

   public static String Woym6iiee(ItemStack stack) {
      return stack.getItem().toString() + "_" + stack.getComponents().hashCode();
   }

   public static int rGwrKpXAcWl(int color, float alpha) {
      int a = (int)((color >> 24 & 0xFF) * alpha);
      return a << 24 | color & 16777215;
   }

   public static void clearCache() {
      SPRITE_CACHE.clear();
   }

   @Environment(EnvType.CLIENT)
   public record CachedSprite(Sprite sprite) {
   }
}
