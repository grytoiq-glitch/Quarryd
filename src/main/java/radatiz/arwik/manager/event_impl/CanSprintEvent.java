package radatiz.arwik.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.manager.events.CancellableEvent;

@Environment(EnvType.CLIENT)
public class CanSprintEvent extends CancellableEvent {
   public boolean canSprint;

   public CanSprintEvent(boolean canSprint) {
      this.canSprint = canSprint;
   }

   public boolean canSprint() {
      return this.canSprint;
   }

   public void setCanSprint(boolean canSprint) {
      this.canSprint = canSprint;
   }
}
