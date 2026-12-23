package radatiz.arwik.mixin;

import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Environment(EnvType.CLIENT)
@Mixin({SpriteAtlasTexture.class})
public interface SpriteAtlasTextureAccessor {
   @Accessor("sprites")
   Map<Identifier, Sprite> nightshift$sprites();

   @Accessor("spritesToLoad")
   List<Sprite> nightshift$spritesToLoad();

   @Accessor("spritesToLoad")
   void nightshift$setSpritesToLoad(List<Sprite> var1);

   @Accessor("mipLevel")
   int nightshift$mipLevel();

   @Invoker("upload")
   void nightshift$upload();
}
