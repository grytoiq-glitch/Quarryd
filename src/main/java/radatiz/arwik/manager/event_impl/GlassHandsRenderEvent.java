package radatiz.arwik.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;
import radatiz.arwik.manager.events.CancellableEvent;

@Environment(EnvType.CLIENT)
public class GlassHandsRenderEvent extends CancellableEvent {
   public final GlassHandsRenderEvent.Phase phase;
   public final MatrixStack matrices;
   public final float tickDelta;

   public GlassHandsRenderEvent(GlassHandsRenderEvent.Phase phase, MatrixStack matrices, float tickDelta) {
      this.phase = phase;
      this.matrices = matrices;
      this.tickDelta = tickDelta;
   }

   public GlassHandsRenderEvent.Phase getPhase() {
      return this.phase;
   }

   public MatrixStack getMatrices() {
      return this.matrices;
   }

   public float getTickDelta() {
      return this.tickDelta;
   }

   @Environment(EnvType.CLIENT)
   public static enum Phase {
      PRE,
      POST;
   }
}
