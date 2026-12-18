package quarry.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

/** Камера: Freelook, Cinematic, зум колёсиком, цвет воды. */
@Environment(EnvType.CLIENT)
public final class CamFx {
   public static boolean freelook;
   public static float yaw;
   public static float pitch;
   public static boolean cinematic;
   public static float zoomAdj;

   static void tick(MinecraftClient mc, boolean freelookKey, boolean cinematicPressed, boolean zoomHeld) {
      boolean want = Config.get("freelook") && mc.currentScreen == null && mc.player != null && freelookKey;
      if (want && !freelook) {
         yaw = mc.player.getYaw();
         pitch = mc.player.getPitch();
      }

      freelook = want;
      if (cinematicPressed && Config.get("cinematic") && mc.currentScreen == null) {
         cinematic = !cinematic;
         mc.options.smoothCameraEnabled = cinematic;
         Hud.notice("Cinematic  " + (cinematic ? "On" : "Off"));
      }

      if (cinematic && !Config.get("cinematic")) {
         cinematic = false;
         mc.options.smoothCameraEnabled = false;
      }

      if (!zoomHeld) {
         zoomAdj = 0.0F;
      }
   }

   public static void look(double dx, double dy) {
      yaw += (float)dx * 0.15F;
      pitch = Math.max(-90.0F, Math.min(90.0F, pitch + (float)dy * 0.15F));
   }

   public static int waterColor() {
      if (!Config.get("watertint")) {
         return 0;
      }

      switch (Config.setting("watertint", "color")) {
         case 1:
            return 0x3FD0E8;
         case 2:
            return 0x3F76E4;
         case 3:
            return 0x9B5DE5;
         case 4:
            return 0xF15BB5;
         case 5:
            return 0x3EDC81;
         case 6:
            return Config.uiAccent() & 0xFFFFFF;
         default:
            return 0;
      }
   }
}
