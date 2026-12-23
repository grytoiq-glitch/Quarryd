package radatiz.arwik.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.theme.Theme;
import radatiz.arwik.utils.animation.Animation;

@Environment(EnvType.CLIENT)
public final class GhostChip {
   public Theme theme;
   public final Animation anim = new Animation();
}
