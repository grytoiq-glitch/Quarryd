package radatiz.arwik.module.impl.display.interfaceimpl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.impl.combat.UseTracker;
import radatiz.arwik.module.impl.display.InterFace;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.animation.satoshi.Animation;
import radatiz.arwik.utils.animation.satoshi.Direction;
import radatiz.arwik.utils.animation.satoshi.EaseInOutQuad;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.other.UseCooldowns;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.RollingText;
import radatiz.arwik.utils.render.font.Font;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class UseTrackerHud implements element {
   public static float S = 1.0F;
   public static float H = 16.0F * S;
   public static float MIN_W = 60.0F * S;
   public static float RADIUS = 5.0F * S;
   public static float BASE_H = 4.0F * S;
   public static float TITLE_TEXT = 7.0F * S;
   public static float TITLE_ICON = 5.0F * S;
   public static float ROW_TEXT = 6.5F * S;
   public static float TITLE_ICON_X = 5.0F * S;
   public static float TITLE_ICON_Y = 5.5F * S;
   public static float TITLE_TEXT_X = 12.5F * S;
   public static float TITLE_TEXT_Y = 3.4F * S;
   public static float ROW_HEIGHT = 14.0F * S;
   public static float ROW_BASE_W = 22.0F * S;
   public static float ROW_PADDING_X = 5.0F * S;
   public static float ROW_START_Y = 5.0F * S;
   public static float ROW_ANIM_OFFSET = 15.0F * S;
   public static float HEAD_TEXT_X = 15.0F * S;
   public static float HEAD_ICON_Y = 0.9F * S;
   public static float SEP_PADDING_X = 4.0F * S;
   public static float SEP_OFFSET_Y = 3.2F * S;
   public final Animation animation1 = new EaseInOutQuad(300, 1.0);
   public final Animation animation2 = new EaseInOutQuad(300, 1.0);
   public float widthAnim = 0.0F;
   public final radatiz.arwik.utils.animation.Animation headAnimation = new radatiz.arwik.utils.animation.Animation();
   public String head = "";
   public final Map<String, UseTrackerHud.Row> rows = new LinkedHashMap<>();

   @Override
   public void onRender(DragSetting dragSetting, InterFace interFace) {
      UseTracker tracker = UseTracker.getInstance();
      S = InterFace.getInstance().sizeHud.getValue();
      H = 16.0F * S;
      MIN_W = 60.0F * S;
      RADIUS = 5.0F * S;
      BASE_H = 4.0F * S;
      TITLE_TEXT = 7.0F * S;
      TITLE_ICON = 5.0F * S;
      ROW_TEXT = 6.5F * S;
      TITLE_ICON_X = 5.0F * S;
      TITLE_ICON_Y = 5.5F * S;
      TITLE_TEXT_X = 12.5F * S;
      TITLE_TEXT_Y = 3.4F * S;
      ROW_HEIGHT = 14.0F * S;
      ROW_BASE_W = 22.0F * S;
      ROW_PADDING_X = 5.0F * S;
      ROW_START_Y = 5.0F * S;
      ROW_ANIM_OFFSET = 15.0F * S;
      HEAD_TEXT_X = 15.0F * S;
      HEAD_ICON_Y = 0.9F * S;
      SEP_PADDING_X = 4.0F * S;
      SEP_OFFSET_Y = 3.2F * S;
      this.rows.values().forEach(rowx -> rowx.active = false);
      boolean hasTarget = tracker.hasTarget();
      if (hasTarget) {
         for (UseCooldowns.Item item : UseCooldowns.Item.values()) {
            int left = tracker.remaining(item);
            if (left > 0) {
               UseTrackerHud.Row row = this.rows.computeIfAbsent(item.name(), k -> new UseTrackerHud.Row());
               row.label = item.label;
               row.color = ColorUtil.getColor(240);
               row.time.set(Smu4BbHxSOt(left));
               row.active = true;
            }
         }

         PlayerEntity player = tracker.getTargetPlayer();
         if (player != null) {
            for (UseCooldowns.Buff buff : UseCooldowns.Buff.values()) {
               if (tracker.buffs.getValue(buff.label)) {
                  StatusEffectInstance effect = player.getStatusEffect(buff.effect);
                  if (effect != null) {
                     UseTrackerHud.Row row = this.rows.computeIfAbsent(buff.name(), k -> new UseTrackerHud.Row());
                     row.label = buff.label + UjlY7BG(effect.getAmplifier() + 1);
                     row.color = buff.color;
                     row.time.set(Smu4BbHxSOt(effect.getDuration() / 20));
                     row.active = true;
                  }
               }
            }
         }
      }

      String targetName = hasTarget ? tracker.getTargetName() : "";
      if (!targetName.isEmpty()) {
         this.head = targetName;
      }

      this.headAnimation.update();
      this.headAnimation.run(targetName.isEmpty() ? 0.0 : 1.0, 0.12F, Easings.QUAD_OUT);
      float ha = this.headAnimation.get();
      boolean isEmpty = ha <= 0.01F && this.rows.values().stream().noneMatch(rowx -> rowx.active);
      float x = dragSetting.position.x;
      float y = dragSetting.position.y;
      boolean closeCondition = isEmpty && !(mc.currentScreen instanceof ChatScreen);
      this.animation1.setDirection(closeCondition ? Direction.BACKWARDS : Direction.FORWARDS);
      this.animation2.setDirection(mc.currentScreen instanceof ChatScreen && isEmpty ? Direction.FORWARDS : Direction.BACKWARDS);
      dragSetting.active = !closeCondition;
      float alpha = this.animation1.getOutput();
      if (closeCondition && alpha == 0.0F) {
         this.rows.clear();
         this.head = "";
      } else {
         float alpha2 = this.animation2.getOutput();
         RenderUtil.Render2D.glow(x, y, MIN_W, H, ColorUtil.replAlpha(ColorUtil.getColor(0), alpha2 * 0.1F), RADIUS, 12.0F, 1.0F);
         RenderUtil.Blur.blur(x, y, MIN_W, H, alpha2, RADIUS, ColorUtil.replAlpha(-16777216, alpha2 * InterFace.getInstance().alphaHUD.getValue()));
         Font font = Fonts.sf_regular;
         Fonts.nightix_2.draw("V", x + TITLE_ICON_X, y + TITLE_ICON_Y, TITLE_ICON, ColorUtil.replAlpha(ColorUtil.client(), alpha2));
         font.draw("User Tracker", x + TITLE_TEXT_X, y + TITLE_TEXT_Y, TITLE_TEXT, ColorUtil.multAlpha(ColorUtil.getColor(240), alpha2));
         float h = BASE_H;
         float w = 0.0F;
         List<String> toRemove = new ArrayList<>();

         for (Entry<String, UseTrackerHud.Row> entry : this.rows.entrySet()) {
            UseTrackerHud.Row row = entry.getValue();
            row.animation.update();
            row.animation.run(row.active ? 1.0 : 0.0, 0.12F, Easings.QUAD_OUT);
            float a = row.animation.get();
            if (a <= 0.01F && !row.active) {
               toRemove.add(entry.getKey());
            } else {
               float rowW = ROW_BASE_W + font.getWidth(row.label, ROW_TEXT) + row.time.width(font, ROW_TEXT);
               w = Math.max(w, rowW * a);
               h += ROW_HEIGHT * a;
            }
         }

         toRemove.forEach(this.rows::remove);
         if (ha > 0.01F) {
            w = Math.max(w, (ROW_BASE_W + font.getWidth(this.head, ROW_TEXT)) * ha);
            h += ROW_HEIGHT * ha;
         }

         this.widthAnim = this.widthAnim + (w - this.widthAnim) * 0.2F;
         RenderUtil.Render2D.glow(x, y, this.widthAnim, h - 0.5F, ColorUtil.replAlpha(ColorUtil.getColor(0), alpha * 0.1F), RADIUS, 12.0F, 1.0F);
         RenderUtil.Blur.blur(x, y, this.widthAnim, h, alpha, RADIUS, ColorUtil.replAlpha(-16777216, alpha * InterFace.getInstance().alphaHUD.getValue()));
         float offsetY = y + ROW_START_Y;
         float offsetY2 = 0.0F;
         if (ha > 0.01F) {
            float addX = 0.0F;
            Fonts.category.draw("Q", x + ROW_PADDING_X - addX, offsetY + HEAD_ICON_Y, ROW_TEXT, ColorUtil.replAlpha(ColorUtil.client(), alpha * ha));
            font.draw(this.head, x + HEAD_TEXT_X - addX, offsetY, ROW_TEXT, ColorUtil.getColor(240, alpha * ha));
            offsetY += ROW_HEIGHT * ha;
            offsetY2 += ROW_HEIGHT * ha;
         }

         boolean firstRow = ha <= 0.01F;

         for (UseTrackerHud.Row row : this.rows.values()) {
            float a = row.animation.get();
            if (!(a <= 0.01F) || row.active) {
               float addX = ROW_ANIM_OFFSET - ROW_ANIM_OFFSET * a;
               font.draw(row.label, x + ROW_PADDING_X - addX, offsetY, ROW_TEXT, ColorUtil.replAlpha(row.color, alpha * a));
               row.time
                  .draw(font, x + addX - ROW_PADDING_X + this.widthAnim - row.time.width(font, ROW_TEXT), offsetY, ROW_TEXT, ColorUtil.getColor(200, alpha * a));
               if (!firstRow) {
                  RenderUtil.Render2D.rect(
                     x + SEP_PADDING_X + addX,
                     offsetY - SEP_OFFSET_Y,
                     this.widthAnim - SEP_PADDING_X * 2.0F - addX,
                     0.5F,
                     ColorUtil.getColor(255, 0.05F * alpha * a),
                     1.0F
                  );
               }

               firstRow = false;
               offsetY += ROW_HEIGHT * a;
               offsetY2 += ROW_HEIGHT * a;
            }
         }

         dragSetting.size
            .set(ColorUtil.overCol((int)Math.max(this.widthAnim, 20.0F * S), (int)MIN_W, alpha2), ColorUtil.overCol((int)offsetY2, (int)H, alpha2));
      }
   }

   public static String Smu4BbHxSOt(int seconds) {
      return String.format("%d:%02d", seconds / 60, seconds % 60);
   }

   public static String UjlY7BG(int level) {
      return switch (level) {
         case 1 -> "";
         case 2 -> " II";
         case 3 -> " III";
         case 4 -> " IV";
         case 5 -> " V";
         default -> " " + level;
      };
   }

   @Environment(EnvType.CLIENT)
   public static class Row {
      public final RollingText time = new RollingText();
      public final radatiz.arwik.utils.animation.Animation animation = new radatiz.arwik.utils.animation.Animation();
      public boolean active;
      public String label = "";
      public int color;
   }
}
