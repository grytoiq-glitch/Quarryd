package radatiz.arwik.module.impl.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3x2fStack;
import org.joml.Vector4d;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.TextFactoryEvent;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.impl.display.InterFace;
import radatiz.arwik.module.impl.player.WorldTracker;
import radatiz.arwik.module.impl.utils.NameProtect;
import radatiz.arwik.module.impl.utils.ReportHelper;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.ServerUtil;
import radatiz.arwik.utils.other.Instance;
import radatiz.arwik.utils.other.Projection;
import radatiz.arwik.utils.render.ItemRender;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.ScreenBlur;
import radatiz.arwik.utils.render.font.Fonts;

@ModuleInfo(
   name = "Name Tag",
   category = Category.RENDER,
   desc = "Отображает ники, хп и броню сущностей"
)
@Environment(EnvType.CLIENT)
public class NameTag extends Module {
   public BooleanSetting player = new BooleanSetting(this, "Отображения игроков", true);
   public BooleanSetting ignoreNaked = new BooleanSetting(this, "Игнорировать голых", false).setVisible(() -> this.player.getValue());
   public BooleanSetting handItems = new BooleanSetting(this, "Предметы в руках", false).setVisible(() -> this.player.getValue());
   public BooleanSetting mobs = new BooleanSetting(this, "Отображения мобов", true);
   public BooleanSetting items = new BooleanSetting(this, "Отображения предметов", true);
   public final List<Entity> entities = new ArrayList<>();

   public static NameTag get() {
      return Instance.get(NameTag.class);
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent e) {
      this.entities.clear();
   }

