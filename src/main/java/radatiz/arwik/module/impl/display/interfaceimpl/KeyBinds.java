package radatiz.arwik.module.impl.display.interfaceimpl;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ChatScreen;
import radatiz.arwik.Client;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.impl.display.InterFace;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.satoshi.Direction;
import radatiz.arwik.utils.animation.satoshi.EaseInOutQuad;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.Keyboard;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Font;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class KeyBinds implements element {
   public static float S = 1.0F;
   public static float H = 16.0F * S;
   public static float MIN_W = 50.0F * S;
   public static float RADIUS = 5.0F * S;
   public static float TITLE_TEXT = 7.0F * S;
   public static float TITLE_ICON = 5.0F * S;
   public static float ROW_TEXT = 6.5F * S;
   public static float TITLE_ICON_X = 5.0F * S;
   public static float TITLE_ICON_Y = 5.5F * S;
   public static float TITLE_TEXT_X = 12.5F * S;
   public static float TITLE_TEXT_Y = 3.4F * S;
   public static float ROW_HEIGHT = 14.0F * S;
   public static float ROW_BASE_W = 27.0F * S;
   public static float ROW_PADDING_X = 5.0F * S;
   public static float ROW_START_Y = 5.0F * S;
   public static float ROW_ANIM_OFFSET = 15.0F * S;
   public static float ICON_PADDING = 4.0F * S;
   public static float ICON_OFFSET_Y = 0.9F * S;
   public static float SEP_PADDING_X = 4.0F * S;
   public static float SEP_OFFSET_Y = 3.2F * S;
   public Animation openAnimation = new Animation();
   public radatiz.arwik.utils.animation.satoshi.Animation animation1 = new EaseInOutQuad(300, 1.0);
   public radatiz.arwik.utils.animation.satoshi.Animation animation2 = new EaseInOutQuad(300, 1.0);

   @Override
   public void onRender(DragSetting dragSetting, InterFace interFace) {
      S = InterFace.getInstance().sizeHud.getValue();
      H = 16.0F * S;
      MIN_W = 50.0F * S;
      RADIUS = 5.0F * S;
      TITLE_TEXT = 7.0F * S;
      TITLE_ICON = 5.0F * S;
      ROW_TEXT = 6.5F * S;
      TITLE_ICON_X = 5.0F * S;
      TITLE_ICON_Y = 5.5F * S;
      TITLE_TEXT_X = 12.5F * S;
      TITLE_TEXT_Y = 3.4F * S;
      ROW_HEIGHT = 14.0F * S;
      ROW_BASE_W = 27.0F * S;
      ROW_PADDING_X = 5.0F * S;
      ROW_START_Y = 5.0F * S;
      ROW_ANIM_OFFSET = 15.0F * S;
      ICON_PADDING = 4.0F * S;
      ICON_OFFSET_Y = 0.9F * S;
      SEP_PADDING_X = 4.0F * S;
      SEP_OFFSET_Y = 3.2F * S;
      List<Module> modules = Client.get()
         .moduleManager()
         .values()
         .stream()
         .filter(mx -> mx.getKey() > 0 && !mx.getName().equalsIgnoreCase("ClickGui") && (mx.isEnabled() || mx.getAnimation().getOutput() > 0.0F))
         .sorted(Comparator.<Module>comparingInt(mx -> mx.getName().length() + Keyboard.keyName(mx.getKey()).length()).reversed())
         .collect(Collectors.toList());
      boolean isEmpty = modules.isEmpty();
      float x = dragSetting.position.x;
      float y = dragSetting.position.y;
      boolean closeCondition = isEmpty && !(mc.currentScreen instanceof ChatScreen);
      this.animation1.setDirection(closeCondition ? Direction.BACKWARDS : Direction.FORWARDS);
      this.animation2.setDirection(mc.currentScreen instanceof ChatScreen && isEmpty ? Direction.FORWARDS : Direction.BACKWARDS);
      dragSetting.active = !closeCondition;
      float alpha = this.animation1.getOutput();
      if (!closeCondition || alpha != 0.0F) {
         float alpha2 = this.animation2.getOutput();
         RenderUtil.Render2D.glow(x, y, MIN_W, H, ColorUtil.replAlpha(ColorUtil.getColor(0), alpha2 * 0.1F), RADIUS, 12.0F, 1.0F);
         RenderUtil.Blur.blur(x, y, MIN_W, H, alpha2, RADIUS, ColorUtil.replAlpha(-16777216, alpha2 * InterFace.getInstance().alphaHUD.getValue()));
         Font font = Fonts.sf_regular;
         Font cat = Fonts.nightix_2;
         cat.draw("E", x + TITLE_ICON_X, y + TITLE_ICON_Y, TITLE_ICON, ColorUtil.replAlpha(ColorUtil.client(), alpha2));
         font.draw("Key binds", x + TITLE_TEXT_X, y + TITLE_TEXT_Y, TITLE_TEXT, ColorUtil.multAlpha(ColorUtil.getColor(240), alpha2));
         float h = 4.0F * S;
         float w = 0.0F;

         for (Module m : modules) {
            m.animation.setDirection(m.isEnabled() ? Direction.FORWARDS : Direction.BACKWARDS);
            float mAnim = m.getAnimation().getOutput();
            if (!(mAnim <= 0.0F)) {
               String name = m.getCategory().getIcon();
               float rowW = ROW_BASE_W
                  + font.getWidth(m.getBigName(), ROW_TEXT)
                  + font.getWidth(Keyboard.keyName(m.getKey()), ROW_TEXT)
                  + cat.getWidth(name, ROW_TEXT);
               w = Math.max(w, rowW * mAnim);
               h += ROW_HEIGHT * mAnim;
            }
         }

         RenderUtil.Render2D.glow(x, y, w, h - 0.5F, ColorUtil.replAlpha(ColorUtil.getColor(0), alpha * 0.1F), RADIUS, 12.0F, 1.0F);
         RenderUtil.Blur.blur(x, y, w, h, alpha, RADIUS, ColorUtil.replAlpha(-16777216, alpha * InterFace.getInstance().alphaHUD.getValue()));
         float offsetY = y + ROW_START_Y;
         float offsetY2 = 0.0F;

         for (Module mx : modules) {
            float mAnim = mx.getAnimation().getOutput();
            if (!(mAnim <= 0.0F)) {
               float addX = 0.0F;
               String name = mx.getCategory().getIcon();
               font.draw(mx.getBigName(), x + ROW_PADDING_X - addX, offsetY, ROW_TEXT, ColorUtil.getColor(240, alpha * mAnim));
               String key = Keyboard.keyName(mx.getKey());
               float keyWidth = font.getWidth(key, ROW_TEXT);
               float iconWidth = cat.getWidth(name, ROW_TEXT);
               font.draw(key, x + addX - ROW_PADDING_X + w - keyWidth - iconWidth - ICON_PADDING, offsetY, ROW_TEXT, ColorUtil.getColor(200, alpha * mAnim));
               cat.draw(
                  name, x + addX - ROW_PADDING_X + w - iconWidth, offsetY + ICON_OFFSET_Y, ROW_TEXT, ColorUtil.replAlpha(ColorUtil.client(), alpha * mAnim)
               );
               if (modules.getFirst() != mx) {
                  RenderUtil.Render2D.rect(
                     x + SEP_PADDING_X + addX,
                     offsetY - SEP_OFFSET_Y,
                     w - SEP_PADDING_X * 2.0F - addX,
                     0.5F,
                     ColorUtil.getColor(255, 0.05F * alpha * mAnim),
                     1.0F
                  );
               }

               offsetY += ROW_HEIGHT * mAnim;
               offsetY2 += ROW_HEIGHT * mAnim;
            }
         }

         dragSetting.size.set(ColorUtil.overCol((int)Math.max(w, 20.0F * S), (int)MIN_W, alpha2), ColorUtil.overCol((int)offsetY2, (int)H, alpha2));
      }
   }
}
