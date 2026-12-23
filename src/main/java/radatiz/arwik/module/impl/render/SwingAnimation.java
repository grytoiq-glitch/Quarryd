package radatiz.arwik.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import radatiz.arwik.manager.event_impl.HandAnimationEvent;
import radatiz.arwik.manager.event_impl.SwingDurationEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.module.impl.combat.AttackAura;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Swing Animation",
   category = Category.RENDER,
   desc = "Анимации взмаха руки"
)
@Environment(EnvType.CLIENT)
public class SwingAnimation extends Module {
   public ModeSetting swingMode = new ModeSetting(this, "Режим анимации", "Первый", "Второй", "Третий", "Четвёртый", "Пятый", "Шестой");
   public ModeSetting typeSwing = new ModeSetting(this, "Тип", "Первый", "Второй").setVisible(() -> this.swingMode.is("Третий"));
   public SliderSetting swingPowessss = new SliderSetting(this, "Угол", 90.0F, -180.0F, 180.0F, 1.0F).setVisible(() -> this.swingMode.is("Третий"));
   public ModeSetting easeSwin = new ModeSetting(this, "Режим интерполяции", "Первый", "Второй", "Третий");
   public BooleanSetting auraOnly = new BooleanSetting(this, "Только с аурой", false);
   public SliderSetting animSpeed = new SliderSetting(this, "Скорость анимации", 1.0F, 0.1F, 4.0F, 0.1F);
   public SliderSetting animSize = new SliderSetting(this, "Сила анимации", 6.0F, 0.1F, 10.0F, 0.1F);

   public static SwingAnimation get() {
      return Instance.get(SwingAnimation.class);
   }

   public static void interactItem(Hand hand) {
      mc.player.swingHand(Hand.MAIN_HAND);
      sendSequencedPacket(id -> new PlayerInteractItemC2SPacket(hand, id, mc.player.getYaw(), mc.player.getPitch()));
   }

   public static void sendSequencedPacket(SequencedPacketCreator packetCreator) {
      mc.interactionManager.sendSequencedPacket(mc.world, packetCreator);
   }

   @EventHandler
   public void onSwingDuration(SwingDurationEvent e) {
      if (this.auraCheck()) {
         Item item = mc.player.getStackInHand(Hand.MAIN_HAND).getItem();
         if (item != Items.AIR) {
            float speed = this.animSpeed.getValue();
            e.setAnimation(speed);
            e.cancel();
         }
      }
   }

   @EventHandler
   public void onEvent(HandAnimationEvent event) {
      if (this.isEnabled()) {
         if (this.auraCheck()) {
            boolean rightHand = event.getArm() == Arm.RIGHT;
            ModeSetting mode = this.swingMode;
            if (event.getArm() == mc.player.getMainArm()) {
               ItemStack stack = mc.player.getStackInHand(event.getHand());
               MatrixStack matrices = event.getMatrices();
               float swingProgress = event.getSwingProgress();
               int i = rightHand ? 1 : -1;
               float t;
               if (this.easeSwin.is("Первый")) {
                  t = (float)Easings.SINE_OUT.ease(swingProgress);
               } else if (this.easeSwin.is("Третий")) {
                  t = swingProgress;
               } else {
                  t = (float)Easings.BACK_OUT.ease(swingProgress);
               }

               float sin1 = MathHelper.sin(t * t * (float) Math.PI);
               float sin2 = MathHelper.sin(MathHelper.sqrt(t) * (float) Math.PI);
               float sinSmooth = sin1 * sin2;
               if (this.easeSwin.is("Третий")) {
                  sinSmooth = (float)Math.sin(swingProgress * (Math.PI / 2) * 2.0);
               }

               float size = this.animSize.getValue();
               Arm arm = event.getArm();
               String var15 = mode.getValue();
               switch (var15) {
                  case "Первый":
                     matrices.translate(i * 0.56F, -0.52F, -0.72F);
                     matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sinSmooth * -180.0F * size / 10.0F));
                     matrices.multiply(RotationAxis.NEGATIVE_Z.rotationDegrees(sinSmooth * (rightHand ? -60.0F * size / 10.0F : 60.0F * size / 10.0F)));
                     matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(sinSmooth * (rightHand ? -60.0F * size / 10.0F : 60.0F * size / 10.0F)));
                     break;
                  case "Второй":
                     matrices.translate(i * 0.56F, -0.42F, -0.72F);
                     matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sinSmooth * -(24.0F * size)));
                     matrices.translate(0.0, -0.1, 0.0);
                     break;
                  case "Третий":
                     matrices.translate(i * 0.7F, -0.35F, -0.9);
                     matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * 60));
                     matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * -60));
                     matrices.multiply(
                        RotationAxis.POSITIVE_X
                           .rotationDegrees(
                              -this.swingPowessss.getValue() - (this.typeSwing.is("Первый") ? size * 24.0F * sinSmooth : -(size * 24.0F) * sinSmooth)
                           )
                     );
                     break;
                  case "Четвёртый":
                     matrices.translate(i * (0.2F - 0.1 * sinSmooth * (0.25F * size)), 0.0, -0.2F - 0.2 * sinSmooth * (0.25F * size));
                     this.ecAFpKXBhseT(matrices, arm, 0.0F);
                     matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(50.0F - 4.0F * sinSmooth * (0.35F * size)));
                     matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * (-60.0F + 0.6F * size * sinSmooth)));
                     matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * (110.0F + 40.0F * sinSmooth * (0.2F * size))));
                     break;
                  case "Пятый":
                     matrices.translate(i * 0.56F, -0.42F, -0.72F);
                     matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(0.0F + t * 360.0F));
                     matrices.translate(0.0, -0.1, 0.0);
                     break;
                  case "Шестой":
                     matrices.translate(i * 0.7F, -0.35F, -0.9);
                     matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * 65));
                     matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * -10));
                     matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F - size * 24.0F * sinSmooth));
               }

               event.cancel();
            }
         }
      }
   }

   public boolean auraCheck() {
      if (!this.auraOnly.getValue()) {
         return true;
      } else {
         AttackAura hitAura = AttackAura.get();
         return hitAura != null && hitAura.isEnabled() && AttackAura.target != null;
      }
   }

   public void onEatAnimsHands(MatrixStack matrices, float tickDelta, Arm arm, ItemStack stack, PlayerEntity player) {
      float f = player.getItemUseTimeLeft() - tickDelta + 1.0F;
      float g = f / stack.getMaxUseTime(player);
      if (g < 0.8F) {
         float h = MathHelper.abs(MathHelper.cos(f / 5.0F * (float) Math.PI) * 0.015F);
         matrices.translate(0.0F, h, 0.0F);
      }

      float h = 1.0F - (float)Math.pow(g, 27.0);
      int i = arm == Arm.RIGHT ? 1 : -1;
      matrices.translate(h * 0.6F * i, h * -0.5F, h * 0.0F);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * h * 90.0F));
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(h * 10.0F));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * h * 30.0F));
   }

   public void ecAFpKXBhseT(MatrixStack matrices, Arm arm, float equipProgress) {
      int i = arm == Arm.RIGHT ? 1 : -1;
      matrices.translate(i * 0.56F, -0.52F + equipProgress * -0.6F, -0.72F);
   }
}
