package radatiz.arwik.module.impl.display.interfaceimpl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.impl.display.InterFace;
import radatiz.arwik.utils.annotation.IMinecraft;

@Environment(EnvType.CLIENT)
public interface element extends IMinecraft {
   void onRender(DragSetting var1, InterFace var2);
}
