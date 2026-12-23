package radatiz.arwik.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.Identifier;
import net.minecraft.util.AssetInfo.TextureAssetInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radatiz.arwik.Client;

@Environment(EnvType.CLIENT)
@Mixin({AbstractClientPlayerEntity.class})
public abstract class PlayerListEntryMixin {
   @Unique
   private static final Identifier CAPE_ID = Identifier.of("client", "cape");
   @Unique
   private static final TextureAssetInfo CAPE_ASSET = new TextureAssetInfo(CAPE_ID);

   @Inject(
      method = {"getSkin"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void replaceCape(CallbackInfoReturnable<SkinTextures> cir) {
      AbstractClientPlayerEntity player = (AbstractClientPlayerEntity)(Object)this;
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.player != null) {
         boolean isLocal = player.getUuid().equals(client.player.getUuid());
         boolean isFriend = Client.get().friendManager().isFriend(player.getName().getString());
         if (isLocal || isFriend) {
            SkinTextures old = (SkinTextures)cir.getReturnValue();
            cir.setReturnValue(new SkinTextures(old.body(), CAPE_ASSET, CAPE_ASSET, old.model(), old.secure()));
         }
      }
   }
}
