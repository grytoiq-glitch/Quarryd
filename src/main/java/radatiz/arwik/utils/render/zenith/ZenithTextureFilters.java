package radatiz.arwik.utils.render.zenith;

import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class ZenithTextureFilters {
   public static final Set<Identifier> aZl = ConcurrentHashMap.newKeySet();
   public static final Map<GpuTextureView, AddressMode> aZm = Collections.synchronizedMap(new WeakHashMap<>());
   public static final ZenithTextureFilters.II1Il11l111II11IIl[] aZn = new ZenithTextureFilters.II1Il11l111II11IIl[64];

   public static void smooth(@Nullable Identifier var0) {
      if (var0 != null) {
         aZl.add(var0);
      }
   }

   public static FilterMode IIl1IlII1III1IIl1IIl(@Nullable Identifier var0) {
      return var0 != null && aZl.contains(var0) ? FilterMode.LINEAR : FilterMode.NEAREST;
   }

   @Nullable
   public static GpuTextureView l11II1IIl1IIlIll1IIl(@Nullable Identifier var0) {
      return var0 == null ? null : l1I1IlllIlI(MinecraftClient.getInstance().getTextureManager().getTexture(var0));
   }

   @Nullable
   public static GpuTextureView l1I1IlllIlI(@Nullable AbstractTexture var0) {
      if (var0 == null) {
         return null;
      } else {
         GpuTextureView var1 = var0.getGlTextureView();
         AddressMode var2 = var0.getSampler().getAddressModeU();
         if (var1 == null) {
            aZm.put(null, var2);
            return null;
         } else {
            int var3 = System.identityHashCode(var1) & aZn.length - 1;
            ZenithTextureFilters.II1Il11l111II11IIl var4 = aZn[var3];
            if (var4 == null || var4.view != var1 || var4.mode != var2) {
               aZm.put(var1, var2);
               aZn[var3] = new ZenithTextureFilters.II1Il11l111II11IIl(var1, var2);
            }

            return var1;
         }
      }
   }

   public static AddressMode II1Il11l111II11IIl(@Nullable GpuTextureView var0) {
      if (var0 == null) {
         return AddressMode.CLAMP_TO_EDGE;
      } else {
         int var1 = System.identityHashCode(var0) & aZn.length - 1;
         ZenithTextureFilters.II1Il11l111II11IIl var2 = aZn[var1];
         AddressMode var3;
         if (var2 != null && var2.view == var0) {
            var3 = var2.mode;
         } else {
            var3 = aZm.get(var0);
            aZn[var1] = new ZenithTextureFilters.II1Il11l111II11IIl(var0, var3);
         }

         return var3 != null ? var3 : AddressMode.CLAMP_TO_EDGE;
      }
   }

   @Nullable
   public static GpuTextureView ll1I1lI1l11ll(int var0) {
      return null;
   }

   @Nullable
   public static GpuTextureView l1I1IlllIlI(@Nullable GpuTextureView var0) {
      return var0;
   }

   @Environment(EnvType.CLIENT)
   public record II1Il11l111II11IIl(GpuTextureView view, @Nullable AddressMode mode) {
   }
}
