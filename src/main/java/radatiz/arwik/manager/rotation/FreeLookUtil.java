package radatiz.arwik.manager.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import radatiz.arwik.manager.event_impl.EventLook;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventRotation;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.utils.math.ServerUtil;

@Environment(EnvType.CLIENT)
public class FreeLookUtil extends Component {
   public static boolean active;
   public static boolean forced;
   public static float freeYaw;
   public static float freePitch;

   public static void setActive(boolean value) {
      if (value || !forced) {
         active = value;
      }
   }

   @EventHandler
   public void onEvent(EventLook event) {
      if (active) {
         this.P3iHqHya0(event.getYaw(), event.getPitch());
         event.cancel();
      }
   }

   @EventHandler
   public void onEvent(EventRotation event) {
      if (active) {
         event.setYaw(freeYaw);
         event.setPitch(freePitch);
      } else {
         freeYaw = event.getYaw();
         freePitch = event.getPitch();
      }
   }

   @EventHandler
   public void onEvent(EventTick event) {
      ServerUtil.tick();
   }

   @EventHandler
   public void onPacket(EventPacket e) {
      ServerUtil.packet(e);
   }

   public void P3iHqHya0(double targetYaw, double targetPitch) {
      freePitch = MathHelper.clamp((float)(freePitch + targetPitch * 0.15), -90.0F, 90.0F);
      freeYaw = (float)(freeYaw + targetYaw * 0.15);
   }
}
