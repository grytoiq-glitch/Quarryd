package radatiz.arwik.utils.notification;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import radatiz.arwik.utils.animation.Animation;

@Environment(EnvType.CLIENT)
public class NotificationManager {
   public static final List<NotificationManager.Entry> entries = new ArrayList<>();

   public static void send(String text) {
      Uvf2puDiLX(text, NotificationManager.Type.INFO, null, null, null, 3000L);
   }

   public static void send(String text, NotificationManager.Type type) {
      Uvf2puDiLX(text, type, null, null, null, 3000L);
   }

   public static void send(String text, NotificationManager.Type type, long ms) {
      Uvf2puDiLX(text, type, null, null, null, ms);
   }

   public static void send(String text, NotificationManager.Type type, String glyph) {
      Uvf2puDiLX(text, type, glyph, null, null, 3000L);
   }

   public static void send(String text, NotificationManager.Type type, String glyph, long ms) {
      Uvf2puDiLX(text, type, glyph, null, null, ms);
   }

   public static void send(String text, NotificationManager.Type type, Identifier texture) {
      Uvf2puDiLX(text, type, null, texture, null, 3000L);
   }

   public static void send(String text, NotificationManager.Type type, Identifier texture, long ms) {
      Uvf2puDiLX(text, type, null, texture, null, ms);
   }

   public static void send(String text, NotificationManager.Type type, ItemStack item) {
      Uvf2puDiLX(text, type, null, null, item, 3000L);
   }

   public static void send(String text, NotificationManager.Type type, ItemStack item, long ms) {
      Uvf2puDiLX(text, type, null, null, item, ms);
   }

   public static void Uvf2puDiLX(String text, NotificationManager.Type type, String glyph, Identifier texture, ItemStack item, long ms) {
      synchronized (entries) {
         entries.add(new NotificationManager.Entry(text, type, glyph, texture, item, ms));
      }
   }

   public static List<NotificationManager.Entry> entries() {
      return entries;
   }

   @Environment(EnvType.CLIENT)
   public static class Entry {
      public final String text;
      public final NotificationManager.Type type;
      public final Animation anim = new Animation();
      public boolean removing = false;
      public final long created = System.currentTimeMillis();
      public final long duration;
      public final String iconGlyph;
      public final Identifier effectTexture;
      public final ItemStack itemStack;

      public Entry(String text, NotificationManager.Type type, String iconGlyph, Identifier effectTexture, ItemStack itemStack, long duration) {
         this.text = text;
         this.type = type;
         this.iconGlyph = iconGlyph;
         this.effectTexture = effectTexture;
         this.itemStack = itemStack;
         this.duration = duration;
      }

      public boolean isExpired() {
         return System.currentTimeMillis() - this.created >= this.duration;
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum Type {
      MODULE,
      EFFECT,
      INFO,
      WARNING;
   }
}
