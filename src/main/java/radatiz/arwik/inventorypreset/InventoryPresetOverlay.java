package radatiz.arwik.inventorypreset;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.joml.Matrix3x2fStack;
import radatiz.arwik.Client;
import radatiz.arwik.mixin.HandledScreenAccessor;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.Render2D;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Font;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public final class InventoryPresetOverlay {
   public static final float PANEL_W = 118.0F;
   public static final float ROW_H = 21.0F;

   public static void render(DrawContext context, int mouseX, int mouseY) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (Client.get() != null && Client.get().inventoryPresetManager() != null) {
         if (mc.currentScreen instanceof HandledScreen<?> screen) {
            InventoryPresetManager var25 = Client.get().inventoryPresetManager();
            HandledScreenAccessor accessor = (HandledScreenAccessor)screen;
            int guiX = accessor.getScreenX();
            int guiY = accessor.getScreenY();
            float scaleFix = 2.0F / mc.getWindow().getScaleFactor();
            Render2D.beginOverlay();
            JGruYmBE(context, Items.CHEST.getDefaultStack(), (guiX + 160) / scaleFix, (guiY - 11) / scaleFix, scaleFix);
            if (var25.activePreset().isEmpty()) {
               Render2D.endOverlay();
            } else {
               Map<String, InventoryPresetManager.MissingItem> missing = var25.missingItems();
               List<InventoryPresetManager.MissingItem> missingItems = new ArrayList<>(missing.values());
               int visibleRows = Math.min(8, Math.max(1, missingItems.size()));
               int missingScroll = var25.missingScroll(missingItems.size(), visibleRows);
               float panelX = (guiX + 182) / scaleFix;
               float panelY = (guiY + 8) / scaleFix;
               float panelH = 31.0F + visibleRows * 21.0F + 27.0F;
               float mx = mouseX / scaleFix;
               float my = mouseY / scaleFix;
               Font font = Fonts.sf_regular;
               RenderUtil.Render2D.glow(panelX, panelY, 118.0F, panelH - 0.5F, ColorUtil.getColor(0, 0.15F), 8.0F, 15.0F, 1.0F);
               RenderUtil.Blur.blur(panelX, panelY, 118.0F, panelH, 1.0F, 8.0F, ColorUtil.multAlpha(ColorUtil.multDark(ColorUtil.background(), 0.6F), 1.0F));
               RenderUtil.Render2D.outline(panelX, panelY, 118.0F, panelH, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), 0.35F), 8.0F);
               Fonts.icon.draw("K", panelX + 8.0F, panelY + 11.0F, 6.5F, ColorUtil.client());
               font.draw("Не хватает", panelX + 19.0F, panelY + 10.0F, 6.5F, ColorUtil.getColor(200));
               if (missingItems.size() > visibleRows) {
                  String counter = missingScroll + 1 + "–" + Math.min(missingItems.size(), missingScroll + visibleRows) + " / " + missingItems.size();
                  font.draw(counter, panelX + 118.0F - 8.0F - font.getWidth(counter, 5.5F), panelY + 10.5F, 5.5F, ColorUtil.getColor(255, 0.35F));
               }

               float rowY = panelY + 25.0F;
               if (missing.isEmpty()) {
                  font.draw("Все предметы найдены", panelX + 8.0F, rowY + 6.0F, 6.0F, ColorUtil.getColor(110, 220, 140, 1.0F));
               } else {
                  for (int index = missingScroll; index < Math.min(missingItems.size(), missingScroll + visibleRows); index++) {
                     InventoryPresetManager.MissingItem item = missingItems.get(index);
                     boolean hovered = BT2avDfux(mx, my, panelX + 4.0F, rowY, 110.0F, 19.0F);
                     RenderUtil.Render2D.rect(panelX + 4.0F, rowY, 110.0F, 19.0F, ColorUtil.getColor(40, hovered ? 0.3F : 0.15F), 5.0F);
                     if (hovered) {
                        RenderUtil.Render2D.outline(panelX + 4.0F, rowY, 110.0F, 19.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), 1.0F), 5.0F);
                     }

                     ItemStack stack = item.stack();
                     if (!stack.isEmpty()) {
                        JGruYmBE(context, stack, panelX + 13.0F, rowY + 10.5F - 1.0F, scaleFix);
                     }

                     font.draw("x" + item.count(), panelX + 24.0F, rowY + 5.4F, 8.0F, ColorUtil.getColor(230));
                     rowY += 21.0F;
                  }
               }

               float arrangeY = panelY + panelH - 23.0F;
               boolean arrangeHover = BT2avDfux(mx, my, panelX + 5.0F, arrangeY, 108.0F, 18.0F);
               boolean arranging = var25.isArranging();
               RenderUtil.Render2D.rect(
                  panelX + 5.0F,
                  arrangeY,
                  108.0F,
                  18.0F,
                  arranging ? ColorUtil.getColor(200, 60, 60, 0.35F) : ColorUtil.replAlpha(ColorUtil.client(), arrangeHover ? 0.35F : 0.2F),
                  5.0F
               );
               RenderUtil.Render2D.outline(
                  panelX + 5.0F,
                  arrangeY,
                  108.0F,
                  18.0F,
                  0.5F,
                  arranging ? ColorUtil.getColor(200, 60, 60, 1.0F) : ColorUtil.replAlpha(ColorUtil.client(), arrangeHover ? 1.0F : 0.4F),
                  5.0F
               );
               font.drawCentered(arranging ? "Остановить" : "Разложить всё", panelX + 59.0F, arrangeY + 5.5F, 6.5F, ColorUtil.getColor(255, 0.9F));
               Render2D.endOverlay();
            }
         }
      }
   }

   public static void JGruYmBE(DrawContext context, ItemStack stack, float centerX, float centerY, float scaleFix) {
      Matrix3x2fStack matrices = context.getMatrices();
      matrices.pushMatrix();
      matrices.translate(centerX * scaleFix, centerY * scaleFix);
      matrices.scale(scaleFix, scaleFix);
      context.drawItem(stack, -8, -8);
      matrices.popMatrix();
   }

   public static boolean BT2avDfux(float mouseX, float mouseY, float x, float y, float w, float h) {
      return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
   }
}
