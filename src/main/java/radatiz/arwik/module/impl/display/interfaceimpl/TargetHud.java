package radatiz.arwik.module.impl.display.interfaceimpl;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.text.MutableText;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.impl.combat.AttackAura;
import radatiz.arwik.module.impl.display.InterFace;
import radatiz.arwik.module.impl.utils.NameProtect;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.ServerUtil;
import radatiz.arwik.utils.render.ItemRender;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class TargetHud implements element {
   public static final float HEAD_SIZE = 20.0F;
   public static final float PADDING = 4.5F;
   public static final float GAP = 7.0F;
   public static final float RIGHT_PAD = 7.0F;
   public static final float BAR_HEIGHT = 4.0F;
   public static final float NAME_SIZE = 7.0F;
   public static final float HP_SIZE = 6.0F;
   public static final float SLOT_SIZE = 9.0F;
   public static final float SLOT_GAP = 0.0F;
   public static final float SLOT_PAD = 2.5F;
   public static final float SLOT_RAD = 2.0F;
   public static final float CONT_RAD = 3.0F;
   public static final float PANEL_RAD = 6.0F;
   public static final float BLUR_RADIUS = 20.0F;
   public final Animation alphaAnim = new Animation();
   public final Animation hpAnim = new Animation();
   public final Animation goldenAlphaAnim = new Animation();
   public int lastTargetHurtTime;
   public final List<TargetHud.HeadParticle> headParticles = new ArrayList<>();
   public long lastParticleUpdateNs = System.nanoTime();
   public LivingEntity particleTarget;
   public LivingEntity lastTarget;
   public int cachedBarThemeColor = ColorUtil.getColor(124, 91, 242, 255);
   public float S = 1.0F;

   @Override
   public void onRender(DragSetting dragSetting, InterFace interFace) {
   }

   public void onRender(DragSetting drag, InterFace interFace, EventDisplay eventDisplay) {
      this.S = InterFace.getInstance().sizeHud.getValue();
      if (mc.player == null) {
         this.headParticles.clear();
         this.lastTargetHurtTime = 0;
         drag.active = false;
         drag.size.set(0.0F, 0.0F);
      } else {
         boolean chatOpen = mc.currentScreen instanceof ChatScreen;
         LivingEntity hovered = null;
         if (Client.get().moduleManager().get(AttackAura.class).isEnabled() && AttackAura.target != null) {
            hovered = AttackAura.target;
         }

         if (AttackAura.target == null && mc.targetedEntity != null) {
            hovered = mc.targetedEntity.getEntity();
         }

         if (chatOpen) {
            hovered = mc.player;
         }

         if (hovered != null && (mc.world == null || hovered.isRemoved())) {
            hovered = null;
         }

         boolean showTargetHud = hovered != null;
         LivingEntity target;
         if (showTargetHud) {
            target = hovered;
            this.lastTarget = hovered;
         } else {
            target = this.lastTarget;
         }

         float alpha;
         if (showTargetHud) {
            this.alphaAnim.update();
            this.alphaAnim.run(1.0, 0.25, Easings.QUAD_OUT, true);
            alpha = MathHelper.clamp(this.alphaAnim.get(), 0.0F, 1.0F);
         } else {
            this.alphaAnim.update();
            this.alphaAnim.run(0.0, 1.0, Easings.QUAD_IN_OUT, true);
            alpha = MathHelper.clamp(this.alphaAnim.get(), 0.0F, 1.0F);
         }

         if (target != null && !(alpha <= 0.01F)) {
            float maxHealth = Math.max(1.0F, target.getMaxHealth());
            float rawHealth = this.DiaXinVKKa(target);
            float animHealth = MathHelper.clamp(rawHealth, 0.0F, maxHealth);
            int colorTheme = ColorUtil.getClientColor(1);
            if (showTargetHud) {
               this.cachedBarThemeColor = colorTheme;
            }

            int barColor = this.cachedBarThemeColor;
            String name = target.getName()
               .getString()
               .replace(
                  mc.player.getName().getString(),
                  Client.get().moduleManager().get(NameProtect.class).isEnabled() ? "PastaX Client" : mc.player.getName().getString()
               );
            String hpValue = ServerUtil.isCopyTime() ? String.format("%.0f", animHealth) : (target.isInvisible() ? "null" : String.format("%.0f", animHealth));
            String hpText = "HP: " + hpValue;
            float x = drag.position.x;
            float y = drag.position.y + (1.0F - alpha) * 10.0F * this.S;
            float headSize = 20.0F * this.S;
            float padding = 4.5F * this.S;
            float gap = 7.0F * this.S;
            float rightPad = 7.0F * this.S;
            float nameSize = 7.0F * this.S;
            float hpSize = 6.0F * this.S;
            float textW = Math.max(Fonts.sf_regular.getWidth(name, nameSize), Fonts.sf_regular.getWidth(hpText, hpSize));
            float width = Math.max(90.0F * this.S, padding + headSize + gap + textW + rightPad);
            float height = headSize + padding * 2.0F;
            drag.size.set(width, height);
            drag.active = true;
            float headX = x + padding;
            float headY = y + padding;
            float textX = headX + headSize + gap - 2.0F * this.S;
            float nameY = y + 2.7F * this.S;
            float hpTextY = nameY + 9.0F * this.S;
            float barY = headY + headSize - 4.0F * this.S - 0.5F * this.S;
            float barW = width - (textX - x) - rightPad;
            float healthProgress = MathHelper.clamp(rawHealth / maxHealth, 0.0F, 1.0F);
            float barFillTarget = healthProgress * barW;
            this.hpAnim.update();
            this.hpAnim.run(barFillTarget, 0.5, Easings.BACK_OUT);
            float barFill = MathHelper.clamp(this.hpAnim.get(), 0.0F, barW);
            int drawAlpha = (int)(255.0F * alpha);
            float bgAlpha = InterFace.getInstance().alphaHUD.getValue();
            int bgColor = ColorUtil.getColor(4, 4, 6, Math.round(240.0F * alpha * bgAlpha));
            int barBg = ColorUtil.getColor(40, 42, 55, Math.round(180.0F * alpha * bgAlpha));
            RenderUtil.Blur.glass(x, y, width, height, alpha, 6.0F * this.S, ColorUtil.replAlpha(-16777216, alpha * bgAlpha), 20.0F * this.S, 1.0F, 1.0F, 4.0F);
            RenderUtil.Render2D.rect(x, y, width, height, bgColor, 6.0F * this.S);
            float hurtPercent = 0.0F;
            if (target.hurtTime > 0) {
               hurtPercent = MathHelper.clamp(target.hurtTime / 10.0F * 0.55F, 0.0F, 0.55F);
            }

            this.q1PjZ3Qidy(target, headX, headY, headSize, alpha, hurtPercent, eventDisplay.getPartialTicks());
            Fonts.sf_regular.draw(name, textX, nameY, nameSize, ColorUtil.getColor(255, 255, 255, drawAlpha));
            Fonts.sf_regular.draw(hpText, textX, hpTextY, hpSize, ColorUtil.getColor(160, 165, 175, drawAlpha));
            float currentAbsorption = Math.max(0.0F, target.getAbsorptionAmount());
            this.goldenAlphaAnim.update();
            this.goldenAlphaAnim.run(currentAbsorption > 0.0F ? 1.0 : 0.0, currentAbsorption > 0.0F ? 0.12 : 0.2, Easings.QUAD_OUT, true);
            float goldenAlpha = MathHelper.clamp(this.goldenAlphaAnim.get(), 0.0F, 1.0F);
            if (goldenAlpha > 0.01F) {
               int abVal = (int)currentAbsorption;
               String abText = "+" + abVal + "AB";
               float abTW = Fonts.sf_regular.getWidth(abText, hpSize);
               float abX = textX + barW - abTW;
               int gAlpha = (int)(255.0F * goldenAlpha * alpha);
               int left = ColorUtil.getColor(236, 183, 39, gAlpha);
               int right = ColorUtil.getColor(200, 140, 20, gAlpha);
               Fonts.sf_regular.drawGRS(abText, abX, hpTextY, left, right, hpSize);
            }

            RenderUtil.Render2D.rect(textX, barY, barW, 4.0F * this.S, barBg, 1.5F * this.S);
            if (barFill > 1.0F) {
               int fillL = ColorUtil.multAlpha(ColorUtil.multDark(barColor, 0.5F), alpha);
               int fillR = ColorUtil.multAlpha(barColor, alpha);
               RenderUtil.Render2D.gradientRect(textX, barY, barFill, 4.0F * this.S, new int[]{fillL, fillR, fillR, fillL}, 1.5F * this.S);
            }

            float slotSize = 9.0F * this.S;
            float slotGap = 0.0F * this.S;
            float slotPad = 2.5F * this.S;
            float armorContH = slotPad * 2.0F + slotSize;
            float itemY = y - slotSize - slotPad;
            float itemScale = 0.51875F * alpha;
            if (itemScale > 0.01F) {
               ItemStack mainHand = target.getMainHandStack();
               ItemStack offHand = target.getOffHandStack();
               float armorContW = slotPad * 2.0F + 4.0F * slotSize + 3.0F * slotGap;
               float armorContX = x - 1.0F * this.S;
               float handContW = slotPad * 2.0F + 2.0F * slotSize + slotGap;
               float handContX = armorContX + armorContW - 4.0F * this.S;
               int idx = 0;
               EquipmentSlot[] armorSlots = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

               for (EquipmentSlot slot : armorSlots) {
                  ItemStack stack = target.getEquippedStack(slot);
                  float sx = armorContX + slotPad + idx * (slotSize + slotGap);
                  float sy = itemY + slotPad;
                  this.AcsFykvNw(eventDisplay, stack, sx, sy, slotSize, itemScale);
                  idx++;
               }

               ItemStack[] hands = new ItemStack[]{mainHand, offHand};

               for (int i = 0; i < 2; i++) {
                  float sx = handContX + slotPad + i * (slotSize + slotGap);
                  float sy = itemY + slotPad;
                  if (!hands[i].isEmpty()) {
                     this.AcsFykvNw(eventDisplay, hands[i], sx, sy, slotSize, itemScale);
                  }
               }
            }

            this.dZTSuBx(target, headX, headY, headSize, alpha, barColor);
         } else {
            this.headParticles.clear();
            this.lastTargetHurtTime = 0;
            this.lastTarget = null;
            drag.active = false;
            drag.size.set(0.0F, 0.0F);
            this.goldenAlphaAnim.set(0.0);
         }
      }
   }

   public void q1PjZ3Qidy(LivingEntity target, float headX, float headY, float headSize, float alpha, float hurtPercent, float partialTicks) {
      if (target instanceof PlayerEntity) {
         try {
            Object rendererObj = mc.getEntityRenderDispatcher().getRenderer(target);
            if (!(rendererObj instanceof LivingEntityRenderer)) {
               return;
            }

            LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?> renderer = (LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>)rendererObj;
            LivingEntityRenderState state = (LivingEntityRenderState)renderer.getAndUpdateRenderState(target, partialTicks);
            Identifier textureLocation = renderer.getTexture(state);
            int color = ColorUtil.getColor(255, 255, 255, Math.round(255.0F * alpha));
            if (alpha > 0.01F) {
               boolean base = this.VYw1jiZg(textureLocation, headX, headY, headSize, 0.125F, 0.125F, 0.25F, 0.25F, color);
               boolean overlay = this.VYw1jiZg(textureLocation, headX, headY, headSize, 0.625F, 0.125F, 0.75F, 0.25F, color);
               if (!base && !overlay) {
                  RenderUtil.Images.texture(textureLocation, headX, headY, headSize, headSize, 0.0F, 5.0F, color);
               }
            }

            if (hurtPercent > 0.01F) {
               int hurtAlpha = Math.round(hurtPercent * 180.0F * alpha);
               RenderUtil.Render2D.rect(headX, headY, headSize, headSize, ColorUtil.getColor(255, 60, 60, hurtAlpha), headSize * 0.25F);
            }
         } catch (Exception var15) {
         }
      } else {
         String targetName = target.getName().getString();
         String letter = !targetName.isEmpty() ? targetName.substring(0, 1).toUpperCase() : "?";
         float tw = Fonts.sf_regular.getWidth(letter, 10.0F * this.S);
         RenderUtil.Render2D.rect(headX, headY, headSize, headSize, ColorUtil.getColor(128, 128, 128, Math.round(24.0F * alpha)), headSize * 0.2F);
         Fonts.sf_regular
            .draw(letter, headX + (headSize - tw) * 0.5F + 0.5F, headY + 4.5F * this.S, 10.0F * this.S, ColorUtil.multAlpha(ColorUtil.getColor(255), alpha));
      }
   }

   public boolean VYw1jiZg(Identifier texture, float x, float y, float size, float u0, float v0, float u1, float v1, int color) {
      if (texture != null && color >>> 24 != 0) {
         RenderUtil.Images.texture(texture, x, y, size, size, u0, v0, u1, v1, color, 0.0F, 5.0F);
         return true;
      } else {
         return false;
      }
   }

   public void AcsFykvNw(EventDisplay eventDisplay, ItemStack stack, float slotX, float slotY, float slotSize, float itemScale) {
      if (!stack.isEmpty()) {
         float itemScreenSize = 16.0F * itemScale;
         float offsetX = slotX + (slotSize - itemScreenSize) / 2.0F;
         float offsetY = slotY + (slotSize - itemScreenSize) / 2.0F;
         ItemRender.drawItemWithContext(eventDisplay.getDrawContext(), stack, offsetX, offsetY, itemScale, itemScale);
      }
   }

   public float DiaXinVKKa(LivingEntity entity) {
      float hp = entity.getHealth() + entity.getAbsorptionAmount();
      if (entity instanceof PlayerEntity player && mc.world != null) {
         ScoreboardObjective scoreBoard = mc.world.getScoreboard().getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME);
         if (scoreBoard != null) {
            MutableText text = ReadableScoreboardScore.getFormattedScore(
               mc.world.getScoreboard().getScore(player, scoreBoard), scoreBoard.getNumberFormatOr(StyledNumberFormat.EMPTY)
            );

            try {
               hp = Float.parseFloat(ColorUtil.removeFormatting(text.getString()));
            } catch (Exception var7) {
            }
         }
      }

      return MathHelper.clamp(hp, 0.0F, entity.getMaxHealth() + entity.getAbsorptionAmount());
   }

   public void dZTSuBx(LivingEntity target, float headX, float headY, float headSize, float alpha, int themeColor) {
      if (target != null && !(alpha <= 0.02F)) {
         long now = System.nanoTime();
         float deltaTicks = MathHelper.clamp((float)(now - this.lastParticleUpdateNs) / 1.0E9F * 60.0F, 0.2F, 3.0F);
         this.lastParticleUpdateNs = now;
         if (this.particleTarget != target) {
            this.headParticles.clear();
            this.particleTarget = target;
            this.lastTargetHurtTime = Math.max(0, target.hurtTime);
         }

         ThreadLocalRandom random = ThreadLocalRandom.current();
         float centerX = headX + headSize * 0.5F;
         float centerY = headY + headSize * 0.5F;
         int hurtTime = Math.max(0, target.hurtTime);
         boolean spawnBurst = hurtTime > 0 && (hurtTime > this.lastTargetHurtTime || hurtTime % 3 == 0);
         this.lastTargetHurtTime = hurtTime;
         if (spawnBurst) {
            int burstCount = 1 + random.nextInt(2);

            for (int n = 0; n < burstCount && this.headParticles.size() < 14; n++) {
               float angle = (float)(random.nextDouble() * Math.PI * 2.0);
               float radius = random.nextFloat() * headSize * 0.24F;
               float spreadAngle = (float)(random.nextDouble() * Math.PI * 2.0);
               float speed = 0.58F + random.nextFloat() * 0.9F;
               TargetHud.HeadParticle p = new TargetHud.HeadParticle();
               p.x = centerX + (float)Math.cos(angle) * radius;
               p.y = centerY + (float)Math.sin(angle) * radius;
               p.vx = (float)Math.cos(spreadAngle) * speed + (p.x - centerX) * 0.025F;
               p.vy = (float)Math.sin(spreadAngle) * speed + (p.y - centerY) * 0.025F;
               p.size = 3.8F + random.nextFloat() * 1.4F;
               p.age = 0.0F;
               p.maxAge = 74.0F + random.nextFloat() * 42.0F;
               this.headParticles.add(p);
            }
         }

         for (int i = this.headParticles.size() - 1; i >= 0; i--) {
            TargetHud.HeadParticle p = this.headParticles.get(i);
            p.age += deltaTicks;
            if (p.age >= p.maxAge) {
               this.headParticles.remove(i);
            } else {
               p.x = p.x + p.vx * deltaTicks;
               p.y = p.y + p.vy * deltaTicks;
               p.vx = p.vx * (float)Math.pow(0.975F, deltaTicks);
               p.vy = p.vy * (float)Math.pow(0.975F, deltaTicks);
               p.vy += 0.0012F * deltaTicks;
               float life = 1.0F - p.age / p.maxAge;
               float smoothLife = life * life * (3.0F - 2.0F * life);
               float particleAlpha = alpha * smoothLife;
               if (!(particleAlpha <= 0.02F)) {
                  float drawX = p.x - p.size * 0.5F;
                  float drawY = p.y - p.size * 0.5F;
                  int coreColor = ColorUtil.multAlpha(themeColor, particleAlpha * 0.58F);
                  RenderUtil.Render2D.rect(drawX, drawY, p.size, p.size, coreColor, p.size * 0.45F);
               }
            }
         }
      } else {
         this.headParticles.clear();
         this.particleTarget = target;
         this.lastTargetHurtTime = 0;
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class HeadParticle {
      public float x;
      public float y;
      public float vx;
      public float vy;
      public float size;
      public float age;
      public float maxAge;
   }
}
