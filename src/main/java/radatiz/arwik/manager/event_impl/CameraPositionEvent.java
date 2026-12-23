package radatiz.arwik.manager.event_impl;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.manager.events.Event;

@Environment(EnvType.CLIENT)
public class CameraPositionEvent extends Event {
   public Vec3d pos;

   @Generated
   public Vec3d getPos() {
      return this.pos;
   }

   @Generated
   public void setPos(Vec3d pos) {
      this.pos = pos;
   }

   @Generated
   public CameraPositionEvent(Vec3d pos) {
      this.pos = pos;
   }
}
