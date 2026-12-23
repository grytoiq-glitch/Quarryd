package radatiz.arwik.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.ClientWorld.Properties;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.module.impl.render.worldtweaks.SnowDisturbanceTracker;
import radatiz.arwik.utils.annotation.IMinecraft;

@Environment(EnvType.CLIENT)
@Mixin({ClientWorld.class})
public class ClientWorldMixin implements IMinecraft {
   @Shadow
   @Final
   private Properties clientWorldProperties;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   public void initHook(CallbackInfo info) {
      new WorldLoadEvent().hook();
   }

   @Inject(
      method = {"updateListeners"},
      at = {@At("RETURN")}
   )
   public void nightshift$snowBlockChanged(BlockPos pos, BlockState oldState, BlockState newState, int flags, CallbackInfo ci) {
      SnowDisturbanceTracker.II1Il11l111II11IIl((ClientWorld)(Object)this, pos, oldState, newState);
   }
}
