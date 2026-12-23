package radatiz.arwik.utils.render.zenith;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.ApiStatus.Internal;

@Environment(EnvType.CLIENT)
public class ZenithShaderEntry extends ZenithCustomShader {
   public static final List<ZenithShaderEntry> aTz = new ArrayList<>();

   public ZenithShaderEntry(Identifier var1, VertexFormat var2) {
      super(kRfrAfUgai(var1), var2, ZenithPipelineCache.l1I1IlllIlI(var2));
      aTz.add(this);
   }

   public static Identifier kRfrAfUgai(Identifier var0) {
      return var0.getPath().startsWith("core/") ? var0 : var0.withPrefixedPath("core/");
   }

   public ZenithShaderEntry l111l11l1lll1I111llI1l1Il1lll() {
      ZenithImmediateDraw.II1Il11l111II11IIl(this);
      return this;
   }

   public void Il1l1llIIl1I() {
   }

   @Override
   public ZenithUniformHandle l1l11Il1l11IlllIIllI(String var1) {
      return super.l1l11Il1l11IlllIIllI(var1);
   }

   @Internal
   public static void IlIII11II11Il1I11I1IIlll() {
      for (ZenithShaderEntry var1 : aTz) {
         var1.I11l11IlIIl11lIIII();
         var1.Il1l1llIIl1I();
      }
   }
}
