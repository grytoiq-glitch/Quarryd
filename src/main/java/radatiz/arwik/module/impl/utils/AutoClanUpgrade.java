package radatiz.arwik.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.utils.math.ChatUtils;
import radatiz.arwik.utils.math.InvUtil;
import radatiz.arwik.utils.other.TimerUtil;

@ModuleInfo(
   name = "Auto Clan Upgrade",
   desc = "Автоматическая прокачка клана через факела",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AutoClanUpgrade extends Module {
   public final TimerUtil timer = new TimerUtil();
   public boolean slowBreak = false;

   @EventHandler
   public void onUpdate(EventUpdate event) {
      int slot = InvUtil.getItemInHotBar(Items.TORCH);
      if (mc.world.getRegistryKey().getValue().getPath().equals("lobby")) {
         if (mc.player.age % 200 == 0) {
            ChatUtils.addChatMessage("Тепнитесь на РТП");
         }
      } else if (slot == -1) {
         if (mc.player.age % 200 == 0) {
            ChatUtils.addChatMessage("Нужен факел в хотбаре");
         }
      } else {
         BlockPos pos = mc.player.getBlockPos().down();
         BlockPos torchPos = pos.up();
         if (mc.world.getBlockState(pos).isSolidBlock(mc.world, pos)) {
            if (mc.player.age % 1 == 0) {
               float yaw = 25.0F;
               float pitch = 87.5F;
               RotationProcess.update(new Rotation(yaw, pitch), 255.0F, 255.0F, 0, 100);
            }

            int delay = 5;
            if (this.timer.hasReached(delay)) {
               this.timer.reset();
               if (mc.world.getBlockState(torchPos).isAir()) {
                  mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new BlockHitResult(pos.toCenterPos(), Direction.UP, pos, false));
               }

               if (mc.world.getBlockState(torchPos).getBlock() == Blocks.TORCH) {
                  mc.interactionManager.attackBlock(torchPos, Direction.WEST);
                  mc.player.swingHand(Hand.MAIN_HAND);
               }
            }
         }
      }
   }
}
