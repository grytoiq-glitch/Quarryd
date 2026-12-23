package radatiz.arwik.module.impl.utils;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Matrix4f;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.utils.colors.ColorUtil;

@ModuleInfo(
   name = "Warden Helper",
   desc = "Отслеживание сундуков в Варден зоне: таймеры, ESP и неймтеги",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class WardenHelper extends Module {
   public static final Pattern TIME_PATTERN = Pattern.compile("(\\d{1,2}):(\\d{2})(?::(\\d{2}))?");
   public static final Pattern SECONDS_PATTERN = Pattern.compile("(\\d+)\\s*(с|s|сек|sec)");
   public final Map<BlockPos, WardenHelper.ChestData> trackedChests = new ConcurrentHashMap<>();
   public final Set<BlockPos> gpsNotified = new HashSet<>();
   public final Set<BlockPos> chatNotified = new HashSet<>();
   public static final int COLOR_RED = ColorUtil.getColor(255, 60, 60, 180);
   public static final int COLOR_YELLOW = ColorUtil.getColor(255, 220, 50, 180);
   public static final int COLOR_GREEN = ColorUtil.getColor(60, 255, 60, 180);
   public static final int COLOR_UNKNOWN = ColorUtil.getColor(180, 180, 180, 120);
   public final BufferAllocator allocator = new BufferAllocator(262144);
   public static final RenderPipeline BOX_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "warden_helper_esp"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer BOX_LAYER = RenderLayer.of("warden_helper_esp", RenderSetup.builder(BOX_PIPELINE).expectedBufferSize(4096).build());

   @Override
   public void onEnable() {
      super.onEnable();
      this.trackedChests.clear();
      this.gpsNotified.clear();
      this.chatNotified.clear();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.trackedChests.clear();
      this.gpsNotified.clear();
      this.chatNotified.clear();
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent event) {
      this.trackedChests.clear();
      this.gpsNotified.clear();
      this.chatNotified.clear();
   }

   @EventHandler
   public void onTick(EventTick event) {
      if (mc.player != null && mc.world != null) {
         if (this.HknDhCb()) {
            this.glfrU8yR();
         }
      }
   }

   public boolean HknDhCb() {
      if (mc.player == null) {
         return false;
      } else {
         double x = mc.player.getX();
         double z = mc.player.getZ();
         return Math.abs(Math.abs(x) - 2000.0) <= 150.0 && Math.abs(Math.abs(z) - 2000.0) <= 150.0;
      }
   }

   public boolean uIYvGw(BlockPos pos) {
      if (mc.player == null) {
         return false;
      } else {
         double x = pos.getX();
         double y = pos.getY();
         double z = pos.getZ();
         boolean inXZ = Math.abs(Math.abs(x) - 2000.0) <= 150.0 && Math.abs(Math.abs(z) - 2000.0) <= 150.0;
         boolean inY = Math.abs(y - mc.player.getY()) <= 30.0;
         return inXZ && inY;
      }
   }

   public void glfrU8yR() {
      for (Entry<BlockPos, WardenHelper.ChestData> entry : this.trackedChests.entrySet()) {
         BlockPos pos = entry.getKey();
         WardenHelper.ChestData data = entry.getValue();
         Box searchBox = new Box(pos).expand(1.0, 3.0, 1.0);
         List<ArmorStandEntity> stands = mc.world.getEntitiesByClass(ArmorStandEntity.class, searchBox, e -> e.hasCustomName());
         boolean foundTimer = false;

         for (ArmorStandEntity stand : stands) {
            String name = stand.getCustomName().getString();
            String clean = ColorUtil.removeFormatting(name);
            if (clean != null) {
               long seconds = this.lxGNEoN(clean);
               if (seconds >= 0L) {
                  data.updateFromHologram(seconds);
                  foundTimer = true;
                  break;
               }
            }
         }

         if (!foundTimer) {
            data.hologramVisible = false;
         }
      }
   }

   public long lxGNEoN(String text) {
      Matcher timeMatcher = TIME_PATTERN.matcher(text);
      if (timeMatcher.find()) {
         if (timeMatcher.group(3) != null) {
            int hours = Integer.parseInt(timeMatcher.group(1));
            int minutes = Integer.parseInt(timeMatcher.group(2));
            int seconds = Integer.parseInt(timeMatcher.group(3));
            return hours * 3600L + minutes * 60L + seconds;
         } else {
            int minutes = Integer.parseInt(timeMatcher.group(1));
            int seconds = Integer.parseInt(timeMatcher.group(2));
            return minutes * 60L + seconds;
         }
      } else {
         Matcher secMatcher = SECONDS_PATTERN.matcher(text);
         if (secMatcher.find()) {
            return Long.parseLong(secMatcher.group(1));
         } else {
            String stripped = text.replaceAll("[^0-9:]", "").trim();
            if (!stripped.isEmpty() && stripped.matches("\\d+")) {
               long val = Long.parseLong(stripped);
               if (val > 0L && val < 36000L) {
                  return val;
               }
            }

            return -1L;
         }
      }
   }

   @EventHandler(
      priority = -500
   )
   public void onRender3D(EventRender3D event) {
      if (mc.player != null && mc.world != null) {
         if (this.HknDhCb()) {
            Matrix4f matrix = event.getMatrixStack().peek().getPositionMatrix();
            Vec3d camPos = mc.gameRenderer.getCamera().getCameraPos();
            Immediate immediate = VertexConsumerProvider.immediate(this.allocator);
            VertexConsumer buffer = immediate.getBuffer(BOX_LAYER);
            ChunkPos playerChunkPos = mc.player.getChunkPos();
            int renderDistance = (Integer)mc.options.getViewDistance().getValue();

            for (int chunkX = playerChunkPos.x - renderDistance; chunkX <= playerChunkPos.x + renderDistance; chunkX++) {
               for (int chunkZ = playerChunkPos.z - renderDistance; chunkZ <= playerChunkPos.z + renderDistance; chunkZ++) {
                  WorldChunk chunk = mc.world.getChunk(chunkX, chunkZ);
                  if (chunk != null) {
                     for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                        if (blockEntity instanceof ChestBlockEntity) {
                           BlockPos pos = blockEntity.getPos();
                           if (this.uIYvGw(pos)) {
                              if (!this.trackedChests.containsKey(pos)) {
                                 this.trackedChests.put(pos, new WardenHelper.ChestData(pos));
                              }

                              WardenHelper.ChestData data = this.trackedChests.get(pos);
                              if (data.hasTimer()) {
                                 int color = this.WpFQvaKPO(data);
                                 float x1 = (float)(pos.getX() - camPos.x);
                                 float y1 = (float)(pos.getY() - camPos.y);
                                 float z1 = (float)(pos.getZ() - camPos.z);
                                 int cB = ColorUtil.replAlpha(color, 0.8F);
                                 int cT = ColorUtil.replAlpha(color, 0.0F);
                                 this.tJsZxajfex(buffer, matrix, x1, y1, z1, x1 + 1.0F, y1 + 1.0F, z1 + 1.0F, cB, cT);
                              }
                           }
                        }
                     }
                  }
               }
            }

            immediate.draw();
         }
      }
   }

   public String qDIz2EBa(int totalSec) {
      if (totalSec <= 0) {
         return "0:00";
      } else {
         int m = totalSec / 60;
         int s = totalSec % 60;
         return String.format("%d:%02d", m, s);
      }
   }

   public int WpFQvaKPO(WardenHelper.ChestData data) {
      if (!data.hasTimer()) {
         return COLOR_UNKNOWN;
      } else {
         float remaining = data.getRemainingSeconds();
         if (remaining <= 0.0F) {
            float pulse = (float)(Math.sin(System.currentTimeMillis() / 200.0) * 0.3 + 0.7);
            int g = (int)(255.0F * pulse);
            return ColorUtil.getColor(0, g, (int)(128.0F * pulse), 220);
         } else if (remaining > 120.0F) {
            return COLOR_RED;
         } else if (remaining > 20.0F) {
            float factor = 1.0F - (remaining - 20.0F) / 100.0F;
            return ColorUtil.interpolateColor(COLOR_RED, COLOR_YELLOW, factor);
         } else {
            float factor = 1.0F - remaining / 20.0F;
            return ColorUtil.interpolateColor(COLOR_YELLOW, COLOR_GREEN, factor);
         }
      }
   }

   public void tJsZxajfex(VertexConsumer b, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, int cB, int cT) {
      b.vertex(m, x1, y1, z1).color(cB);
      b.vertex(m, x2, y1, z1).color(cB);
      b.vertex(m, x2, y1, z2).color(cB);
      b.vertex(m, x1, y1, z2).color(cB);
      b.vertex(m, x1, y2, z1).color(cT);
      b.vertex(m, x1, y2, z2).color(cT);
      b.vertex(m, x2, y2, z2).color(cT);
      b.vertex(m, x2, y2, z1).color(cT);
      b.vertex(m, x1, y1, z1).color(cB);
      b.vertex(m, x1, y2, z1).color(cT);
      b.vertex(m, x2, y2, z1).color(cT);
      b.vertex(m, x2, y1, z1).color(cB);
      b.vertex(m, x1, y1, z2).color(cB);
      b.vertex(m, x2, y1, z2).color(cB);
      b.vertex(m, x2, y2, z2).color(cT);
      b.vertex(m, x1, y2, z2).color(cT);
      b.vertex(m, x1, y1, z1).color(cB);
      b.vertex(m, x1, y1, z2).color(cB);
      b.vertex(m, x1, y2, z2).color(cT);
      b.vertex(m, x1, y2, z1).color(cT);
      b.vertex(m, x2, y1, z1).color(cB);
      b.vertex(m, x2, y2, z1).color(cT);
      b.vertex(m, x2, y2, z2).color(cT);
      b.vertex(m, x2, y1, z2).color(cB);
   }

   @Environment(EnvType.CLIENT)
   public static class ChestData {
      public final BlockPos pos;
      public long readyAtMs = -1L;
      public long lastHologramUpdateMs = 0L;
      public boolean hologramVisible = false;
      public long lastReadSeconds = -1L;

      public ChestData(BlockPos pos) {
         this.pos = pos;
      }

      public void updateFromHologram(long remainingSeconds) {
         this.hologramVisible = true;
         this.lastHologramUpdateMs = System.currentTimeMillis();
         long newReadyAt = System.currentTimeMillis() + remainingSeconds * 1000L;
         if (this.readyAtMs == -1L) {
            this.readyAtMs = newReadyAt;
            this.lastReadSeconds = remainingSeconds;
         } else {
            float currentEstimate = this.getRemainingSeconds();
            float diff = Math.abs(currentEstimate - (float)remainingSeconds);
            if (diff > 3.0F) {
               this.readyAtMs = newReadyAt;
            }

            this.lastReadSeconds = remainingSeconds;
         }
      }

      public boolean hasTimer() {
         return this.readyAtMs > 0L;
      }

      public float getRemainingSeconds() {
         if (this.readyAtMs <= 0L) {
            return -1.0F;
         } else {
            float remaining = (float)(this.readyAtMs - System.currentTimeMillis()) / 1000.0F;
            return Math.max(0.0F, remaining);
         }
      }

      public void reset() {
         this.readyAtMs = -1L;
         this.hologramVisible = false;
         this.lastReadSeconds = -1L;
      }
   }
}
