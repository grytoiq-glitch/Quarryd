package radatiz.arwik.module.impl.display;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.Identifier;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.MathUtil;

@ModuleInfo(
   name = "Arrows",
   category = Category.RENDER,
   desc = "Стрелки на игроков"
)
@Environment(EnvType.CLIENT)
public class Arrows extends Module {
   public BooleanSetting onlyArmored = new BooleanSetting(this, "Игнорировать голых", false);
   public SliderSetting size = new SliderSetting(this, "Размер", 30.0F, 12.0F, 80.0F, 1.0F);
   public SliderSetting radius = new SliderSetting(this, "Радиус от прицела", 50.0F, 20.0F, 80.0F, 1.0F);
   public final Animation animation = new Animation();
   public static final Identifier ARROW_TEX = Identifier.of("client", "textures/arrow.png");

   @EventHandler
   public void onTick(EventTick e) {
      if (mc.player != null) {
         this.animation.run(mc.player.isSprinting() ? 1.0 : (mc.currentScreen == null ? 0.0 : 6.0), 0.1F, Easings.SINE_OUT);
      }
   }

   @EventHandler(
      priority = -500
   )
   public void onDisplay(EventDisplay e) {
      if (mc.player != null && mc.world != null) {
         if (!mc.options.hudHidden && mc.options.getPerspective().equals(Perspective.FIRST_PERSON)) {
            List<AbstractClientPlayerEntity> players = mc.world
               .getPlayers()
               .stream()
               .filter(p -> p != mc.player)
               .filter(p -> !this.onlyArmored.getValue() || QHlZMFkc(p))
               .toList();
            if (!players.isEmpty()) {
               this.animation.update();
               float targetScale = 2.0F;
               float currentScale = mc.getWindow().getScaleFactor();
               float scaleFix = targetScale / currentScale;
               int screenWidth = (int)(mc.getWindow().getScaledWidth() / scaleFix);
               int screenHeight = (int)(mc.getWindow().getScaledHeight() / scaleFix);
               float partialTicks = e.getPartialTicks();
               float middleW = screenWidth / 2.0F;
               float middleH = screenHeight / 2.0F;
               float size = this.size.getValue() / 4.0F;
               float posY = middleH - this.radius.getValue() - this.radius.getValue() / 4.0F * this.animation.get();
               float offset = posY + size / 2.0F - middleH;

               for (AbstractClientPlayerEntity player : players) {
                  int color = Client.get().friendManager().isFriend(player.getName().getString()) ? ColorUtil.GREEN : ColorUtil.fade(1);
                  float realYaw = au8O2D6B(player, partialTicks) - mc.gameRenderer.getCamera().getYaw();
                  float rad = (float)Math.toRadians(realYaw);
                  float cx = middleW - offset * (float)Math.sin(rad);
                  float cy = middleH + offset * (float)Math.cos(rad);
                  Client.get()
                     .render2D()
                     .getTexturePipeline()
                     .drawGlowTexture(
                        ARROW_TEX,
                        cx - size / 2.0F,
                        cy - size / 2.0F,
                        size,
                        size,
                        0.0F,
                        0.0F,
                        1.0F,
                        1.0F,
                        new int[]{color, color, color, color},
                        new float[]{0.0F, 0.0F, 0.0F, 0.0F},
                        1.0F,
                        realYaw
                     );
               }
            }
         }
      }
   }

   public static boolean QHlZMFkc(AbstractClientPlayerEntity player) {
      return !player.getEquippedStack(EquipmentSlot.HEAD).isEmpty()
         || !player.getEquippedStack(EquipmentSlot.CHEST).isEmpty()
         || !player.getEquippedStack(EquipmentSlot.LEGS).isEmpty()
         || !player.getEquippedStack(EquipmentSlot.FEET).isEmpty();
   }

   public static float au8O2D6B(Entity entity, float partialTicks) {
      double x = MathUtil.interpolate(entity.lastRenderX, entity.getX(), partialTicks)
         - MathUtil.interpolate(mc.player.lastRenderX, mc.player.getX(), partialTicks);
      double z = MathUtil.interpolate(entity.lastRenderZ, entity.getZ(), partialTicks)
         - MathUtil.interpolate(mc.player.lastRenderZ, mc.player.getZ(), partialTicks);
      return (float)(-(Math.atan2(x, z) * (180.0 / Math.PI)));
   }
}
