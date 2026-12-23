package radatiz.arwik.module.impl.combat.aura;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.module.impl.combat.aura.rotation.FunTimeRotation;
import radatiz.arwik.module.impl.combat.aura.rotation.HvHRotation;
import radatiz.arwik.module.impl.combat.aura.rotation.MatrixRotation;
import radatiz.arwik.module.impl.combat.aura.rotation.SnapRotation;
import radatiz.arwik.module.impl.combat.aura.rotation.ZenithBcCameraRotation;
import radatiz.arwik.module.impl.combat.aura.rotation.ZenithHolyWorldRotation;
import radatiz.arwik.utils.aura.NeuroRotation;

@Environment(EnvType.CLIENT)
public enum RotationType {
   FUNTIME("FunTime", new ZenithBcCameraRotation("bc_camera_testnerv.json", true)),
   HOLYWORLD("HolyWorld", new ZenithHolyWorldRotation()),
   NEURO("Neuro", new ZenithBcCameraRotation("bc_camera_testnerv_2.json", true)),
   FUNTIME_LEGACY("FunTime_Legacy", new FunTimeRotation()),
   MATRIX("Default", new MatrixRotation()),
   SNAP("Snap", new SnapRotation()),
   NEURO_LEGACY("Neuro_Legacy", new NeuroRotation()),
   HVH("HvH", new HvHRotation());

   public final String name;
   public final RotationAura rotation;

   public static void resetZenithRotations() {
      ZenithBcCameraRotation.resetAll();
      if (HOLYWORLD.rotation instanceof ZenithHolyWorldRotation hw) {
         hw.reset();
      }
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public RotationAura getRotation() {
      return this.rotation;
   }

   @Generated
   RotationType(final String name, final RotationAura rotation) {
      this.name = name;
      this.rotation = rotation;
   }
}
