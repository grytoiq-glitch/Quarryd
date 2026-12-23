package radatiz.arwik.utils.other;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.concurrent.CompletableFuture;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.FloatControl.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class GuiMusicPlayer {
   public static final String RESOURCE = "/assets/client/sound/gui/gui_bg.wav";
   public static final int FADE_MS = 500;
   public static final int FADE_STEPS = 60;
   public static volatile Clip currentClip = null;
   public static volatile float targetVolume = 0.0F;
   public static volatile int generation = 0;

   public static void start(float volume) {
      synchronized (GuiMusicPlayer.class) {
         if (currentClip != null && currentClip.isRunning()) {
            return;
         }

         generation++;
      }

      int startGeneration = generation;
      targetVolume = volume;
      CompletableFuture.runAsync(() -> {
         Clip clip = null;
         AudioInputStream stream = null;

         try {
            try {
               InputStream is = GuiMusicPlayer.class.getResourceAsStream("/assets/client/sound/gui/gui_bg.wav");
               if (is == null) {
                  return;
               }

               stream = AudioSystem.getAudioInputStream(new BufferedInputStream(is));
               clip = AudioSystem.getClip();
               clip.open(stream);
               synchronized (GuiMusicPlayer.class) {
                  if (startGeneration != generation) {
                     clip.close();
                     return;
                  }

                  currentClip = clip;
               }

               xhxMzLSM(clip, 0.0F);
               clip.loop(-1);
               clip.start();
               UifxwNPOxlDy(clip, volume);
            } catch (Exception var20) {
               var20.printStackTrace();
            }
         } finally {
            try {
               if (stream != null) {
                  stream.close();
               }
            } catch (Exception var18) {
            }
         }
      });
   }

   public static void stop() {
      synchronized (GuiMusicPlayer.class) {
         generation++;
         Clip clip = currentClip;
         if (clip != null) {
            clip.stop();
            clip.close();
            currentClip = null;
         }
      }
   }

   public static void setVolume(float volume) {
      targetVolume = volume;
      Clip clip = currentClip;
      if (clip != null && clip.isOpen()) {
         xhxMzLSM(clip, volume);
      }
   }

   public static void UifxwNPOxlDy(Clip clip, float target) throws InterruptedException {
      long stepMs = 8L;

      for (int i = 1; i <= 60 && clip.isOpen(); i++) {
         float t = i / 60.0F;
         float eased = 1.0F - (1.0F - t) * (1.0F - t);
         xhxMzLSM(clip, eased * target);
         Thread.sleep(stepMs);
      }

      if (clip.isOpen()) {
         xhxMzLSM(clip, target);
      }
   }

   public static void xhxMzLSM(Clip clip, float volume) {
      if (clip.isControlSupported(Type.MASTER_GAIN)) {
         FloatControl gain = (FloatControl)clip.getControl(Type.MASTER_GAIN);
         float dB = (float)(Math.log10(volume <= 1.0E-4F ? 1.0E-4F : volume) * 20.0);
         gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));
      }
   }
}
