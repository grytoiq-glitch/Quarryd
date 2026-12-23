package radatiz.arwik.manager.event_impl;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.manager.events.CancellableEvent;

@Environment(EnvType.CLIENT)
public class SwingDurationEvent extends CancellableEvent {
   public float animation;

   @Generated
   public float getAnimation() {
      return this.animation;
   }

   @Generated
   public void setAnimation(float animation) {
      this.animation = animation;
   }
}
