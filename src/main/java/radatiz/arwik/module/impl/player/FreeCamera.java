package radatiz.arwik.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.Perspective;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.manager.event_impl.CameraPositionEvent;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.InputEvent;
import radatiz.arwik.manager.event_impl.MoveEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.utils.math.MathUtil;

@ModuleInfo(
   name = "Free Camera",
   desc = "Камера свободного палета",
   category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class FreeCamera extends Module {
   public Vec3d pos;
   public Vec3d prevPos;

   @Override
   public void onEnable() {
      this.prevPos = this.pos = new Vec3d(mc.getEntityRenderDispatcher().camera.getCameraPos().toVector3f());
      super.onEnable();
   }

   @EventHandler
   public void onPacket(EventPacket e) {
      switch (e.getPacket()) {
         case PlayerRespawnS2CPacket respawn:
            this.setEnabled(false);
            break;
         case GameJoinS2CPacket join:
            this.setEnabled(false);
            break;
         default:
      }
   }

   @EventHandler
   public void onMove(MoveEvent e) {
      e.setMovement(Vec3d.ZERO);
   }

   @EventHandler
   public void onInput(InputEvent e) {
      float speed = 1.5F;
      double[] motion = this.calculateDirection(e.forward(), e.sideways(), speed);
      this.prevPos = this.pos;
      this.pos = this.pos.add(motion[0], e.getInput().jump() ? speed : (e.getInput().sneak() ? -speed : 0.0), motion[1]);
      e.inputNone();
   }

   public double[] calculateDirection(float forward, float sideways, double distance) {
      float yaw = mc.player.getYaw();
      if (forward != 0.0F) {
         if (sideways > 0.0F) {
            yaw += forward > 0.0F ? -45.0F : 45.0F;
         } else if (sideways < 0.0F) {
            yaw += forward > 0.0F ? 45.0F : -45.0F;
         }

         sideways = 0.0F;
         forward = forward > 0.0F ? 1.0F : -1.0F;
      }

      double sinYaw = Math.sin(Math.toRadians(yaw + 90.0F));
      double cosYaw = Math.cos(Math.toRadians(yaw + 90.0F));
      double xMovement = forward * distance * cosYaw + sideways * distance * sinYaw;
      double zMovement = forward * distance * sinYaw - sideways * distance * cosYaw;
      return new double[]{xMovement, zMovement};
   }

   @EventHandler
   public void onCameraPosition(CameraPositionEvent e) {
      e.setPos(MathUtil.interpolate(this.prevPos, this.pos));
      mc.options.setPerspective(Perspective.FIRST_PERSON);
   }
}
