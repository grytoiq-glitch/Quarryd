package radatiz.arwik.module.impl.utils;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import radatiz.arwik.manager.event_impl.AttackEvent;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.manager.event_impl.EventKey;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BindSetting;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.ChatUtils;
import radatiz.arwik.utils.other.Instance;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Fonts;

@ModuleInfo(
   name = "Report Helper",
   desc = "Очередь репортов и подсветка игроков",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class ReportHelper extends Module {
   public static final Pattern NICK_PATTERN = Pattern.compile("(?i)\\b[A-Za-z0-9_]{3,16}\\b");
   public static final Pattern REPORT_TITLE_PATTERN = Pattern.compile(
      "(?iu)(?:жалоба\\s+на|репорт\\s+на|report\\s+(?:on|for)|complaint\\s+(?:on|for))\\s+([A-Za-z0-9_]{3,16})"
   );
   public static final Pattern WAIT_SECONDS_PATTERN = Pattern.compile("(?iu)подождать:?\\s*(\\d+)\\s*сек");
   public static final long AUTO_LIST_INTERVAL_MS = 60000L;
   public static final long AUTO_LIST_PAGE_TIMEOUT_MS = 2500L;
   public static final int MAX_AUTO_LIST_PAGES = 10;
   public final BindSetting reportBind = new BindSetting(this, "Бинд репорта");
   public final ColorSetting reportColor = new ColorSetting(this, "Цвет подсветки", -43691);
   public final SliderSetting delaySeconds = new SliderSetting(this, "Задержка репорта", 31.0F, 31.0F, 90.0F, 1.0F);
   public final BooleanSetting hud = new BooleanSetting(this, "Худ", true);
   public final BooleanSetting autoCheckList = new BooleanSetting(this, "Проверять список", false);
   public final Deque<String> reportQueue = new ArrayDeque<>();
   public final Set<String> queuedNames = new LinkedHashSet<>();
   public final Set<String> reportedNames = new LinkedHashSet<>();
   public final Set<String> listNames = new LinkedHashSet<>();
   public String lastAttackedName;
   public String waitingName;
   public long waitingSince;
   public long lastListScan;
   public long nextReportAllowedAt;
   public long lastAutoListRequest;
   public long autoListRequestedAt;
   public boolean autoListScreen;
   public int autoListPagesClicked;
   public long autoListPageClickedAt;
   public String autoListLastPageSignature = "";
   public String lastFailedName;
   public static final RenderPipeline CRYSTAL_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "report_crystal"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.TRANSLUCENT)
         .build()
   );
   public static final RenderLayer CRYSTAL_LAYER = RenderLayer.of("report_crystal", RenderSetup.builder(CRYSTAL_PIPELINE).expectedBufferSize(4096).build());
   public final BufferAllocator crystalAllocator = new BufferAllocator(16384);

   public static ReportHelper get() {
      return Instance.get(ReportHelper.class);
   }

   public static boolean isAutoListActive() {
      try {
         ReportHelper helper = get();
         return helper != null && helper.isEnabled() && helper.autoListScreen;
      } catch (Exception var1) {
         return false;
      }
   }

   public static boolean isReported(Entity entity) {
      return entity instanceof PlayerEntity player ? isReportedName(player.getName().getString()) : false;
   }

   public static boolean isReportedName(String name) {
      try {
         ReportHelper helper = get();
         return helper != null && helper.isEnabled() && helper.JNTuE2st(name);
      } catch (Exception var2) {
         return false;
      }
   }

   public static int getColorForEntity(Entity entity, int fallback) {
      return isReported(entity) ? getReportColor(fallback) : fallback;
   }

   public static int getReportColor(int fallback) {
      try {
         ReportHelper helper = get();
         return helper != null && helper.isEnabled() ? helper.reportColor.getValue() : fallback;
      } catch (Exception var2) {
         return fallback;
      }
   }

   public static int getReportColorRgb(int fallback) {
      return getReportColor(fallback) & 16777215;
   }

   public static boolean hasHighlightedTargets() {
      try {
         ReportHelper helper = get();
         return helper != null && helper.isEnabled() && helper.pP7alSB() > 0;
      } catch (Exception var1) {
         return false;
      }
   }

   public static boolean shouldHighlight(Entity entity) {
      try {
         ReportHelper helper = get();
         return helper != null && helper.isEnabled() && helper.ZLhsbTcHso(entity);
      } catch (Exception var2) {
         return false;
      }
   }

   public static int getShaderColor(int fallback, Collection<Entity> targets) {
      return hasHighlightedTargets() ? getReportColor(fallback) : fallback;
   }

   @Override
   public void onDisable() {
      this.reportQueue.clear();
      this.queuedNames.clear();
      this.waitingName = null;
      this.autoListScreen = false;
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent event) {
      this.autoListScreen = false;
   }

   @EventHandler
   public void onAttack(AttackEvent event) {
      if (event.getTarget() instanceof PlayerEntity player && player != mc.player) {
         this.lastAttackedName = player.getName().getString();
      }
   }

   @EventHandler
   public void onKey(EventKey event) {
      if (mc.player != null && mc.player.networkHandler != null) {
         if (this.reportBind.getValue() != -1 && event.getKey() == this.reportBind.getValue()) {
            this.nNehoq37tXe();
         }
      }
   }

   @EventHandler
   public void onTick(EventTick event) {
      this.w8GUfu();
      this.g1M3KNjON0P();
      this.IuznfqaBGdHl();
   }

   @EventHandler
   public void onPacket(EventPacket event) {
      if (!event.isSend()) {
         if (event.getPacket() instanceof GameMessageS2CPacket message) {
            this.WaHRpfu(message.content().getString());
         }
      }
   }

   @EventHandler(
      priority = -400
   )
   public void onDisplay(EventDisplay event) {
      if (this.hud.getValue() && mc.player != null && !mc.options.hudHidden) {
         float targetScale = 2.0F;
         float currentScale = mc.getWindow().getScaleFactor();
         float scaleFix = targetScale / currentScale;
         float screenWidth = mc.getWindow().getScaledWidth() / scaleFix;
         String title = "Репорт Хелпер";
         String target = this.lastAttackedName == null ? "Цель: Нет" : "Цель: " + this.lastAttackedName;
         String queue = "Очередь: " + this.reportQueue.size();
         String wait = this.waitingName == null ? this.xeIHDtQh() : "Отправлен: " + this.waitingName;
         if (this.lastFailedName != null && this.waitingName == null && this.reportQueue.isEmpty()) {
            wait = "Ошибка: " + this.lastFailedName;
         }

         String marked = "Помечено: " + this.pP7alSB();
         float width = Math.max(118.0F, Math.max(Fonts.sf_medium.getWidth(target, 5.5F), Fonts.sf_medium.getWidth(wait, 5.5F)) + 16.0F);
         float x = screenWidth - width - 8.0F;
         float y = 42.0F;
         float height = 55.0F;
         RenderUtil.Blur.blur(x, y, width, height, 1.0F, 5.0F, ColorUtil.getRectColor(1.0F));
         Fonts.sf_medium.draw(title, x + 6.0F, y + 5.0F, 6.5F, this.reportColor.getValue());
         Fonts.sf_medium.draw(target, x + 6.0F, y + 18.0F, 5.5F, ColorUtil.WHITE);
         Fonts.sf_medium.draw(queue + " | " + marked, x + 6.0F, y + 29.0F, 5.5F, ColorUtil.WHITE);
         Fonts.sf_medium.draw(wait, x + 6.0F, y + 40.0F, 5.5F, ColorUtil.WHITE);
      }
   }

   @EventHandler
   public void onRender3D(EventRender3D e) {
      if (mc.player != null && mc.world != null) {
         float tickDelta = mc.getRenderTickCounter().getTickProgress(true);
         Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
         MatrixStack stack = e.getMatrixStack();
         Matrix4f mat = stack.peek().getPositionMatrix();
         Immediate immediate = VertexConsumerProvider.immediate(this.crystalAllocator);
         int color = this.reportColor.getValue();
         int cr = color >> 16 & 0xFF;
         int cg = color >> 8 & 0xFF;
         int cb = color & 0xFF;
         long time = System.currentTimeMillis();
         boolean any = false;

         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player && this.JNTuE2st(player.getName().getString()) && !(mc.player.squaredDistanceTo(player) > 16384.0)) {
               Vec3d pos = player.getLerpedPos(tickDelta);
               long phase = (player.getName().getString().hashCode() & 65535) * 7L;
               float spin = (float)((time + phase) % 4000L) / 4000.0F * (float) (Math.PI * 2);
               double bob = Math.sin((time + phase) / 900.0) * 0.1;
               double cx = pos.x;
               double cy = pos.y + player.getHeight() + 0.85 + bob;
               double cz = pos.z;
               this.DeNRBWE6(immediate.getBuffer(CRYSTAL_LAYER), mat, cam, cx, cy, cz, spin, cr, cg, cb);
               any = true;
            }
         }

         if (any) {
            immediate.draw();
         }
      }
   }

   public void DeNRBWE6(VertexConsumer vc, Matrix4f mat, Vec3d cam, double cx, double cy, double cz, float spin, int cr, int cg, int cb) {
      float r = 0.18F;
      float h = 0.3F;
      float x = (float)(cx - cam.x);
      float y = (float)(cy - cam.y);
      float z = (float)(cz - cam.z);
      float[][] eq = new float[4][2];

      for (int i = 0; i < 4; i++) {
         float a = spin + i * (float) (Math.PI / 2);
         eq[i][0] = x + (float)Math.cos(a) * r;
         eq[i][1] = z + (float)Math.sin(a) * r;
      }

      for (int i = 0; i < 4; i++) {
         int j = (i + 1) % 4;
         float shadeTop = i % 2 == 0 ? 1.0F : 0.78F;
         float shadeBot = i % 2 == 0 ? 0.68F : 0.52F;
         this.asMOV6WrKg(
            vc, mat, x, y + h, z, eq[i][0], y, eq[i][1], eq[j][0], y, eq[j][1], (int)(cr * shadeTop), (int)(cg * shadeTop), (int)(cb * shadeTop), 210
         );
         this.asMOV6WrKg(
            vc, mat, x, y - h, z, eq[j][0], y, eq[j][1], eq[i][0], y, eq[i][1], (int)(cr * shadeBot), (int)(cg * shadeBot), (int)(cb * shadeBot), 210
         );
      }
   }

   public void asMOV6WrKg(
      VertexConsumer vc, Matrix4f mat, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int r, int g, int b, int a
   ) {
      vc.vertex(mat, x1, y1, z1).color(r, g, b, a);
      vc.vertex(mat, x2, y2, z2).color(r, g, b, a);
      vc.vertex(mat, x3, y3, z3).color(r, g, b, a);
   }

   public void nNehoq37tXe() {
      if (this.lastAttackedName != null && !this.lastAttackedName.isBlank()) {
         this.jJmaBrM6(this.lastAttackedName);
      } else {
         ChatUtils.addChatMessage("Репорт Хелпер: Сначала ударь игрока.");
      }
   }

   public void jJmaBrM6(String name) {
      String normalized = this.MIs1LHU7QnMk(name);
      if (!normalized.isEmpty() && !this.DYWMkjs(normalized) && !this.oMZsrUbNvhz(normalized) && !this.queuedNames.contains(normalized)) {
         this.reportQueue.addLast(name);
         this.queuedNames.add(normalized);
         this.lastFailedName = null;
         ChatUtils.addChatMessage("Репорт Хелпер: Добавлен в очередь " + name);
      }
   }

   public void IuznfqaBGdHl() {
      if (mc.player != null && mc.player.networkHandler != null && !this.reportQueue.isEmpty()) {
         long now = System.currentTimeMillis();
         if (this.waitingName != null) {
            if (now - this.waitingSince <= 12000L) {
               return;
            }

            this.VKzowsqm(this.waitingName);
            this.waitingName = null;
         }

         if (now >= this.nextReportAllowedAt) {
            String name = this.reportQueue.pollFirst();
            if (name != null) {
               this.queuedNames.remove(this.MIs1LHU7QnMk(name));
               if (!this.oMZsrUbNvhz(name) && !this.DYWMkjs(name)) {
                  this.WoXc8cIBVTL("report " + name + " чит");
                  this.waitingName = name;
                  this.waitingSince = now;
               }
            }
         }
      }
   }

   public void VKzowsqm(String name) {
      String normalized = this.MIs1LHU7QnMk(name);
      if (!normalized.isEmpty() && !this.DYWMkjs(normalized) && !this.oMZsrUbNvhz(normalized) && !this.queuedNames.contains(normalized)) {
         this.reportQueue.addFirst(name);
         this.queuedNames.add(normalized);
      }
   }

   public void w8GUfu() {
      if (this.autoCheckList.getValue() && mc.player != null && mc.player.networkHandler != null) {
         if (mc.currentScreen == null && this.waitingName == null) {
            long now = System.currentTimeMillis();
            if (this.autoListScreen && now - this.autoListRequestedAt > 5000L) {
               this.autoListScreen = false;
            }

            if (now - this.lastAutoListRequest >= 60000L) {
               this.lastAutoListRequest = now;
               this.autoListRequestedAt = now;
               this.autoListScreen = true;
               this.autoListPagesClicked = 0;
               this.autoListPageClickedAt = 0L;
               this.autoListLastPageSignature = "";
               this.WoXc8cIBVTL("report list");
            }
         }
      }
   }

   public void g1M3KNjON0P() {
      if (mc.currentScreen != null && mc.player != null) {
         if (mc.currentScreen instanceof GenericContainerScreen && mc.player.currentScreenHandler instanceof GenericContainerScreenHandler handler) {
            long now = System.currentTimeMillis();
            if (now - this.lastListScan >= 500L) {
               this.lastListScan = now;
               boolean foundAny = false;
               int nextSlot = -1;
               int containerSlots = handler.getRows() * 9;

               for (int i = 0; i < Math.min(containerSlots, handler.slots.size()); i++) {
                  Slot slot = (Slot)handler.slots.get(i);
                  ItemStack stack = slot.getStack();
                  if (!stack.isEmpty()) {
                     String name = this.afDZvk(stack);
                     if (name != null) {
                        foundAny = true;
                        this.listNames.add(this.MIs1LHU7QnMk(name));
                        this.reportedNames.add(this.MIs1LHU7QnMk(name));
                     }

                     if (nextSlot == -1 && this.cu9YBk(stack)) {
                        nextSlot = i;
                     }
                  }
               }

               if (foundAny && this.waitingName != null && this.oMZsrUbNvhz(this.waitingName)) {
                  this.waitingName = null;
               }

               if (this.autoListScreen) {
                  boolean reportScreen = this.aAxrmwX() || foundAny || nextSlot != -1;
                  if (!reportScreen) {
                     this.autoListScreen = false;
                     return;
                  }

                  String signature = this.xccOMmWC(handler, containerSlots);
                  if (signature.equals(this.autoListLastPageSignature)) {
                     if (now - this.autoListPageClickedAt > 2500L) {
                        this.eJjPnUOJG1(handler);
                     }

                     return;
                  }

                  if (nextSlot != -1 && this.autoListPagesClicked < 10 && mc.interactionManager != null) {
                     this.autoListLastPageSignature = signature;
                     this.autoListPagesClicked++;
                     this.autoListPageClickedAt = now;
                     this.autoListRequestedAt = now;
                     mc.interactionManager.clickSlot(handler.syncId, nextSlot, 0, SlotActionType.PICKUP, mc.player);
                     return;
                  }

                  this.eJjPnUOJG1(handler);
               }
            }
         }
      }
   }

   public String xccOMmWC(GenericContainerScreenHandler handler, int containerSlots) {
      StringBuilder sb = new StringBuilder();

      for (int i = 0; i < Math.min(containerSlots, handler.slots.size()); i++) {
         ItemStack stack = ((Slot)handler.slots.get(i)).getStack();
         if (!stack.isEmpty()) {
            sb.append(i).append(':').append(stack.getName().getString()).append(';');
         }
      }

      return sb.toString();
   }

   public boolean aAxrmwX() {
      if (mc.currentScreen == null) {
         return false;
      } else {
         String title = this.MbkxTh(mc.currentScreen.getTitle().getString()).toLowerCase(Locale.ROOT);
         return title.contains("репорт") || title.contains("жалоб") || title.contains("report");
      }
   }

   public String afDZvk(ItemStack stack) {
      String fromName = this.pCfgKkzfyG(stack.getName().getString());
      if (fromName != null) {
         return fromName;
      } else {
         LoreComponent lore = (LoreComponent)stack.get(DataComponentTypes.LORE);
         if (lore == null) {
            return null;
         } else {
            for (Text line : lore.lines()) {
               String name = this.pCfgKkzfyG(line.getString());
               if (name != null) {
                  return name;
               }
            }

            return null;
         }
      }
   }

   public boolean cu9YBk(ItemStack stack) {
      if (this.qWMRqlIS(stack.getName().getString())) {
         return true;
      } else {
         LoreComponent lore = (LoreComponent)stack.get(DataComponentTypes.LORE);
         if (lore == null) {
            return false;
         } else {
            for (Text line : lore.lines()) {
               if (this.qWMRqlIS(line.getString())) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   public boolean qWMRqlIS(String raw) {
      String lower = this.MbkxTh(raw).toLowerCase(Locale.ROOT);
      return lower.contains("впер") || lower.contains("следующ") || lower.contains("next");
   }

   public void eJjPnUOJG1(GenericContainerScreenHandler handler) {
      this.autoListScreen = false;
      if (mc.player != null && mc.player.networkHandler != null) {
         mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(handler.syncId));
      }

      mc.setScreen(null);
   }

   public String pCfgKkzfyG(String raw) {
      String text = this.MbkxTh(raw);
      if (text.isEmpty()) {
         return null;
      } else {
         Matcher title = REPORT_TITLE_PATTERN.matcher(text);
         if (title.find()) {
            return title.group(1);
         } else {
            String lower = text.toLowerCase(Locale.ROOT);
            if (!lower.contains("жалоб") && !lower.contains("репорт") && !lower.contains("report")) {
               return null;
            } else {
               Matcher nick = NICK_PATTERN.matcher(text);

               while (nick.find()) {
                  String value = nick.group();
                  if (!this.bEgttLQ3PK(value)) {
                     return value;
                  }
               }

               return null;
            }
         }
      }
   }

   public void WaHRpfu(String raw) {
      String text = this.MbkxTh(raw);
      if (!text.isEmpty()) {
         String lower = text.toLowerCase(Locale.ROOT);
         if (this.waitingName != null) {
            if (this.DzUirYBZwZI6(lower)) {
               this.VKzowsqm(this.waitingName);
               this.waitingName = null;
               this.nextReportAllowedAt = System.currentTimeMillis() + this.yYWZveRby(lower);
            } else if (this.KUuqudxaIS(lower)) {
               this.lastFailedName = this.waitingName;
               this.waitingName = null;
            } else if (this.VYiyeq(lower)) {
               this.lastFailedName = this.waitingName;
               this.waitingName = null;
            } else if (this.rTXrqGGxr(lower)) {
               this.c8sotY4(this.waitingName);
               this.waitingName = null;
            } else if (this.cRDiYqC(lower)) {
               this.c8sotY4(this.waitingName);
               this.waitingName = null;
               this.nextReportAllowedAt = System.currentTimeMillis() + this.PsApFhR6wd();
            }
         }

         String listName = this.pCfgKkzfyG(text);
         if (listName != null) {
            this.c8sotY4(listName);
         }
      }
   }

   public boolean cRDiYqC(String lower) {
      return lower.contains("жалоба успешно отправлена") || lower.contains("репорт на") && lower.contains("был принят");
   }

   public boolean DzUirYBZwZI6(String lower) {
      return lower.contains("необходимо подождать") || lower.contains("cooldown");
   }

   public boolean rTXrqGGxr(String lower) {
      return lower.contains("уже отправляли") || lower.contains("already");
   }

   public boolean KUuqudxaIS(String lower) {
      return lower.contains("игрок находится в афк") || lower.contains("afk");
   }

   public boolean VYiyeq(String lower) {
      return lower.contains("игрок не найден") || lower.contains("player not found");
   }

   public long yYWZveRby(String lower) {
      Matcher matcher = WAIT_SECONDS_PATTERN.matcher(lower);
      return matcher.find() ? Math.max(1L, Long.parseLong(matcher.group(1))) * 1000L + 500L : 5000L;
   }

   public long PsApFhR6wd() {
      return Math.max(31000L, this.delaySeconds.getValue().longValue() * 1000L);
   }

   public void c8sotY4(String name) {
      String normalized = this.MIs1LHU7QnMk(name);
      if (!normalized.isEmpty() && !this.DYWMkjs(normalized)) {
         this.reportedNames.add(normalized);
         this.listNames.add(normalized);
      }
   }

   public boolean ZLhsbTcHso(Entity entity) {
      return entity instanceof PlayerEntity player && this.JNTuE2st(player.getName().getString());
   }

   public boolean oMZsrUbNvhz(String name) {
      String normalized = this.MIs1LHU7QnMk(name);
      return this.reportedNames.contains(normalized) || this.listNames.contains(normalized);
   }

   public boolean JNTuE2st(String name) {
      String normalized = this.MIs1LHU7QnMk(name);
      return this.oMZsrUbNvhz(normalized)
         || this.queuedNames.contains(normalized)
         || this.waitingName != null && this.MIs1LHU7QnMk(this.waitingName).equals(normalized);
   }

   public int pP7alSB() {
      Set<String> all = new LinkedHashSet<>(this.reportedNames);
      all.addAll(this.listNames);
      all.addAll(this.queuedNames);
      if (this.waitingName != null) {
         all.add(this.MIs1LHU7QnMk(this.waitingName));
      }

      return all.size();
   }

   public String xeIHDtQh() {
      long left = Math.max(0L, this.nextReportAllowedAt - System.currentTimeMillis());
      return left <= 0L ? "Готово" : "Кд: " + (left + 999L) / 1000L + "с";
   }

   public void WoXc8cIBVTL(String command) {
      if (mc.player != null && mc.player.networkHandler != null) {
         mc.player.networkHandler.sendChatCommand(command.startsWith("/") ? command.substring(1) : command);
      }
   }

   public boolean DYWMkjs(String name) {
      return mc.getSession() != null && this.MIs1LHU7QnMk(mc.getSession().getUsername()).equals(this.MIs1LHU7QnMk(name));
   }

   public String MIs1LHU7QnMk(String name) {
      if (name == null) {
         return "";
      } else {
         Matcher matcher = NICK_PATTERN.matcher(this.MbkxTh(name));
         return matcher.find() ? matcher.group().toLowerCase(Locale.ROOT) : "";
      }
   }

   public String MbkxTh(String value) {
      String stripped = Formatting.strip(value == null ? "" : value);
      return stripped == null ? "" : stripped.replace('§', ' ').trim();
   }

   public boolean bEgttLQ3PK(String word) {
      String lower = word.toLowerCase(Locale.ROOT);
      return lower.equals("report")
         || lower.equals("complaint")
         || lower.equals("status")
         || lower.equals("date")
         || lower.equals("reason")
         || lower.equals("minecraft")
         || lower.equals("list")
         || lower.equals("next")
         || lower.equals("page");
   }
}
