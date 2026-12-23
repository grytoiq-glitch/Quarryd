package radatiz.arwik.module.impl.display.interfaceimpl;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ChatScreen;
import radatiz.arwik.Client;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.impl.display.InterFace;
import radatiz.arwik.theme.ThemeColor;
import radatiz.arwik.utils.animation.satoshi.Direction;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class ArrayListHud implements element {
   public static float S = 1.0F;

   public static float hisdtVYUWK() {
      float opacity = ThemeColor.getOpacity();
      return opacity < 0.98F ? opacity : 0.98F;
   }

   @Override
   public void onRender(DragSetting dragSetting, InterFace interFace) {
      if (mc.player != null && mc.world != null) {
         S = InterFace.getInstance().sizeHud.getValue();
         float TEXT_SIZE = 7.0F * S;
         float ROW_H = 12.0F * S;
         float BAR_W = Math.max(1.0F, 1.0F * S);
         float ROW_RADIUS = 4.0F * S;
         List<Module> activeModules = Client.get()
            .moduleManager()
            .values()
            .stream()
            .filter(module -> module.getAnimation().getOutput() > 0.0F && module.getCategory() != Category.RENDER)
            .sorted((m1, m2) -> {
               int width1 = (int)Fonts.sf_regular.getWidth(m1.getBigName(), TEXT_SIZE);
               int width2 = (int)Fonts.sf_regular.getWidth(m2.getBigName(), TEXT_SIZE);
               return Integer.compare(width2, width1);
            })
            .toList();
         boolean chatOpen = mc.currentScreen instanceof ChatScreen;
         if (activeModules.isEmpty() && !chatOpen) {
            dragSetting.active = false;
         } else {
            dragSetting.active = true;
            float maxTextW = 0.0F;

            for (Module module : activeModules) {
               maxTextW = Math.max(maxTextW, Fonts.sf_regular.getWidth(module.getBigName(), TEXT_SIZE));
            }

            float listW = maxTextW + 11.0F * S;
            float dragX = dragSetting.position.x;
            float dragY = dragSetting.position.y;
            float scaleFix = mc.getWindow().getScaleFactor();
            int screenWidth = (int)(mc.getWindow().getScaledWidth() / scaleFix);
            boolean rightSide = dragX + listW / 2.0F > screenWidth / 2.0F;
            float yOffset = dragY;

            for (Module module : activeModules) {
               module.animation15.setDirection(module.isEnabled() ? Direction.FORWARDS : Direction.BACKWARDS);
               String moduleName = module.getBigName();
               float textWidth = Fonts.sf_regular.getWidth(moduleName, TEXT_SIZE);
               float mAnim = module.animation15.getOutput();
               if (!(mAnim <= 0.0F)) {
                  float xPosition = rightSide ? dragX + listW - 5.0F * S - (textWidth + 4.0F * S) - 2.0F * S : dragX + 7.0F * S + 2.0F * S;
                  float rowW = textWidth + 8.0F * S;
                  RenderUtil.Blur.blur(
                     xPosition - 2.0F * S,
                     yOffset - 1.0F * S,
                     rowW,
                     ROW_H,
                     mAnim,
                     ROW_RADIUS,
                     ColorUtil.replAlpha(-16777216, InterFace.getInstance().alphaHUD.getValue() * mAnim)
                  );
                  Fonts.sf_regular.draw(moduleName, xPosition + 1.5F * S, yOffset + 0.5F * S, TEXT_SIZE, ThemeColor.getTextColor(mAnim));
                  yOffset += (ROW_H + 0.5F * S) * mAnim;
               }
            }

            float listH = Math.max(yOffset - dragY, ROW_H);
            if (!activeModules.isEmpty()) {
               float barX = rightSide ? dragX + listW - 5.0F * S : dragX + 4.0F * S;
               RenderUtil.Blur.blur(
                  barX - 2.0F * S,
                  dragY - 1.0F * S - 2.0F * S,
                  BAR_W + 4.0F * S,
                  listH + 4.0F * S,
                  1.0F,
                  2.0F * S,
                  ColorUtil.replAlpha(-16777216, InterFace.getInstance().alphaHUD.getValue())
               );
               RenderUtil.Render2D.rect(barX, dragY - 1.0F * S, BAR_W, listH, ThemeColor.getHudColor(), 3.0F * S);
            }

            dragSetting.size.set(listW, listH);
         }
      }
   }
}
