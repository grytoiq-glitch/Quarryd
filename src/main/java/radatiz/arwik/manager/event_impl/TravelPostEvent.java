package radatiz.arwik.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.manager.events.Event;

@Environment(EnvType.CLIENT)
public class TravelPostEvent extends Event {
   public final float speed;
   public final Vec3d movementInput;

   public TravelPostEvent(float speed, Vec3d movementInput) {
      this.speed = speed;
      this.movementInput = movementInput;
   }

   public float getSpeed() {
      return this.speed;
   }

   public Vec3d getMovementInput() {
      return this.movementInput;
   }
}
