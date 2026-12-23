package radatiz.arwik.manager.event_impl;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.manager.events.Event;

@Environment(EnvType.CLIENT)
public class MoveEvent extends Event {
   public Vec3d movement;

   @Generated
   public Vec3d getMovement() {
      return this.movement;
   }

   @Generated
   public void setMovement(Vec3d movement) {
      this.movement = movement;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof MoveEvent other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else {
         Object this$movement = this.getMovement();
         Object other$movement = other.getMovement();
         return this$movement == null ? other$movement == null : this$movement.equals(other$movement);
      }
   }

   @Generated
   public boolean canEqual(Object other) {
      return other instanceof MoveEvent;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $movement = this.getMovement();
      return result * 59 + ($movement == null ? 43 : $movement.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "MoveEvent(movement=" + this.getMovement() + ")";
   }

   @Generated
   public MoveEvent(Vec3d movement) {
      this.movement = movement;
   }
}
