package radatiz.arwik.manager.event_impl;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.manager.events.CancellableEvent;

@Environment(EnvType.CLIENT)
public class FogEvent extends CancellableEvent {
   public float distance;
   public int color;
   public float renderDistanceStart = Float.NaN;
   public float initialDistance;
   public float initialStart;
   public int initialColor;
   public boolean atmospheric = true;

   @Generated
   public float getDistance() {
      return this.distance;
   }

   @Generated
   public int getColor() {
      return this.color;
   }

   @Generated
   public float getRenderDistanceStart() {
      return this.renderDistanceStart;
   }

   @Generated
   public float getInitialDistance() {
      return this.initialDistance;
   }

   @Generated
   public float getInitialStart() {
      return this.initialStart;
   }

   @Generated
   public int getInitialColor() {
      return this.initialColor;
   }

   @Generated
   public boolean isAtmospheric() {
      return this.atmospheric;
   }

   @Generated
   public void setDistance(float distance) {
      this.distance = distance;
   }

   @Generated
   public void setColor(int color) {
      this.color = color;
   }

   @Generated
   public void setRenderDistanceStart(float renderDistanceStart) {
      this.renderDistanceStart = renderDistanceStart;
   }

   @Generated
   public void setInitialDistance(float initialDistance) {
      this.initialDistance = initialDistance;
   }

   @Generated
   public void setInitialStart(float initialStart) {
      this.initialStart = initialStart;
   }

   @Generated
   public void setInitialColor(int initialColor) {
      this.initialColor = initialColor;
   }

   @Generated
   public void setAtmospheric(boolean atmospheric) {
      this.atmospheric = atmospheric;
   }
}
