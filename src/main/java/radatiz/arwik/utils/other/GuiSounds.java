package radatiz.arwik.utils.other;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GuiSounds {
   public static final String DIR = "gui/";
   public static long lastTick;
   public static long lastType;

   public static boolean QZndLBU(long last, long delay) {
      return System.currentTimeMillis() - last >= delay;
   }

   public static void qT93oh5facp(String name, float volume) {
      SoundUtil.playSound_wav("gui/" + name, volume);
   }

   public static void GugzfF1FDN(String name, float volume, float pitch) {
      SoundUtil.playSound_wav("gui/" + name, volume, pitch);
   }

   public static void open() {
      qT93oh5facp("gui_open", 0.45F);
   }

   public static void close() {
      qT93oh5facp("gui_close", 0.45F);
   }

   public static void editor() {
      qT93oh5facp("gui_anime", 0.4F);
   }

   public static void category(int index, int total) {
      float t = total <= 1 ? 0.0F : (float)index / (total - 1);
      GugzfF1FDN("gui_category", 0.45F, 0.97F + 0.08F * t);
   }

   public static void theme(int index, int total) {
      float t = total <= 1 ? 0.0F : (float)index / (total - 1);
      GugzfF1FDN("gui_theme", 0.45F, 0.95F + 0.14F * t);
   }

   public static void expand(boolean opened) {
      qT93oh5facp(opened ? "gui_module_open" : "gui_module_close", 0.45F);
   }

   public static void toggle(boolean value) {
      qT93oh5facp(value ? "gui_boolean_enable" : "gui_boolean_disable", 0.4F);
   }

   public static void chip(int index, int total) {
      float t = total <= 1 ? 0.0F : (float)index / (total - 1);
      GugzfF1FDN("gui_mode_multi", 0.45F, 0.95F + 0.15F * t);
   }

   public static void chipMulti(boolean value) {
      qT93oh5facp(value ? "gui_boolean2_enable" : "gui_boolean2_disable", 0.4F);
   }

   public static void button() {
      qT93oh5facp("gui_open_button", 0.4F);
   }

   public static void sliderGrab() {
      qT93oh5facp("gui_click", 0.35F);
   }

   public static void sliderTick(float percent) {
      if (QZndLBU(lastTick, 22L)) {
         lastTick = System.currentTimeMillis();
         GugzfF1FDN("gui_slider", 0.35F, 0.9F + 0.35F * Math.max(0.0F, Math.min(1.0F, percent)));
      }
   }

   public static void sliderRelease() {
      GugzfF1FDN("gui_slider", 0.3F, 1.25F);
   }

   public static void bindStart() {
      qT93oh5facp("gui_binding", 0.45F);
   }

   public static void bindSet() {
      qT93oh5facp("gui_bind", 0.4F);
   }

   public static void bindReset() {
      qT93oh5facp("gui_clear", 0.4F);
   }

   public static void editStart() {
      qT93oh5facp("gui_click", 0.4F);
   }

   public static void editCommit() {
      qT93oh5facp("gui_bind", 0.35F);
   }

   public static void editCancel() {
      qT93oh5facp("gui_clear", 0.35F);
   }

   public static void type() {
      if (QZndLBU(lastType, 25L)) {
         lastType = System.currentTimeMillis();
         GugzfF1FDN("gui_key_click", 0.35F, 1.0F + (float)(Math.random() * 0.12F - 0.06F));
      }
   }

   public static void erase() {
      if (QZndLBU(lastType, 25L)) {
         lastType = System.currentTimeMillis();
         GugzfF1FDN("gui_key_click", 0.3F, 0.88F);
      }
   }

   public static void searchClear() {
      qT93oh5facp("gui_clear", 0.4F);
   }

   public static void picker(boolean opened) {
      qT93oh5facp(opened ? "gui_multi_open" : "gui_multi_close", 0.4F);
   }

   public static void colorTick(float percent) {
      if (QZndLBU(lastTick, 28L)) {
         lastTick = System.currentTimeMillis();
         GugzfF1FDN("gui_slider", 0.3F, 0.9F + 0.35F * Math.max(0.0F, Math.min(1.0F, percent)));
      }
   }

   public static void scroll() {
      if (QZndLBU(lastTick, 55L)) {
         lastTick = System.currentTimeMillis();
         qT93oh5facp("gui_scroll", 0.35F);
      }
   }
}
