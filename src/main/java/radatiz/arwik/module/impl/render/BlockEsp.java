package radatiz.arwik.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import org.joml.Matrix4f;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.colors.ColorUtil;

@ModuleInfo(
   name = "Block ESP",
   category = Category.RENDER,
   desc = "Подсвечивает блоки в радиусе"
)
@Environment(EnvType.CLIENT)
public class BlockEsp extends Module {
   public SliderSetting radius = new SliderSetting(this, "Радиус", 30.0F, 5.0F, 60.0F, 5.0F);
   public static BlockEsp instance;
   public final List<String> blockIds = new CopyOnWriteArrayList<>();
   public final List<BlockPos> foundBlocks = new CopyOnWriteArrayList<>();
   public final BufferAllocator allocator = new BufferAllocator(262144);
   public int scanTick = 0;
   public static final RenderPipeline BOX_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "block_esp"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer BOX_LAYER = RenderLayer.of("block_esp", RenderSetup.builder(BOX_PIPELINE).expectedBufferSize(4096).build());

   public BlockEsp() {
      instance = this;
   }

   public static BlockEsp getInstance() {
      return instance;
   }

   public boolean addBlock(Block block) {
      String id = Registries.BLOCK.getId(block).toString();
      if (this.blockIds.contains(id)) {
         return false;
      } else {
         this.blockIds.add(id);
         this.rescan();
         return true;
      }
   }

   public boolean removeBlock(Block block) {
      boolean removed = this.blockIds.remove(Registries.BLOCK.getId(block).toString());
      if (removed) {
         this.rescan();
      }

      return removed;
   }

   public int clearBlocks() {
      int count = this.blockIds.size();
      this.blockIds.clear();
      this.rescan();
      return count;
   }

   public Set<Block> getTargetBlocks() {
      Set<Block> targetBlocks = new HashSet<>();

      for (String id : this.blockIds) {
         Identifier identifier = Identifier.tryParse(id);
         if (identifier != null) {
            Registries.BLOCK.getOptionalValue(identifier).ifPresent(targetBlocks::add);
         }
      }

      return targetBlocks;
   }

   @Override
   public void onDisable() {
      this.foundBlocks.clear();
      this.scanTick = 0;
   }

   public void rescan() {
      this.scanTick = 5;
   }

   @EventHandler
   public void onTick(EventTick e) {
      if (mc.world != null && mc.player != null) {
         Set<Block> targetBlocks = this.getTargetBlocks();
         if (targetBlocks.isEmpty()) {
            this.foundBlocks.clear();
         } else if (++this.scanTick >= 5) {
            this.scanTick = 0;
            List<BlockPos> found = new ArrayList<>();
            int r = this.radius.getValue().intValue();
            int px = mc.player.getBlockX();
            int py = mc.player.getBlockY();
            int pz = mc.player.getBlockZ();
            int minY = mc.world.getBottomY();
            int maxY = mc.world.getTopYInclusive();
            Mutable mutable = new Mutable();

            label48:
            for (int x = px - r; x <= px + r; x++) {
               for (int z = pz - r; z <= pz + r; z++) {
                  if (mc.world.isChunkLoaded(x >> 4, z >> 4)) {
                     for (int y = Math.max(minY, py - r); y <= Math.min(maxY, py + r); y++) {
                        mutable.set(x, y, z);
                        Block block = mc.world.getBlockState(mutable).getBlock();
                        if (targetBlocks.contains(block)) {
                           found.add(mutable.toImmutable());
                           if (found.size() >= 2000) {
                              break label48;
                           }
                        }
                     }
                  }
               }
            }

            this.foundBlocks.clear();
            this.foundBlocks.addAll(found);
         }
      } else {
         this.foundBlocks.clear();
      }
   }

   @EventHandler
   public void onRender3D(EventRender3D e) {
      if (mc.world != null && mc.player != null && !this.foundBlocks.isEmpty()) {
         Immediate immediate = VertexConsumerProvider.immediate(this.allocator);
         Matrix4f matrix = e.getMatrixStack().peek().getPositionMatrix();
         Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
         int color = ColorUtil.fade(1);
         int cB = ColorUtil.replAlpha(color, 0.7F);
         int cT = ColorUtil.replAlpha(color, 0.0F);
         VertexConsumer buffer = immediate.getBuffer(BOX_LAYER);

         for (BlockPos pos : this.foundBlocks) {
            float x0 = (float)(pos.getX() - cam.x);
            float y0 = (float)(pos.getY() - cam.y);
            float z0 = (float)(pos.getZ() - cam.z);
            qQzCyD3ELH(buffer, matrix, x0, y0, z0, x0 + 1.0F, y0 + 1.0F, z0 + 1.0F, cB, cT);
         }

         immediate.draw();
      }
   }

   public static void qQzCyD3ELH(VertexConsumer b, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, int cB, int cT) {
      b.vertex(m, x0, y0, z0).color(cB);
      b.vertex(m, x1, y0, z0).color(cB);
      b.vertex(m, x1, y0, z1).color(cB);
      b.vertex(m, x0, y0, z1).color(cB);
      b.vertex(m, x0, y1, z0).color(cT);
      b.vertex(m, x0, y1, z1).color(cT);
      b.vertex(m, x1, y1, z1).color(cT);
      b.vertex(m, x1, y1, z0).color(cT);
      b.vertex(m, x0, y0, z1).color(cB);
      b.vertex(m, x1, y0, z1).color(cB);
      b.vertex(m, x1, y1, z1).color(cT);
      b.vertex(m, x0, y1, z1).color(cT);
      b.vertex(m, x1, y0, z0).color(cB);
      b.vertex(m, x0, y0, z0).color(cB);
      b.vertex(m, x0, y1, z0).color(cT);
      b.vertex(m, x1, y1, z0).color(cT);
      b.vertex(m, x0, y0, z0).color(cB);
      b.vertex(m, x0, y0, z1).color(cB);
      b.vertex(m, x0, y1, z1).color(cT);
      b.vertex(m, x0, y1, z0).color(cT);
      b.vertex(m, x1, y0, z1).color(cB);
      b.vertex(m, x1, y0, z0).color(cB);
      b.vertex(m, x1, y1, z0).color(cT);
      b.vertex(m, x1, y1, z1).color(cT);
   }
}
