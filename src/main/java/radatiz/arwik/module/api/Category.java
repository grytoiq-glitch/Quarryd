package radatiz.arwik.module.api;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.utils.animation.satoshi.Animation;
import radatiz.arwik.utils.animation.satoshi.EaseInOutQuad;

@Environment(EnvType.CLIENT)
public enum Category {
   COMBAT("Combat", "B"),
   MOVEMENT("Movement", "H"),
   PLAYER("Player", "N"),
   OTHER("Misc", "L"),
   RENDER("Render", "Q");

   public final String name;
   public final String icon;
   public Animation alphaS = new EaseInOutQuad(300, 1.0);
   public Animation alphaS2 = new EaseInOutQuad(300, 1.0);
   public radatiz.arwik.utils.animation.Animation animation = new radatiz.arwik.utils.animation.Animation();

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public String getIcon() {
      return this.icon;
   }

   @Generated
   public Animation getAlphaS() {
      return this.alphaS;
   }

   @Generated
   public Animation getAlphaS2() {
      return this.alphaS2;
   }

   @Generated
   public radatiz.arwik.utils.animation.Animation getAnimation() {
      return this.animation;
   }

   @Generated
   Category(final String name, final String icon) {
      this.name = name;
      this.icon = icon;
   }
}