   @EventHandler
   public void onTick(EventTick e) {
      this.entities.clear();
      if (mc.world != null) {
         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof PlayerEntity p) {
               if (this.player.getValue()
                  && (p.getCustomName() == null || !p.getCustomName().getString().startsWith("Ghost_"))
                  && (!this.ignoreNaked.getValue() || hasArmor(p))) {
                  this.entities.add(entity);
               }
            } else if (entity instanceof LivingEntity) {
               if (this.mobs.getValue()) {
                  this.entities.add(entity);
               }
            } else if (entity instanceof ItemEntity && this.items.getValue()) {
               this.entities.add(entity);
            }
         }
      }
   }

   @EventHandler(
      priority = 500
   )
   public void onTick(EventDisplay e) {
      DrawContext context = e.getDrawContext();
      float tickDelta = e.getPartialTicks();
      ScreenBlur.capture();
      if (mc.world != null && mc.player != null) {
         for (Entity entity : this.entities) {
            Vector4d vec4d = Projection.getVector4D(entity, tickDelta);
            if (!Projection.cantSee(vec4d)) {
               float distance = (float)mc.gameRenderer.getCamera().getCameraPos().distanceTo(entity.getBoundingBox().getCenter());
               if (!(distance < 1.0F)) {
                  float x = (float)Projection.centerX(vec4d);
                  float y = (float)vec4d.y - 12.0F;
                  String displayName = "";
                  boolean isFriend = false;
                  if (entity instanceof PlayerEntity p) {
                     isFriend = Client.get().friendManager().isFriend(p.getName().getString());
                     String playerName = Client.get().moduleManager().get(NameProtect.class).isEnabled()
                           && Client.get().moduleManager().get(NameProtect.class).friends.getValue()
                           && Client.get().friendManager().isFriend(p.getNameForScoreboard())
                        ? "Friend"
                        : VlZfEpmF(p.getDisplayName()).replace("⚡", "");
                     displayName = playerName.replace(mc.player.getName().getString(), "nightshift")
                        + " "
                        + Formatting.RED
                        + (entity.isInvisible() ? "null " : (int)this.BxkXkUeS9(p))
                        + "hp";
                  } else if (entity instanceof LivingEntity le) {
                     displayName = le.getType().getName().getString()
                        + Formatting.GRAY
                        + " / "
                        + Formatting.WHITE
                        + (int)this.BxkXkUeS9(le)
                        + Formatting.GRAY
                        + "hp";
                  } else if (entity instanceof ItemEntity item) {
                     ItemStack stack = item.getStack();
                     displayName = stack.getFormattedName().getString() + Formatting.GRAY + " x" + Formatting.WHITE + item.getStack().getCount();
                  }

                  this.I8WoyGYJJyX(context, entity, displayName, x, y, isFriend, tickDelta);
                  if (entity instanceof PlayerEntity handPlayer && this.player.getValue() && this.handItems.getValue()) {
                     this.YXMZCFjuL(context, handPlayer, x, (float)vec4d.w);
                  }

                  if (entity instanceof PlayerEntity tracked && this.player.getValue()) {
                     WorldTracker.get().render(context, tracked, x, y - 3.0F);
                  }
               }
            }
         }
      }
   }

   public void YXMZCFjuL(DrawContext context, PlayerEntity entity, float centerX, float feetY) {
      ItemStack mainHand = entity.getMainHandStack();
      ItemStack offHand = entity.getOffHandStack();
      List<ItemStack> hands = new ArrayList<>();
      if (!mainHand.isEmpty()) {
         hands.add(mainHand);
      }

      if (!offHand.isEmpty()) {
         hands.add(offHand);
      }

      if (!hands.isEmpty()) {
         float fontSize = 6.0F;
         float iconSize = 8.0F;
         float padding = 4.0F;
         float spacing = 2.0F;
         float rowH = 13.0F;
         float gap = 2.0F;
         float targetScale = 2.0F;
         float currentScale = mc.getWindow().getScaleFactor();
         float scaleFix = targetScale / currentScale;
         int bgColor = Client.get().friendManager().isFriend(entity.getName().getString()) ? ColorUtil.getColor(0, 255, 0) : ColorUtil.background();
         if (ReportHelper.isReported(entity)) {
            bgColor = ReportHelper.getReportColor(bgColor);
         }

         float y = feetY + 2.0F;

         for (ItemStack stack : hands) {
            String name = VlZfEpmF(stack.getFormattedName());
            float textWidth = Fonts.sf_regular.getWidth(name, fontSize);
            float wr = padding * 2.0F + iconSize + spacing + textWidth;
            float bgX = centerX - wr / 2.0F;
            RenderUtil.Blur.blur(bgX, y - 0.75F, wr, rowH, 1.0F, 4.0F, ColorUtil.replAlpha(bgColor, InterFace.getInstance().alphaHUD.getValue() * 0.5F));
            Matrix3x2fStack matrices = context.getMatrices();
            matrices.pushMatrix();
            matrices.translate((bgX + padding + iconSize / 2.0F) * scaleFix, (y + rowH / 2.0F - 1.0F) * scaleFix);
            matrices.scale(0.5F, 0.5F);
            ItemRender.drawItemWithContext(context, stack, -8.0F, -8.0F, 1.0F, 1.0F);
            matrices.popMatrix();
            float textX = bgX + padding + iconSize + spacing;
            float textY = y + rowH / 2.0F - 4.8F;
            Fonts.sf_regular.draw(name, textX, textY, fontSize, ColorUtil.WHITE);
            y += rowH + gap;
         }
      }
   }

   public void I8WoyGYJJyX(DrawContext context, Entity entity, String name, float x, float y, boolean isFriend, float tickDelta) {
      TextFactoryEvent nameEvent = new TextFactoryEvent(name);
      nameEvent.hook();
      name = nameEvent.getText();
      float fontSize = 6.0F;
      float padding = 4.0F;
      float spacing = 4.0F;
      List<ItemStack> armorItems = new ArrayList<>();
      if (entity instanceof LivingEntity living) {
         for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack stack = living.getEquippedStack(slot);
            if (!stack.isEmpty()) {
               armorItems.add(stack);
            }
         }
      }

      float itemStep = 10.0F;
      float iconSize = 8.0F;
      float itemsWidth = armorItems.isEmpty() ? 0.0F : spacing + (armorItems.size() - 1) * itemStep + iconSize;
      float textWidth = Fonts.sf_regular.getWidth(name, fontSize);
      float contentWidth = textWidth + itemsWidth;
      float wr = contentWidth + padding * 2.0F;
      float h = 15.0F;
      float bgX = x - wr / 2.0F;
      float bgY = y - 3.0F;
      int bgColor = isFriend ? ColorUtil.getColor(0, 255, 0) : ColorUtil.background();
      if (ReportHelper.isReported(entity)) {
         bgColor = ReportHelper.getReportColor(bgColor);
      }

      RenderUtil.Blur.blur(bgX, bgY, wr, h, 1.0F, 4.0F, ColorUtil.replAlpha(bgColor, InterFace.getInstance().alphaHUD.getValue() * 0.5F));
      Client.get().render2D().flushAll();
      float textX = bgX + padding;
      float textY = bgY + h / 2.0F - Fonts.sf_regular.getHeight(fontSize) / 2.0F - 0.1F;
      Fonts.sf_regular.draw(name, textX, textY, fontSize, ColorUtil.WHITE);
      if (!armorItems.isEmpty()) {
         float targetScale = 2.0F;
         float currentScale = mc.getWindow().getScaleFactor();
         float scaleFix = targetScale / currentScale;
         float itemX = textX + textWidth + spacing;
         float itemCenterY = bgY + h / 2.0F - 0.5F;
         float currentItemOffset = 0.0F;

         for (ItemStack stack : armorItems) {
            Matrix3x2fStack matrix3x2f = context.getMatrices();
            matrix3x2f.pushMatrix();
            matrix3x2f.translate((itemX + currentItemOffset + iconSize / 2.0F) * scaleFix, itemCenterY * scaleFix);
            matrix3x2f.scale(0.5F, 0.5F);
            ItemRender.drawItemWithContext(context, stack, -8.0F, -8.0F, 1.0F, 1.0F);
            matrix3x2f.popMatrix();
            currentItemOffset += itemStep;
         }
      }
   }

   public static boolean hasArmor(PlayerEntity p) {
      return !p.getEquippedStack(EquipmentSlot.HEAD).isEmpty()
         || !p.getEquippedStack(EquipmentSlot.CHEST).isEmpty()
         || !p.getEquippedStack(EquipmentSlot.LEGS).isEmpty()
         || !p.getEquippedStack(EquipmentSlot.FEET).isEmpty();
   }

   public float BxkXkUeS9(LivingEntity entity) {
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

      return ServerUtil.isCopyTime() ? entity.getHealth() : MathHelper.clamp(hp, 0.0F, entity.getMaxHealth() + entity.getAbsorptionAmount());
   }

   public static String VlZfEpmF(Text text) {
      StringBuilder sb = new StringBuilder();
      text.visit((style, str) -> {
         TextColor tc = style.getColor();
         if (tc != null) {
            sb.append("§#").append(String.format("%06X", tc.getRgb()));
         }

         sb.append(str);
         return Optional.empty();
      }, Style.EMPTY);
      return sb.toString();
   }
}
