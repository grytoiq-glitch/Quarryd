package radatiz.arwik.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BubbleColumnBlock;
import net.minecraft.util.math.BlockPos;
import radatiz.arwik.manager.event_impl.MotionEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "No Push",
   desc = "Не даёт другим игрокам и воде толкать вас",
   category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class NoPush extends Module {
   public BooleanSetting block = new BooleanSetting(this, "Блоки", true);
   public BooleanSetting entity = new BooleanSetting(this, "Сущности", true);
   public BooleanSetting xyiOblamova = new BooleanSetting(this, "Вода [пузырьки]", false);

   public static NoPush get() {
      return Instance.get(NoPush.class);
   }

   @EventHandler
   public void onEvent(MotionEvent event) {
      if (mc.player != null && mc.world != null && mc.player.isSubmergedInWater() && this.xyiOblamova.getValue()) {
         BlockPos pos = mc.player.getBlockPos();
         BlockState state = mc.world.getBlockState(pos);
         boolean isUpwardBubbles = state.getBlock() == Blocks.BUBBLE_COLUMN && !(Boolean)state.get(BubbleColumnBlock.DRAG);
         if (isUpwardBubbles) {
            mc.player.setVelocity(mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
            boolean isSneaking = mc.options.sneakKey.isPressed();
            boolean isJumping = mc.options.jumpKey.isPressed();
            float motionSpeed = 0.6F;
            if (isSneaking) {
               mc.player.setVelocity(mc.player.getVelocity().x, -motionSpeed, mc.player.getVelocity().z);
            } else if (isJumping) {
               mc.player.setVelocity(mc.player.getVelocity().x, motionSpeed, mc.player.getVelocity().z);
            }
         }
      }
   }
}
