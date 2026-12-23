package radatiz.arwik.module.api.preview;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public final class PreviewContext {
   public OtherClientPlayerEntity dummy;
   public Vec3d anchor = Vec3d.ZERO;
   public float distance;
   public float height;
   public int phase;
   public long startedAt = System.currentTimeMillis();

   public OtherClientPlayerEntity dummy() {
      return this.dummy;
   }

   public Vec3d anchor() {
      return this.anchor;
   }

   public float distance() {
      return this.distance;
   }

   public float height() {
      return this.height;
   }

   public int phase() {
      return this.phase;
   }

   public long elapsedMs() {
      return System.currentTimeMillis() - this.startedAt;
   }

   public void setDummy(OtherClientPlayerEntity dummy) {
      this.dummy = dummy;
   }

   public void setAnchor(Vec3d anchor) {
      this.anchor = anchor;
   }

   public void setDistance(float distance) {
      this.distance = distance;
   }

   public void setHeight(float height) {
      this.height = height;
   }

   public void nextPhase() {
      this.phase++;
   }

   public void reset() {
      this.dummy = null;
      this.anchor = Vec3d.ZERO;
      this.phase = 0;
      this.startedAt = System.currentTimeMillis();
   }
}
