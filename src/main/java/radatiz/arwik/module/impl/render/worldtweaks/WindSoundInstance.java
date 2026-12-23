package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundInstance.AttenuationType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public final class WindSoundInstance extends MovingSoundInstance {
   public static final float bcb = 0.3F;
   public static final float bcc = 0.05F;
   public static final int bcd = 40;
   public final WindSoundInstance.II1Il11l111II11IIl bce;
   public float bcf;
   public float bcg = 1.0F;
   public int bch;

   public WindSoundInstance(WindSoundInstance.II1Il11l111II11IIl var1) {
      super(SoundEvents.ITEM_ELYTRA_FLYING, SoundCategory.WEATHER, SoundInstance.createRandom());
      this.bce = var1;
      this.repeat = true;
      this.repeatDelay = 0;
      this.relative = true;
      this.attenuationType = AttenuationType.NONE;
      this.volume = 0.001F;
      this.pitch = var1.bcl;
   }

   public void tick() {
      MinecraftClient var1 = MinecraftClient.getInstance();
      WorldWeather var2 = WorldWeather.INSTANCE;
      float var3 = var1.world == null ? 0.0F : var2.getWindSoundStrength();
      if (var3 <= 0.01F) {
         if (++this.bch > 40) {
            this.setDone();
            return;
         }
      } else {
         this.bch = 0;
      }

      float var4 = var2.getWindGustFactor();
      float var5 = this.bce == WindSoundInstance.II1Il11l111II11IIl.ROAR ? var3 * (0.35F + 0.65F * var4) : var3 * Sc8X6pPgWyw(0.55F, 0.95F, var4);
      this.bcf = this.bcf + (var5 - this.bcf) * 0.1F;
      float var6 = 1.0F;
      if (var1.world != null && var1.gameRenderer != null) {
         BlockPos var7 = BlockPos.ofFloored(var1.gameRenderer.getCamera().getCameraPos());
         if (!var1.world.isSkyVisible(var7)) {
            var6 = this.bce == WindSoundInstance.II1Il11l111II11IIl.ROAR ? 0.3F : 0.05F;
         }
      }

      this.bcg = this.bcg + (var6 - this.bcg) * 0.08F;
      this.volume = Math.max(0.001F, this.bcf * this.bcg * this.bce.bck);
      this.pitch = (this.bce.bcl + this.bce.bcm * var4) * (0.88F + 0.12F * this.bcg);
   }

   public boolean shouldAlwaysPlay() {
      return true;
   }

   public static float Sc8X6pPgWyw(float var0, float var1, float var2) {
      float var3 = Math.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
      return var3 * var3 * (3.0F - 2.0F * var3);
   }

   @Environment(EnvType.CLIENT)
   public static enum II1Il11l111II11IIl {
      ROAR(0.55F, 0.4F, 0.3F),
      WHISTLE(0.16F, 1.22F, 0.38F);

      public final float bck;
      public final float bcl;
      public final float bcm;

      II1Il11l111II11IIl(float var3, float var4, float var5) {
         this.bck = var3;
         this.bcl = var4;
         this.bcm = var5;
      }
   }
}
