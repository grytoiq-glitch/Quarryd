package radatiz.arwik.module.impl.utils;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.entity.Entity;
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
import radatiz.arwik.utils.math.ChatUtils;
import radatiz.arwik.utils.notification.NotificationManager;

@ModuleInfo(
   name = "DanjHelper",
   desc = "Отслеживание бочек в данже: таймеры открытия и градиентный ESP",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class DanjHelper extends Module {
   public final Map<BlockPos, DanjHelper.DanjBlockData> trackedBlocks = new ConcurrentHashMap<>();
   public final Set<BlockPos> gpsNotified = Collections.newSetFromMap(new ConcurrentHashMap<>());
   public final Set<BlockPos> chatNotified = Collections.newSetFromMap(new ConcurrentHashMap<>());
   public static final Pattern TIME_PATTERN = Pattern.compile("(\\d{1,2}):(\\d{2})(?::(\\d{2}))?");
   public static final Pattern SECONDS_PATTERN = Pattern.compile("(\\d+)\\s*(с|s|сек|sec)");
   public static final int COLOR_RED = ColorUtil.getColor(255, 60, 60, 180);
   public static final int COLOR_YELLOW = ColorUtil.getColor(255, 220, 50, 180);
   public static final int COLOR_GREEN = ColorUtil.getColor(60, 255, 60, 180);
   public static final int COLOR_UNKNOWN = ColorUtil.getColor(180, 180, 180, 120);
   public final BufferAllocator allocator = new BufferAllocator(262144);
   public static final RenderPipeline BOX_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "danj_helper_esp"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer BOX_LAYER = RenderLayer.of("danj_helper_esp", RenderSetup.builder(BOX_PIPELINE).expectedBufferSize(4096).build());

   @EventHandler
   public void onTick(EventTick event) {
      if (mc.player != null && mc.world != null) {
         if (this.PsfG6FQ()) {
            this.KCEurS7yQ();
            this.T8LKX1();
         }
      }
   }

   public boolean PsfG6FQ() {
      if (mc.player == null) {
         return false;
      } else {
         double x = mc.player.getX();
         double z = mc.player.getZ();
         return Math.abs(Math.abs(x) - 2000.0) <= 150.0 && Math.abs(Math.abs(z) - 2000.0) <= 150.0;
      }
   }

   public boolean Xm6EOSARD(BlockPos pos) {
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

   public void KCEurS7yQ() {
      Box box = mc.player.getBoundingBox().expand(32.0);

      for (Entity entity : mc.world.getOtherEntities(mc.player, box)) {
         if (entity instanceof ArmorStandEntity armorStand && armorStand.hasCustomName() && armorStand.getCustomName() != null) {
            String name = armorStand.getCustomName().getString();
            String clean = ColorUtil.removeFormatting(name);
            if (clean != null) {
               long seconds = this.D3iqRNjMRxH(clean);
               if (seconds >= 0L) {
                  BlockPos pos = armorStand.getBlockPos().down();
                  this.trackedBlocks.computeIfAbsent(pos, DanjHelper.DanjBlockData::new).updateFromHologram(seconds);
               }
            }
         }
      }
   }

   public long D3iqRNjMRxH(String text) {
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

   public void T8LKX1() {
      for (Entry<BlockPos, DanjHelper.DanjBlockData> entry : this.trackedBlocks.entrySet()) {
         BlockPos pos = entry.getKey();
         DanjHelper.DanjBlockData data = entry.getValue();
         if (data.hasTimer()) {
            float remaining = data.getRemainingSeconds();
            if (remaining <= 30.0F && remaining > 0.0F) {
               if (!this.gpsNotified.contains(pos)) {
                  mc.player.networkHandler.sendChatMessage(".gps set " + pos.getX() + " " + pos.getZ());
                  this.gpsNotified.add(pos);
               }

               if (!this.chatNotified.contains(pos)) {
                  String msg = "Бочка откроется через " + (int)remaining + " сек! [" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "]";
                  ChatUtils.addChatMessage("§b[DanjHelper] " + msg);
                  NotificationManager.send(msg, NotificationManager.Type.WARNING);
                  this.chatNotified.add(pos);
               }
            }
         }
      }
   }

   @EventHandler(
      priority = -500
   )
   public void onRender3D(EventRender3D event) {
      if (mc.player != null && mc.world != null) {
         if (this.PsfG6FQ()) {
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
                        if (blockEntity instanceof BarrelBlockEntity) {
                           BlockPos pos = blockEntity.getPos();
                           if (this.Xm6EOSARD(pos)) {
                              if (!this.trackedBlocks.containsKey(pos)) {
                                 this.trackedBlocks.put(pos, new DanjHelper.DanjBlockData(pos));
                              }

                              DanjHelper.DanjBlockData data = this.trackedBlocks.get(pos);
                              int color = this.jxzNSlNA5sH(data);
                              float x1 = (float)(pos.getX() - camPos.x);
                              float y1 = (float)(pos.getY() - camPos.y);
                              float z1 = (float)(pos.getZ() - camPos.z);
                              int cB = ColorUtil.replAlpha(color, 0.8F);
                              int cT = ColorUtil.replAlpha(color, 0.0F);
                              this.EOI13g0P(buffer, matrix, x1, y1, z1, x1 + 1.0F, y1 + 1.0F, z1 + 1.0F, cB, cT);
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

   public int jxzNSlNA5sH(DanjHelper.DanjBlockData data) {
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

   public void EOI13g0P(VertexConsumer b, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, int cB, int cT) {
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

   @EventHandler
   public void onWorldLoad(WorldLoadEvent event) {
      this.giHhWUirIY6f();
   }

   @Override
   public void onDisable() {
      this.giHhWUirIY6f();
      super.onDisable();
   }

   public void giHhWUirIY6f() {
      this.trackedBlocks.clear();
      this.gpsNotified.clear();
      this.chatNotified.clear();
   }

   @Environment(EnvType.CLIENT)
   public static class DanjBlockData {
      public final BlockPos pos;
      public long readyAtMs = -1L;

      public DanjBlockData(BlockPos pos) {
         this.pos = pos;
      }

      public void updateFromHologram(long remainingSeconds) {
         this.readyAtMs = System.currentTimeMillis() + remainingSeconds * 1000L;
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
   }
}
