package radatiz.arwik.manager.event_impl;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import radatiz.arwik.manager.events.CancellableEvent;

@Environment(EnvType.CLIENT)
public class AttackEvent extends CancellableEvent {
   public Entity target;

   @Generated
   public Entity getTarget() {
      return this.target;
   }

   @Generated
   public void setTarget(Entity target) {
      this.target = target;
   }

   @Generated
   public AttackEvent(Entity target) {
      this.target = target;
   }
}
