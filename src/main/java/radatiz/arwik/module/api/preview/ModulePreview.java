package radatiz.arwik.module.api.preview;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.screen.PreviewEditor;

@Environment(EnvType.CLIENT)
public interface ModulePreview {
   PreviewSettings previewSettings();

   default boolean isPreviewActive() {
      return this instanceof Module module && PreviewEditor.getInstance().isEditing(module);
   }

   void previewSpawn(PreviewContext var1);

   default boolean previewNeedsDummy() {
      return false;
   }

   default boolean previewControlsDummy() {
      return false;
   }

   default void previewStart(PreviewContext ctx) {
   }

   default void previewTick(PreviewContext ctx) {
   }

   default void previewStop() {
   }
}
