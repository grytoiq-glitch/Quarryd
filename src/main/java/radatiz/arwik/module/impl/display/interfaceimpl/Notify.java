package radatiz.arwik.module.impl.display.interfaceimpl;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3x2fStack;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.impl.display.InterFace;
import radatiz.arwik.theme.ThemeColor;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.colors.ColorFormatting;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.notification.NotificationManager;
import radatiz.arwik.utils.render.ItemRender;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class Notify implements element {
   public final Animation notifyGhostAnim = new Animation();
   public final Set<String> notifiedEffectExpiry = new HashSet<>();
   public final Map<String, Boolean> prevModuleStates = new HashMap<>();
   public boolean moduleStatesInitialized = false;
   public final Set<EquipmentSlot> armorNotified = new HashSet<>();
   public static float S = 1.0F;
   public static float FONT_GHOST = 5.5F * S;
   public static float FONT_MAIN = 6.5F * S;
   public static float RADIUS = 5.0F * S;
   public static float ITEM_H = 16.0F * S;
   public static float GLOW_H = 15.5F * S;
   public static float STEP_Y = 19.0F * S;
   public static float GHOST_W = 80.0F * S;
   public static float GHOST_H = 14.0F * S;
   public static float STACK_BASE_W = 24.0F * S;
   public static float ITEM_BASE_W = 12.0F * S;

   public void onTick(BooleanSetting notifModules, BooleanSetting notifArmor, BooleanSetting notifEffects) {
      if (mc.player != null && mc.world != null) {
         Collection<Module> allMods = Client.get().moduleManager().values();
         if (!this.moduleStatesInitialized) {
            for (Module m : allMods) {
               this.prevModuleStates.put(m.getName(), m.isEnabled());
            }

            this.moduleStatesInitialized = true;
         } else if (notifModules.getValue()) {
            for (Module m : allMods) {
               boolean prev = this.prevModuleStates.getOrDefault(m.getName(), false);
               boolean curr = m.isEnabled();
               if (prev != curr) {
                  switch (m.getCategory()) {
                     case COMBAT:
                        String var29 = "e";
                        break;
                     case MOVEMENT:
                        String var28 = "i";
                        break;
                     case PLAYER:
                        String var27 = "n";
                        break;
                     case OTHER:
                        String var26 = "l";
                        break;
                     case RENDER:
                        String var10000 = "u";
                        break;
                     default:
                        throw new MatchException(null, null);
                  }

                  NotificationManager.send(
                     "Функция " + m.getBigName() + (curr ? " активирована" : " деактивирована"), NotificationManager.Type.MODULE, m.getBigName()
                  );
               }

               this.prevModuleStates.put(m.getName(), curr);
            }
         } else {
            for (Module m : allMods) {
               this.prevModuleStates.put(m.getName(), m.isEnabled());
            }
         }

         if (notifArmor.getValue()) {
            EquipmentSlot[] slots = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

            for (EquipmentSlot slot : slots) {
               ItemStack stack = mc.player.getEquippedStack(slot);
               if (!stack.isEmpty() && stack.getMaxDamage() != 0) {
                  float dur = 1.0F - (float)stack.getDamage() / stack.getMaxDamage();
                  if (dur < 0.1F && !this.armorNotified.contains(slot)) {
                     this.armorNotified.add(slot);

                     String slotName = switch (slot) {
                        case HEAD -> "Шлем";
                        case CHEST -> "Нагрудник";
                        case LEGS -> "Поножи";
                        case FEET -> "Ботинки";
                        default -> slot.getName();
                     };
                     NotificationManager.send(slotName + " почти сломан!", NotificationManager.Type.WARNING, 5000L);
                  } else if (dur >= 0.1F) {
                     this.armorNotified.remove(slot);
                  }
               } else {
                  this.armorNotified.remove(slot);
               }
            }
         }

         if (notifEffects.getValue()) {
            for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
               String name = ((StatusEffect)effect.getEffectType().value()).getName().getString();
               int ticks = effect.getDuration();
               if (ticks > 0) {
                  if (ticks > 200) {
                     this.notifiedEffectExpiry.remove(name);
                  } else if (!this.notifiedEffectExpiry.contains(name)) {
                     this.notifiedEffectExpiry.add(name);
                     Identifier tex = tWoZpd(effect.getEffectType());
                     NotificationManager.send(name + " заканчивается!", NotificationManager.Type.EFFECT, tex, 4000L);
                  }
               }
            }
         }
      }
   }

   public void onRender(DragSetting drag, InterFace interFace, EventDisplay eventDisplay) {
      S = InterFace.getInstance().sizeHud.getValue();
      FONT_GHOST = 5.5F * S;
      FONT_MAIN = 6.5F * S;
      RADIUS = 5.0F * S;
      ITEM_H = 16.0F * S;
      GLOW_H = 15.5F * S;
      STEP_Y = 19.0F * S;
      GHOST_W = 80.0F * S;
      GHOST_H = 14.0F * S;
      STACK_BASE_W = 24.0F * S;
      ITEM_BASE_W = 12.0F * S;
      float targetScale = 2.0F;
      float currentScale = mc.getWindow().getScaleFactor();
      float scaleFix = targetScale / currentScale;
      int screenWidth = (int)(mc.getWindow().getScaledWidth() / scaleFix);
      float alpha = pvw0cXE();
      synchronized (NotificationManager.entries()) {
         List<NotificationManager.Entry> notifs = NotificationManager.entries();
         notifs.removeIf(ex -> ex.removing && ex.anim.get() <= 0.01F);

         for (NotificationManager.Entry e : notifs) {
            e.anim.update();
            if (e.isExpired()) {
               e.removing = true;
            }

            e.anim.run(e.removing ? 0.0 : 1.0, 0.15F, Easings.SINE_OUT);
         }

         float stackW = GHOST_W;
         float stackH = 0.0F;

         for (NotificationManager.Entry e : notifs) {
            float a = e.anim.get();
            if (!(a <= 0.01F)) {
               float tw = Fonts.sf_regular.getWidth(e.text, FONT_GHOST);
               stackW = Math.max(stackW, STACK_BASE_W + tw);
               stackH += (ITEM_H + 2.0F * S) * a;
            }
         }

         if (stackH <= 0.0F) {
            stackH = ITEM_H;
         }

         drag.size.set(stackW, stackH);
         drag.targetPosition.x = screenWidth / 2.0F - stackW / 2.0F;
         drag.position.x = screenWidth / 2.0F - stackW / 2.0F;
         float ny = drag.position.y;
         boolean showGhost = mc.currentScreen instanceof ChatScreen && notifs.stream().noneMatch(ex -> ex.anim.get() > 0.01F);
         drag.active = showGhost || notifs.stream().anyMatch(ex -> ex.anim.get() > 0.01F);
         this.notifyGhostAnim.update();
         this.notifyGhostAnim.run(showGhost ? 1.0 : 0.0, 0.2, Easings.BACK_OUT, true);
         float ga = MathHelper.clamp(this.notifyGhostAnim.get(), 0.0F, 1.0F);
         float bgAlpha = Math.max(0.72F, InterFace.getInstance().alphaHUD.getValue());
         if (ga > 0.01F) {
            float gw = GHOST_W * (0.6F + 0.4F * this.notifyGhostAnim.get());
            float gh = GHOST_H * (0.6F + 0.4F * this.notifyGhostAnim.get());
            float gx = screenWidth / 2.0F - gw / 2.0F;
            float gy = ny + (GHOST_H - gh) / 2.0F;
            int ghostBg = ColorUtil.getColor(5, 5, 8, Math.round(230.0F * ga * bgAlpha));
            RenderUtil.Blur.blur(gx, gy, gw, gh, ga, RADIUS, ColorUtil.replAlpha(-16777216, bgAlpha * ga));
            RenderUtil.Render2D.rect(gx, gy, gw, gh, ghostBg, RADIUS);
            Fonts.sf_regular
               .draw(
                  "Уведомления",
                  screenWidth / 2.0F - Fonts.sf_medium.getWidth("Уведомления", FONT_GHOST) / 2.0F,
                  ny + 4.5F * S,
                  FONT_GHOST,
                  ColorUtil.getColor(235, ga)
               );
         }

         for (NotificationManager.Entry ex : notifs) {
            float a = ex.anim.get();
            if (!(a <= 0.01F)) {
               float tw = Fonts.sf_regular.getWidth(ex.text, FONT_MAIN);
               float nw = ITEM_BASE_W + tw;
               float nx = screenWidth / 2.0F - nw / 2.0F;
               RenderUtil.Render2D.glow(nx, ny, nw, GLOW_H, ColorUtil.getColor(0, 0.1F * a), RADIUS, 12.0F, 1.0F);
               RenderUtil.Blur.glass(nx, ny, nw, ITEM_H, a, RADIUS, ColorUtil.replAlpha(-16777216, bgAlpha * a), 20.0F, 1.0F, 1.0F, 4.0F);
               RenderUtil.Render2D.rect(nx, ny, nw, ITEM_H, ColorUtil.getColor(5, 5, 8, Math.round(235.0F * a * bgAlpha)), RADIUS);
               float textX = nx + nw / 2.0F;
               Fonts.sf_regular.drawCentered(tavzKPBLYwFo(ex, a, a), textX, ny + 3.6F * S, FONT_MAIN, ColorUtil.getColor(255, a));
               ny += STEP_Y * a;
            }
         }
      }
   }

   public void TBIzPO0zm(EventDisplay eventDisplay, NotificationManager.Entry e, float nx, float actualY, float a, float scaleFix) {
      if (e.itemStack != null) {
         Matrix3x2fStack matrix = eventDisplay.getDrawContext().getMatrices();
         matrix.pushMatrix();
         matrix.translate((nx + 8.5F * S) * scaleFix, (actualY + 7.0F * S) * scaleFix);
         matrix.scale(0.6F * S, 0.6F * S);
         ItemRender.drawItemWithContext(eventDisplay.getDrawContext(), e.itemStack, -8.0F, -8.0F, a, a);
         matrix.popMatrix();
      } else if (e.effectTexture != null) {
         Matrix3x2fStack matrix = eventDisplay.getDrawContext().getMatrices();
         matrix.pushMatrix();
         matrix.translate((nx + 5.0F * S) * scaleFix, (actualY + 2.25F * S) * scaleFix);
         eventDisplay.getDrawContext()
            .drawGuiTexture(
               RenderPipelines.GUI_TEXTURED, e.effectTexture, 0, 0, (int)(8.0F * S * scaleFix), (int)(8.0F * S * scaleFix), ColorUtil.getColor(255, a)
            );
         matrix.popMatrix();
      } else {
         float iconFont = 6.0F * S;
         if (e.text.contains("почти")) {
            Fonts.icon.draw("r", nx + 6.0F * S, actualY + 3.8F * S, iconFont, ColorUtil.getColorRectMain(a));
         }

         if (e.text.contains("активирована") && !e.text.contains("деактивирована")) {
            Fonts.icon.draw("2", nx + 6.0F * S, actualY + 3.6F * S, iconFont, ColorUtil.getColorRectMain(a));
         } else if (e.text.contains("деактивирована")) {
            Fonts.icon.draw("1", nx + 6.0F * S, actualY + 3.6F * S, iconFont, ColorUtil.getColorRectMain(a));
         }
      }
   }

   public static String tavzKPBLYwFo(NotificationManager.Entry e, float a, float alpha) {
      return e.iconGlyph != null && !e.iconGlyph.isEmpty() && e.text.contains(e.iconGlyph)
         ? e.text.replace(e.iconGlyph, ColorFormatting.getColor(ThemeColor.getHudColor(a * alpha)) + e.iconGlyph + ColorFormatting.reset())
         : e.text;
   }

   public static float pvw0cXE() {
      return ThemeColor.getOpacity() < 0.98F ? ThemeColor.getOpacity() : 0.98F;
   }

   public static Identifier tWoZpd(RegistryEntry<StatusEffect> effect) {
      return effect.getKey()
         .<Identifier>map(RegistryKey::getValue)
         .map(id -> id.withPrefixedPath("mob_effect/"))
         .orElse(Identifier.ofVanilla("mob_effect/speed"));
   }

   @Override
   public void onRender(DragSetting drag, InterFace interFace) {
   }
}
