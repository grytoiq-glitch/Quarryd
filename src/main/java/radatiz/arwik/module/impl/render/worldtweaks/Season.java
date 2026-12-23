package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum Season {
   WINTER("winter", 8.0F, 14.0F),
   SPRING("spring", 13.0F, 40.0F),
   SUMMER("summer", 17.0F, 58.0F),
   AUTUMN("autumn", 10.5F, 28.0F);

   public final String aZI;
   public final float aZJ;
   public final float aZK;

   Season(String var3, float var4, float var5) {
      this.aZI = var3;
      this.aZJ = var4;
      this.aZK = var5;
   }

   public boolean IIIIl1lIlIII1IlI11ll1() {
      return this == WINTER;
   }

   public Season lIIlIIlII11llI() {
      return values()[(this.ordinal() + 1) % values().length];
   }

   public static Season Il11lIII1l1lI(int var0) {
      return switch (var0) {
         case 1, 2, 12 -> WINTER;
         case 3, 4, 5 -> SPRING;
         case 6, 7, 8 -> SUMMER;
         default -> AUTUMN;
      };
   }

   public float I1I1l111lI(float var1) {
      float var2 = (var1 % 24.0F + 24.0F) % 24.0F;
      float var3 = 12.0F - this.aZJ * 0.5F;
      float var4 = 12.0F + this.aZJ * 0.5F;
      if (var2 >= var3 && var2 <= var4) {
         return 6.0F + (var2 - var3) / this.aZJ * 12.0F;
      } else {
         float var5 = 24.0F - this.aZJ;
         float var6 = var2 > var4 ? var2 - var4 : var2 + 24.0F - var4;
         return (18.0F + var6 / var5 * 12.0F) % 24.0F;
      }
   }

   public float I1I1lIllIllll11(float var1) {
      float var2 = (var1 % 24.0F + 24.0F) % 24.0F;
      float var3 = 12.0F - this.aZJ * 0.5F;
      if (var2 >= 6.0F && var2 <= 18.0F) {
         return var3 + (var2 - 6.0F) / 12.0F * this.aZJ;
      } else {
         float var4 = 24.0F - this.aZJ;
         float var5 = var2 >= 18.0F ? var2 - 18.0F : var2 + 6.0F;
         return (12.0F + this.aZJ * 0.5F + var5 / 12.0F * var4) % 24.0F;
      }
   }
}
