package radatiz.arwik.screen.dropdown;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.Color;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2f;
import radatiz.arwik.Client;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.impl.display.ClickGui;
import radatiz.arwik.screen.CrosshairEditor;
import radatiz.arwik.screen.HandsEditor;
import radatiz.arwik.screen.PreviewEditor;
import radatiz.arwik.screen.editor.OverlayEditor;
import radatiz.arwik.screen.editor.OverlayEditors;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.other.Instance;
import radatiz.arwik.utils.render.Draw;
import radatiz.arwik.utils.render.DrawBatcher;
import radatiz.arwik.utils.render.Render2D;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.ScreenBlur;

@Environment(EnvType.CLIENT)
public class DropDownClickGui extends Screen {
   public static DropDownClickGui activeInstance;
   public static final float REF_GUI_SCALE = 2.0F;
   public static final float PW = 148.0F;
   public static final float GAP = 10.0F;
   public static final float HEAD_H = 24.0F;
   public static final float ROW_H = 20.0F;
   public static final float ROW_GAP = 3.0F;
   public static final float PAD = 4.0F;
   public static final float TOP = 26.0F;
   public static final float SUB_PX = 6.0F;
   public static final float SUB_PT = 5.0F;
   public static final float STEP = 5.0F;
   public static final float OPT_H = 14.0F;
   public static final float IW = 124.0F;
   public static final float CFG_HEAD = 92.0F;
   public static final float CFG_ROW = 21.0F;
   public static final int PANEL_BG = -536211687;
   public static final int PANEL_BORDER = 486539263;
   public static final int ROW_OFF = -1374611161;
   public static final int SUB_BG = -1140323307;
   public static final int FIELD = -871294680;
   public static final int FIELD_BORDER = 452984831;
   public static final int TOG_OFF = -14141362;
   public static final int KNOB = -525569;
   public static final int THUMB = 1789181144;
   public static final int LINE = 419430399;
   public static final int WHITE = -1;
   public static final int DIM = -7628112;
   public static final int ACCENT_TXT = -7554817;
   public static final int OK_TXT = -9249628;
   public static final int ERR_TXT = -33652;
   public static final float OPEN_TIME = 0.5F;
   public static final float CLOSE_TIME = 0.2F;
   public static final int CAT_CONFIGS = 5;
   public static final DropDownClickGui.Cat[] CATS = new DropDownClickGui.Cat[]{
      new DropDownClickGui.Cat("Combat", 0, 0),
      new DropDownClickGui.Cat("Movement", 1, 1),
      new DropDownClickGui.Cat("Render", 2, 2),
      new DropDownClickGui.Cat("Player", 3, 3),
      new DropDownClickGui.Cat("Util", 4, 4)
   };
   public static final int EN = 0;
   public static final int HOV = 1;
   public static final int TOG = 2;
   public static final int EXP = 3;
   public static final int DD = 4;
   public static final int SEL = 5;
   public static final int SL = 6;
   public static final int COL = 7;
   public static final int POP = 8;
   public static final Map<Integer, DropDownClickGui.PanelState> STATES = new HashMap<>();
   public static final List<Integer> ORDER = new ArrayList<>();
   public static final Set<String> EXPANDED = new HashSet<>();
   public static boolean loaded;
   public final List<DropDownClickGui.Panel> panels = new ArrayList<>();
   public List<DropDownClickGui.Panel> frameOrder = List.of();
   public final List<DropDownClickGui.Hit> hits = new ArrayList<>();
   public final Map<DropDownClickGui.K, Float> anim = new HashMap<>();
   public Modules.Mod binding;
   public Modules.BindValue bindingSetting;
   public Modules.TextValue editingText;
   public Modules.ColorValue editingColor;
   public String editBuffer = "";
   public String query = "";
   public boolean searchFocus;
   public boolean cfgFocus;
   public boolean dblClick;
   public DropDownClickGui.Panel dragPanel;
   public Modules.Slider dragSlider;
   public float dragSliderX;
   public float dragSliderW;
   public float dragDX;
   public float dragDY;
   public float cx;
   public float cy;
   public Modules.Mod tip;
   public Modules.Mod lastTip;
   public float tipT;
   public float S = 1.0F;
   public float dw;
   public float dh;
   public float mlx;
   public float mly;
   public float curDy;
   public Matrix3x2f m = new Matrix3x2f();
   public DrawContext ctx;
   public long lastNs;
   public long openedAtMs;
   public float dt;
   public float time;
   public float openT;
   public float alpha = 1.0F;
   public float ga = 1.0F;
   public boolean closing;
   public boolean covered;

   public static boolean isTyping() {
      DropDownClickGui inst = activeInstance;
      return inst != null
         && (inst.searchFocus || inst.cfgFocus || inst.editingText != null || inst.editingColor != null || inst.binding != null || inst.bindingSetting != null);
   }

   public DropDownClickGui() {
      super(Text.literal("DropDownClickGui"));
      xdpEWh8z2B9();

      for (DropDownClickGui.Cat c : CATS) {
         this.panels.add(new DropDownClickGui.Panel(c, STATES.computeIfAbsent(c.id(), k -> new DropDownClickGui.PanelState())));
      }

      ConfigsBridge.refresh();
   }

   public void init() {
      super.init();
      activeInstance = this;
      this.openedAtMs = System.currentTimeMillis();
      this.closing = false;
      this.openT = 0.0F;
      this.lastNs = 0L;
      this.dragPanel = null;
      this.dragSlider = null;
      this.binding = null;
      this.bindingSetting = null;
      this.editingText = null;
      this.editingColor = null;
      ConfigsBridge.refresh();
   }

   public boolean shouldPause() {
      return false;
   }

   public void openHandsEditor() {
      HandsEditor.getInstance().open();
   }

   public void openPreviewEditor(Module target) {
      PreviewEditor.getInstance().open(target);
   }

   public void openCrosshairEditor() {
      CrosshairEditor.getInstance().open();
   }

   public static Path hCKr1uyA() {
      return Client.get().configManager().getConfigDir().resolve("theme");
   }

   public static Path NnTjec2k() {
      return hCKr1uyA().resolve("dropdown_v2.dat");
   }

   public static void xdpEWh8z2B9() {
      if (!loaded) {
         loaded = true;

         try {
            Path file = NnTjec2k();
            if (Files.exists(file)) {
               try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                  JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                  if (root.has("panels")) {
                     JsonObject ps = root.getAsJsonObject("panels");

                     for (String key : ps.keySet()) {
                        JsonObject o = ps.getAsJsonObject(key);
                        DropDownClickGui.PanelState st = new DropDownClickGui.PanelState();
                        st.x = o.get("x").getAsFloat();
                        st.y = o.get("y").getAsFloat();
                        st.collapsed = o.has("collapsed") && o.get("collapsed").getAsBoolean();
                        st.placed = true;
                        STATES.put(Integer.parseInt(key), st);
                     }
                  }

                  if (root.has("order")) {
                     for (JsonElement e : root.getAsJsonArray("order")) {
                        ORDER.add(e.getAsInt());
                     }
                  }

                  if (root.has("expanded")) {
                     for (JsonElement e : root.getAsJsonArray("expanded")) {
                        EXPANDED.add(e.getAsString());
                     }
                  }
               }
            }
         } catch (Exception var10) {
            STATES.clear();
            ORDER.clear();
            EXPANDED.clear();
         }

         for (DropDownClickGui.Cat c : CATS) {
            if (!ORDER.contains(c.id())) {
               ORDER.add(c.id());
            }
         }
      }
   }

   public static void TzykKkixTXKT() {
      try {
         JsonObject root = new JsonObject();
         JsonObject ps = new JsonObject();

         for (Entry<Integer, DropDownClickGui.PanelState> e : STATES.entrySet()) {
            DropDownClickGui.PanelState st = e.getValue();
            if (st.placed) {
               JsonObject o = new JsonObject();
               o.addProperty("x", st.x);
               o.addProperty("y", st.y);
               o.addProperty("collapsed", st.collapsed);
               ps.add(String.valueOf(e.getKey()), o);
            }
         }

         root.add("panels", ps);
         JsonArray order = new JsonArray();

         for (int id : ORDER) {
            order.add(id);
         }

         root.add("order", order);
         JsonArray expanded = new JsonArray();

         for (String name : EXPANDED) {
            expanded.add(name);
         }

         root.add("expanded", expanded);
         Files.createDirectories(hCKr1uyA());

         try (Writer writer = Files.newBufferedWriter(NnTjec2k(), StandardCharsets.UTF_8)) {
            writer.write(root.toString());
         }
      } catch (Exception var9) {
      }
   }

   public static float wkxyVur(float v) {
      return Math.max(0.0F, Math.min(1.0F, v));
   }

   public static float GHOuvmh(float t) {
      float i = 1.0F - t;
      return 1.0F - i * i * i;
   }

   public static int NeQhjmqjYo(int a, int b, float t) {
      return ColorUtil.interpolateColor2(a, b, t);
   }

   public static float NXHOiTpDZ8A(float center, float size) {
      return center - size * 0.58F;
   }

   public float oCysAHg3UY(float cur, float target, float speed) {
      float v = cur + (target - cur) * (1.0F - (float)Math.exp(-speed * this.dt));
      return Math.abs(target - v) < 8.0E-4F ? target : v;
   }

   public float xyIEAY2ac(Object o, int kind, float target, float speed) {
      DropDownClickGui.K k = new DropDownClickGui.K(o, kind);
      Float cur = this.anim.get(k);
      float v = this.oCysAHg3UY(cur == null ? target : cur, target, speed);
      this.anim.put(k, v);
      return v;
   }

   public float ALFMQr(Object o, int kind, float def) {
      Float v = this.anim.get(new DropDownClickGui.K(o, kind));
      return v == null ? def : v;
   }

   public int uopBBh8REo(int c) {
      int a = Math.round((c >>> 24 & 0xFF) * this.alpha);
      return a << 24 | c & 16777215;
   }

   public void vgGzaFRWyI7(float x, float y, float w, float h, float r, int c) {
      SdfRect.fill(this.m, x, y, w, h, r, this.uopBBh8REo(c));
   }

   public void DWNC9qBIeWu(float x, float y, float w, float h, float r, float t, int c) {
      SdfRect.border(this.m, x, y, w, h, r, t, this.uopBBh8REo(c));
   }

   public void OBYn69B(float x, float y, float w, float h, float r) {
      SdfRect.flow(this.m, x, y, w, h, r, this.alpha);
   }

   public void CevQUeceofF(float x, float y, float w, float h, float r, float a) {
      if (a > 0.003F) {
         SdfRect.flow(this.m, x, y, w, h, r, this.alpha * a);
      }
   }

   public void QrlcDZ(float x, float y, float w, float h, float r, float spread, int a) {
      if (Theme.glow) {
         SdfRect.flowGlow(this.m, x, y, w, h, r, spread, Math.round(a * this.alpha));
      }
   }

   public void yaOGsNm9yQ(float x, float y, float w, float h, float r, float spread, int a, float k) {
      int v = Math.round(a * this.alpha * k);
      if (v > 0 && Theme.glow) {
         SdfRect.flowGlow(this.m, x, y, w, h, r, spread, v);
      }
   }

   public void ForuzS8PUb2(float x, float y, float w, float h, int tl, int tr, int br, int bl) {
      SdfRect.gradient(this.m, x, y, w, h, 0.0F, this.uopBBh8REo(tl), this.uopBBh8REo(tr), this.uopBBh8REo(br), this.uopBBh8REo(bl));
   }

   public float t7C3MgKO(String s, float x, float y, float size, int c) {
      return Txt.bold(this.m, s, x, y, size, this.uopBBh8REo(c));
   }

   public float OyIq7hm(String s, float x, float y, float size, int c) {
      return Txt.reg(this.m, s, x, y, size, this.uopBBh8REo(c));
   }

   public void QVIb4IMY83(int cp, float x, float y, float size, int c) {
      String img = Img.forIcon(cp);
      if (img == null || !Img.draw(this.m, img, x, y, size, size, this.uopBBh8REo(c))) {
         Txt.icon(this.m, cp, x, y, size, this.uopBBh8REo(c));
      }
   }

   public void jQKd9VWgGo(float cxp, float cyp, float turn, int c) {
      Matrix3x2f saved = this.m;
      this.m = new Matrix3x2f(saved).translate(cxp, cyp).rotate((float) Math.PI * turn).translate(-cxp, -cyp);
      this.QVIb4IMY83(9, cxp - 3.25F, cyp - 3.25F, 6.5F, c);
      this.m = saved;
   }

   public static List<String> MNmEPZDXu5tC(String s, float size, float maxW) {
      List<String> lines = new ArrayList<>();
      StringBuilder cur = new StringBuilder();

      for (String word : s.split(" ")) {
         String t = cur.length() == 0 ? word : cur + " " + word;
         if (Txt.wBold(t, size) > maxW && cur.length() > 0) {
            lines.add(cur.toString());
            cur = new StringBuilder(word);
         } else {
            cur = new StringBuilder(t);
         }
      }

      if (cur.length() > 0) {
         lines.add(cur.toString());
      }

      return lines;
   }

   public static String E87MiN(String s, float size, float maxW) {
      if (Txt.wBold(s, size) <= maxW) {
         return s;
      } else {
         String r = s;

         while (r.length() > 1 && Txt.wBold(r + "..", size) > maxW) {
            r = r.substring(0, r.length() - 1);
         }

         return r + "..";
      }
   }

   public static String pYl85qRjp(String value, float maxWidth, float size) {
      String result = value == null ? "" : value;

      while (!result.isEmpty() && Txt.wBold(result, size) > maxWidth) {
         result = result.substring(1);
      }

      return result;
   }

   public void SGAExmui4gte(float x, float y, float w, float h, Runnable l, Runnable r, Runnable mid) {
      if (!this.closing && w > 0.0F && h > 0.0F) {
         this.hits.add(new DropDownClickGui.Hit(x, y + this.curDy, w, h, l, r, mid));
      }
   }

   public void EeUEAQ(float x, float y, float w, float h, Runnable l, Runnable r) {
      this.SGAExmui4gte(x, y, w, h, l, r, null);
   }

   public void dYlrsEO4HpL(float x, float y, float w, float h, float ct, float cb, Runnable l, Runnable r) {
      float y0 = Math.max(y, ct);
      float y1 = Math.min(y + h, cb);
      if (y1 > y0) {
         this.EeUEAQ(x, y0, w, y1 - y0, l, r);
      }
   }

   public boolean DX94yF(float x, float y, float w, float h) {
      float ly = this.mly - this.curDy;
      return !this.covered && !this.closing && this.mlx >= x && this.mlx < x + w && ly >= y && ly < y + h;
   }

   public boolean sZAR6oZK(float x, float y, float w, float h, float ct, float cb) {
      float y0 = Math.max(y, ct);
      float y1 = Math.min(y + h, cb);
      return y1 > y0 && this.DX94yF(x, y0, w, y1 - y0);
   }

   public void bFXMJygQ(float x1, float y1, float x2, float y2) {
      int l = (int)Math.floor(x1 * this.S);
      int tp = (int)Math.floor((y1 + this.curDy) * this.S);
      int r = (int)Math.ceil(x2 * this.S);
      int bt = (int)Math.ceil((y2 + this.curDy) * this.S);
      Gfx.setScissor(new ScreenRect(l, tp, Math.max(0, r - l), Math.max(0, bt - tp)));
   }

   public void UAXjJs5() {
      Gfx.setScissor(null);
   }

   public List<Modules.Mod> v6IG5WV4Her(DropDownClickGui.Cat cat) {
      List<Modules.Mod> out = new ArrayList<>();
      String q = this.query.toLowerCase(Locale.ROOT);

      for (Modules.Mod mod : Modules.ALL) {
         if (mod.category == cat.id() && (q.isEmpty() || mod.name.toLowerCase(Locale.ROOT).contains(q))) {
            out.add(mod);
         }
      }

      return out;
   }

   public static void L7kTvhPQnh(List<Modules.Setting> in, int depth, List<DropDownClickGui.Row> out) {
      for (Modules.Setting s : in) {
         if (s.isVisible()) {
            out.add(new DropDownClickGui.Row(s, depth));
            if (s instanceof Modules.Group g && g.open) {
               L7kTvhPQnh(g.children, depth + 1, out);
            }
         }
      }
   }

   public static List<DropDownClickGui.Row> ErRtbr4INY(Modules.Mod mod) {
      List<DropDownClickGui.Row> out = new ArrayList<>();
      L7kTvhPQnh(mod.settings, 0, out);
      return out;
   }

   public static boolean kcILAp(Modules.Mod mod) {
      return mod.hasSettings() && EXPANDED.contains(mod.name);
   }

   public void YEPi0imeLGc(Modules.Mod mod) {
      if (mod.hasSettings()) {
         if (!EXPANDED.remove(mod.name)) {
            EXPANDED.add(mod.name);
         }

         TzykKkixTXKT();
      }
   }

   public float AYToQdH(String name, float iw) {
      int lines = MNmEPZDXu5tC(name, 8.0F, iw).size();
      return Math.max(12.0F, lines * 9.5F + 2.5F);
   }

   public float VbEMchG(Modules.Slider sl, float iw) {
      float valW = Txt.wBold(sl.text(), 8.0F);
      float maxW = Math.max(24.0F, iw - valW - 6.0F);
      int lines = MNmEPZDXu5tC(sl.name, 8.0F, maxW).size();
      return Math.max(12.0F, lines * 9.5F + 2.5F);
   }

   public float cqqHtr(DropDownClickGui.Row r, float iw) {
      Modules.Setting s = r.s();
      if (s instanceof Modules.Section || s instanceof Modules.Group) {
         return 17.0F;
      } else if (s instanceof Modules.Button) {
         return 20.0F;
      } else if (s instanceof Modules.Bool b) {
         return Math.max(18.0F, 8.0F + MNmEPZDXu5tC(b.name, 8.5F, iw - 30.0F).size() * 10.0F);
      } else if (s instanceof Modules.Slider sl) {
         return this.VbEMchG(sl, iw) + 14.0F;
      } else if (s instanceof Modules.Mode md) {
         float dd = this.ALFMQr(md, 4, md.open ? 1.0F : 0.0F);
         return this.AYToQdH(md.name, iw) + 17.0F + dd * (md.modes.length * 14.0F + 4.0F);
      } else {
         return this.AYToQdH(s.name, iw) + 17.0F;
      }
   }

   public float EkZTq8zQ9H(Modules.Mod mod) {
      float h = 10.0F;

      for (DropDownClickGui.Row r : ErRtbr4INY(mod)) {
         h += this.cqqHtr(r, 124.0F - r.depth() * 5.0F);
      }

      return h;
   }

   public float juBsZJ(Modules.Mod mod) {
      boolean open = kcILAp(mod);
      float ex = this.ALFMQr(mod, 3, open ? 1.0F : 0.0F);
      return ex < 0.003F && !open ? 0.0F : this.EkZTq8zQ9H(mod) * ex;
   }

   public float rMiS5MBZkm(Modules.Mod mod) {
      float sv = this.juBsZJ(mod);
      return 23.0F + (sv > 0.5F ? sv + 3.0F : 0.0F);
   }

   public float PwNATKQPWoAY(DropDownClickGui.Panel p) {
      if (p.cat.id() == 5) {
         int n = ConfigsBridge.list().size();
         return 92.0F + (n == 0 ? 16.0F : n * 21.0F);
      } else {
         float h = 0.0F;

         for (Modules.Mod mod : p.mods) {
            h += this.rMiS5MBZkm(mod);
         }

         return h;
      }
   }

   public void nfYaMfmmG8gh(List<DropDownClickGui.Panel> vis) {
      for (DropDownClickGui.Panel p : vis) {
         for (Modules.Mod mod : p.mods) {
            boolean open = kcILAp(mod);
            float ex = this.xyIEAY2ac(mod, 3, open ? 1.0F : 0.0F, 12.0F);
            if (ex > 0.003F || open) {
               for (Modules.Setting s : mod.flat()) {
                  if (s instanceof Modules.Mode md) {
                     this.xyIEAY2ac(md, 4, md.open ? 1.0F : 0.0F, 13.0F);
                  }
               }
            }
         }
      }
   }

   public void MidZ1yQg(DropDownClickGui.Panel p) {
      ORDER.remove(Integer.valueOf(p.cat.id()));
      ORDER.add(p.cat.id());
   }

   public void phFWzRt(DropDownClickGui.Panel p) {
      p.st.collapsed = !p.st.collapsed;
      TzykKkixTXKT();
   }

   public List<DropDownClickGui.Panel> LmdOCqmsP(List<DropDownClickGui.Panel> vis) {
      List<DropDownClickGui.Panel> out = new ArrayList<>(vis);
      out.sort(Comparator.comparingInt(pp -> ORDER.indexOf(pp.cat.id())));
      return out;
   }

   public void PRVK4fxYenPA(List<DropDownClickGui.Panel> ordered, int idx) {
      this.covered = false;

      for (int j = idx + 1; j < ordered.size(); j++) {
         DropDownClickGui.Panel q = ordered.get(j);
         if (this.mlx >= q.st.x && this.mlx < q.st.x + 148.0F && this.mly >= q.st.y && this.mly < q.st.y + q.h) {
            this.covered = true;
            return;
         }
      }
   }

   public void close() {
      TzykKkixTXKT();
      this.closing = true;
      this.dragPanel = null;
      this.dragSlider = null;
   }

   public void removed() {
      OverlayEditors.closeAll();
      TzykKkixTXKT();
      if (activeInstance == this) {
         activeInstance = null;
      }

      super.removed();
   }

   public boolean shouldCloseOnEsc() {
      OverlayEditor editor = OverlayEditors.active();
      if (editor != null) {
         editor.saveAndExit();
         return false;
      } else {
         if (!this.closing) {
            this.close();
         }

         return false;
      }
   }

   public void tick() {
      super.tick();
      if (this.closing && this.openT <= 0.0F) {
         super.close();
      }
   }

   public float w1lIq9() {
      if (this.client != null && this.client.getWindow() != null) {
         float cur = this.client.getWindow().getScaleFactor();
         return cur <= 0.0F ? 1.0F : 2.0F / cur;
      } else {
         return 1.0F;
      }
   }

   public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      this.ctx = context;
   }

   public void renderOverlay(DrawContext c, RenderTickCounter tickCounter) {
      if (this.client != null && this.client.getWindow() != null) {
         float scaleFix = this.w1lIq9();
         OverlayEditor editor = OverlayEditors.active();
         if (editor != null) {
            Render2D.beginOverlay();
            int ew = (int)(this.client.getWindow().getScaledWidth() / scaleFix);
            int eh = (int)(this.client.getWindow().getScaledHeight() / scaleFix);
            float emx = (float)(this.client.mouse.getScaledX(this.client.getWindow()) / scaleFix);
            float emy = (float)(this.client.mouse.getScaledY(this.client.getWindow()) / scaleFix);
            editor.render(ew, eh, emx, emy, 1.0F);
            Render2D.endOverlay();
         } else {
            int mx = (int)this.client.mouse.getScaledX(this.client.getWindow());
            int my = (int)this.client.mouse.getScaledY(this.client.getWindow());
            this.ctx = c;
            Modules.refreshFromTarget();
            ClickGui cg = Instance.get(ClickGui.class);
            Theme.glow = cg == null || cg.effect.getValue("Свечение");
            Theme.blur = cg == null || cg.effect.getValue("Размывать фон");
            boolean dimBg = cg == null || cg.effect.getValue("Затемнять фон");
            Gfx.ctx = c;
            Gfx.setScissor(null);
            MsdfText.msdfMode = Modules.useMsdf();
            MsdfText.baseWeight = Modules.weight();
            this.hits.clear();
            this.tip = null;
            long now = System.nanoTime();
            this.dt = this.lastNs == 0L ? 0.016F : Math.min(0.05F, (float)(now - this.lastNs) / 1.0E9F);
            this.lastNs = now;
            this.time = this.time + this.dt;
            this.openT = wkxyVur(this.openT + (this.closing ? -this.dt / 0.2F : this.dt / 0.5F));
            this.ga = wkxyVur(this.openT * 2.5F);
            if (!(this.ga <= 0.003F)) {
               Render2D.beginOverlay();
               DrawBatcher.setEnabled(false);
               int fixedW = (int)(this.client.getWindow().getScaledWidth() / scaleFix);
               int fixedH = (int)(this.client.getWindow().getScaledHeight() / scaleFix);
               ScreenBlur.capture(1);
               if (Theme.blur) {
                  RenderUtil.Blur.blur(0.0F, 0.0F, fixedW, fixedH, this.ga, 0.0F, ColorUtil.getColor(0, 0));
               }

               if (dimBg) {
                  Draw.rect(0.0F, 0.0F, fixedW, fixedH, (int)(114.0F * this.ga) << 24);
               } else {
                  Draw.rect(0.0F, 0.0F, fixedW, fixedH, (int)(60.0F * this.ga) << 24);
               }

               if (Theme.glow) {
                  int glowColor = ColorUtil.replAlpha(ColorUtil.client(), this.ga * 0.52F);
                  RenderUtil.Images.texture(
                     Identifier.of("client", "textures/effects/circles_effect.png"), 0.0F, 30.0F - 30.0F * this.ga, fixedW, fixedH, glowColor
                  );
                  RenderUtil.Images.texture(Identifier.of("client", "textures/effects/top_glow.png"), 0.0F, -30.0F + 30.0F * this.ga, fixedW, fixedH, glowColor);
               }

               List<DropDownClickGui.Panel> vis = new ArrayList<>();

               for (DropDownClickGui.Panel p : this.panels) {
                  boolean configs = p.cat.id() == 5;
                  p.mods = configs ? List.of() : this.v6IG5WV4Her(p.cat);
                  p.visible = configs ? this.query.isEmpty() : !p.mods.isEmpty();
                  if (p.visible) {
                     vis.add(p);
                  }
               }

               int n = vis.size();
               float totalW = n * 148.0F + Math.max(0, n - 1) * 10.0F;
               float guiScale = this.client.getWindow().getScaleFactor();
               float userSize = cg != null ? cg.size.getValue() : 1.0F;
               this.S = Math.max(0.3F, Math.min(2.0F * userSize / guiScale, (this.width - 16.0F) / Math.max(totalW, 148.0F)));
               this.dw = this.width / this.S;
               this.dh = this.height / this.S;
               this.mlx = mx / this.S;
               this.mly = my / this.S;
               float startX = Math.max(8.0F, (this.dw - totalW) / 2.0F);
               int idx = 0;

               for (DropDownClickGui.Panel px : vis) {
                  DropDownClickGui.PanelState st = px.st;
                  if (!st.placed) {
                     st.x = startX + idx * 158.0F;
                     st.y = 26.0F;
                     st.placed = true;
                  }

                  idx++;
                  st.x = Math.max(6.0F, Math.min(st.x, Math.max(6.0F, this.dw - 148.0F - 6.0F)));
                  st.y = Math.max(6.0F, Math.min(st.y, Math.max(6.0F, this.dh - 24.0F - 20.0F)));
               }

               this.nfYaMfmmG8gh(vis);

               for (DropDownClickGui.Panel px : vis) {
                  px.contentH = this.PwNATKQPWoAY(px);
                  float bodyMax = Math.max(48.0F, this.dh - px.st.y - 24.0F - 22.0F);
                  px.bodyH = Math.min(px.contentH + 8.0F, bodyMax);
                  px.col = this.xyIEAY2ac(px, 7, px.st.collapsed ? 0.0F : 1.0F, 12.0F);
                  px.h = 24.0F + px.bodyH * px.col;
                  px.maxScroll = Math.max(0.0F, px.contentH + 8.0F - px.bodyH);
                  px.scrollT = Math.max(0.0F, Math.min(px.maxScroll, px.scrollT));
                  px.scroll = Math.max(0.0F, Math.min(px.maxScroll, this.oCysAHg3UY(px.scroll, px.scrollT, 18.0F)));
               }

               Matrix3x2f base = new Matrix3x2f().scale(this.S, this.S);
               this.m = base;
               this.alpha = this.ga;
               this.curDy = 0.0F;
               this.covered = false;
               List<DropDownClickGui.Panel> ordered = this.LmdOCqmsP(vis);
               this.frameOrder = ordered;

               for (int zi = 0; zi < ordered.size(); zi++) {
                  DropDownClickGui.Panel px = ordered.get(zi);
                  int ai = vis.indexOf(px);
                  float pt = wkxyVur((this.openT - ai * 0.035F) / 0.6F);
                  this.alpha = this.ga * wkxyVur(pt * 2.2F);
                  this.curDy = this.closing ? (1.0F - this.openT) * 8.0F : (1.0F - GHOuvmh(pt)) * 18.0F;
                  this.m = new Matrix3x2f(base).translate(0.0F, this.curDy);
                  this.PRVK4fxYenPA(ordered, zi);
                  this.Vau7tuW(px);
               }

               this.m = base;
               this.alpha = this.ga;
               this.curDy = 0.0F;
               this.covered = false;
               this.vTjQYF();
               this.kBRp7rpCXey();
               this.UAXjJs5();
               Render2D.endOverlay();
            }
         }
      }
   }

   public void vTjQYF() {
      String s = "ЛКМ — вкл/выкл   ·   ПКМ — настройки   ·   СКМ — бинд   ·   Right Shift — закрыть";
      float size = 7.0F;
      float w = Txt.wBold(s, size);
      if (!(w > this.dw - 16.0F)) {
         this.t7C3MgKO(s, (this.dw - w) / 2.0F, this.dh - 14.0F, size, -1716995376);
      }
   }

   public void Vau7tuW(DropDownClickGui.Panel p) {
      DropDownClickGui.PanelState st = p.st;
      float x = st.x;
      float y = st.y;
      float h = p.h;
      this.EeUEAQ(x, y, 148.0F, h, () -> this.MidZ1yQg(p), () -> this.MidZ1yQg(p));
      this.QrlcDZ(x, y, 148.0F, h, 10.0F, 10.0F, 46);
      this.vgGzaFRWyI7(x, y, 148.0F, h, 10.0F, -536211687);
      this.DWNC9qBIeWu(x, y, 148.0F, h, 10.0F, 0.75F, 486539263);
      this.OBYn69B(x, y, 148.0F, 24.0F, 9.0F);
      this.QVIb4IMY83(p.cat.icon(), x + 8.0F, y + 6.0F, 12.0F, -1);
      float tw = Txt.wBold(p.cat.label(), 11.0F);
      this.t7C3MgKO(p.cat.label(), x + (148.0F - tw) / 2.0F, NXHOiTpDZ8A(y + 12.0F, 11.0F), 11.0F, -1);
      this.jQKd9VWgGo(x + 148.0F - 13.0F, y + 12.0F, p.col, -1);
      this.EeUEAQ(x, y, 124.0F, 24.0F, () -> {
         this.MidZ1yQg(p);
         this.dragPanel = p;
         this.dragDX = this.cx - st.x;
         this.dragDY = this.cy - st.y;
      }, () -> this.phFWzRt(p));
      this.EeUEAQ(x + 148.0F - 24.0F, y, 24.0F, 24.0F, () -> this.phFWzRt(p), () -> this.phFWzRt(p));
      float vt = y + 24.0F;
      float vb = y + h - 1.0F;
      if (!(vb - vt <= 3.0F) && !(p.col <= 0.02F)) {
         this.bFXMJygQ(x + 1.0F, vt, x + 148.0F - 1.0F, vb);
         float yy = vt + 4.0F - p.scroll;
         if (p.cat.id() == 5) {
            this.tCePdntZViLD(x, yy, vt, vb);
         } else {
            for (Modules.Mod mod : p.mods) {
               yy = this.SOfR6u(mod, x, yy, vt, vb);
            }
         }

         this.UAXjJs5();
         int clear = 659225;
         if (p.scroll > 0.5F) {
            this.ForuzS8PUb2(x + 1.0F, vt, 146.0F, 12.0F, -536211687, -536211687, clear, clear);
         }

         if (p.scroll < p.maxScroll - 0.5F) {
            this.ForuzS8PUb2(x + 1.0F, vb - 12.0F, 146.0F, 12.0F, clear, clear, -536211687, -536211687);
         }

         if (p.maxScroll > 0.0F) {
            float trT = vt + 5.0F;
            float trH = vb - vt - 10.0F;
            float ch = p.contentH + 8.0F;
            float th = Math.max(20.0F, trH * (vb - vt) / ch);
            float thY = trT + (trH - th) * (p.scroll / p.maxScroll);
            this.vgGzaFRWyI7(x + 148.0F - 4.5F, trT, 2.0F, trH, 1.0F, 385875967);
            this.vgGzaFRWyI7(x + 148.0F - 4.5F, thY, 2.0F, th, 1.0F, 1789181144);
         }
      }
   }

   public float SOfR6u(Modules.Mod mod, float px, float y, float vt, float vb) {
      float x = px + 4.0F;
      float w = 140.0F;
      float en = this.xyIEAY2ac(mod, 0, mod.enabled ? 1.0F : 0.0F, 11.0F);
      float ex = this.ALFMQr(mod, 3, 0.0F);
      float sv = this.juBsZJ(mod);
      if (y + 20.0F >= vt && y <= vb) {
         float vy = Math.max(y, vt);
         float vh = Math.min(y + 20.0F, vb) - vy;
         boolean hovered = vh > 0.0F && this.DX94yF(x, vy, w, vh);
         if (hovered) {
            this.tip = mod;
         }

         float hv = this.xyIEAY2ac(mod, 1, hovered ? 1.0F : 0.0F, 16.0F);
         float pop = this.xyIEAY2ac(mod, 8, 0.0F, 9.0F);
         Matrix3x2f saved = this.m;
         float ccx = x + w / 2.0F;
         float ccy = y + 10.0F;
         float sc = 1.0F - 0.04F * pop;
         if (pop > 0.002F) {
            this.m = new Matrix3x2f(saved).translate(ccx, ccy).scale(sc, sc).translate(-ccx, -ccy);
         }

         this.yaOGsNm9yQ(x, y, w, 20.0F, 6.5F, 7.0F, 78, en);
         this.vgGzaFRWyI7(x, y, w, 20.0F, 6.5F, -1374611161);
         this.CevQUeceofF(x, y, w, 20.0F, 6.5F, en * 0.92F);
         if (hv > 0.01F) {
            this.vgGzaFRWyI7(x, y, w, 20.0F, 6.5F, (int)(22.0F * hv) << 24 | 16777215);
         }

         int titleCol = NeQhjmqjYo(-3878428, -1, Math.max(en, hv * 0.8F));
         float right = x + w - 6.0F;
         if (mod.hasSettings()) {
            this.jQKd9VWgGo(x + w - 11.0F, y + 10.0F, ex, NeQhjmqjYo(-7628112, -1, Math.max(en, hv)));
            right -= 13.0F;
         }

         if (this.binding == mod || mod.hasBind()) {
            String bt = this.binding == mod ? "[...]" : "[" + mod.keyDisplay() + "]";
            float bw = Txt.wBold(bt, 7.5F);
            this.t7C3MgKO(bt, right - bw, NXHOiTpDZ8A(y + 10.0F, 7.5F), 7.5F, this.binding == mod ? -7554817 : -1142821121);
            right -= bw + 5.0F;
         }

         this.t7C3MgKO(E87MiN(mod.name, 9.5F, right - (x + 8.0F)), x + 8.0F, NXHOiTpDZ8A(y + 10.0F, 9.5F), 9.5F, titleCol);
         this.m = saved;
         if (vh > 0.0F) {
            this.SGAExmui4gte(x, vy, w, vh, () -> {
               mod.setEnabled(!mod.enabled);
               this.anim.put(new DropDownClickGui.K(mod, 8), 1.0F);
            }, mod.hasSettings() ? () -> this.YEPi0imeLGc(mod) : null, () -> this.binding = mod);
            if (mod.hasSettings()) {
               this.SGAExmui4gte(x + w - 20.0F, vy, 20.0F, vh, () -> this.YEPi0imeLGc(mod), () -> this.YEPi0imeLGc(mod), null);
            }
         }
      }

      float next = y + 20.0F + 3.0F;
      if (sv > 0.5F) {
         this.Uw8Scl(mod, px, next, sv, vt, vb);
         next += sv + 3.0F;
      }

      return next;
   }

   public void Uw8Scl(Modules.Mod mod, float px, float sy, float sv, float vt, float vb) {
      float x = px + 4.0F;
      float w = 140.0F;
      float top = Math.max(sy, vt);
      float bot = Math.min(sy + sv, vb);
      if (!(bot - top <= 0.5F)) {
         this.vgGzaFRWyI7(x + 2.0F, sy, w - 4.0F, sv, 6.5F, -1140323307);
         this.CevQUeceofF(x + 2.0F, sy + 5.0F, 1.8F, Math.max(0.0F, sv - 10.0F), 1.0F, 0.85F);
         this.bFXMJygQ(px + 1.0F, top, px + 148.0F - 1.0F, bot);
         float ix0 = x + 2.0F + 6.0F;
         float ry = sy + 5.0F;

         for (DropDownClickGui.Row r : ErRtbr4INY(mod)) {
            float iw = 124.0F - r.depth() * 5.0F;
            float rh = this.cqqHtr(r, iw);
            if (ry + rh >= top && ry <= bot) {
               this.Sqp1CmJ(mod, r.s(), ix0 + r.depth() * 5.0F, ry, iw, rh, top, bot);
            }

            ry += rh;
         }

         this.bFXMJygQ(px + 1.0F, vt, px + 148.0F - 1.0F, vb);
      }
   }

   public void Sqp1CmJ(Modules.Mod owner, Modules.Setting s, float x, float ry, float iw, float rh, float ct, float cb) {
      if (s instanceof Modules.Section sec) {
         this.dfBtfolW(sec, x, ry, iw, rh);
      } else if (s instanceof Modules.Group g) {
         this.UgKsGOJ4OD(g, x, ry, iw, rh, ct, cb);
      } else if (s instanceof Modules.Button b) {
         this.qGe2HRIA5Ax(b, x, ry, iw, ct, cb);
      } else if (s instanceof Modules.Bool b) {
         this.cQN6MkoeZLt(b, x, ry, iw, rh, ct, cb);
      } else if (s instanceof Modules.Slider sl) {
         this.mevRTpT(sl, x, ry, iw, ct, cb);
      } else if (s instanceof Modules.Mode md) {
         this.djUYPQ8SyvBe(owner, md, x, ry, iw, ct, cb);
      } else if (s instanceof Modules.TextValue tv) {
         this.EFYByo8XRg7G(tv, x, ry, iw, ct, cb);
      } else if (s instanceof Modules.ColorValue cv) {
         this.IqDn3IVa(cv, x, ry, iw, ct, cb);
      } else if (s instanceof Modules.BindValue bv) {
         this.QowOqUB2(bv, x, ry, iw, ct, cb);
      }
   }

   public float hO61Le95n(String name, float x, float ry, float iw, int color) {
      List<String> lines = MNmEPZDXu5tC(name, 8.0F, iw);

      for (int i = 0; i < lines.size(); i++) {
         this.t7C3MgKO(E87MiN(lines.get(i), 8.0F, iw), x, NXHOiTpDZ8A(ry + 6.0F + i * 9.5F, 8.0F), 8.0F, color);
      }

      return Math.max(12.0F, lines.size() * 9.5F + 2.5F);
   }

   public void dfBtfolW(Modules.Section sec, float x, float ry, float iw, float rh) {
      float c0 = ry + rh / 2.0F;
      String title = E87MiN(sec.name, 8.5F, Math.max(16.0F, iw - 10.0F));
      float w = Txt.wBold(title, 8.5F);
      this.t7C3MgKO(title, x, NXHOiTpDZ8A(c0, 8.5F), 8.5F, -7554817);
      this.vgGzaFRWyI7(x + w + 6.0F, c0, Math.max(0.0F, iw - w - 6.0F), 1.0F, 0.0F, 419430399);
   }

   public void UgKsGOJ4OD(Modules.Group g, float x, float ry, float iw, float rh, float ct, float cb) {
      String rawLabel = g instanceof Modules.Multi mu ? g.name + " (" + mu.selectedCount() + ")" : g.name;
      String label = E87MiN(rawLabel, 8.5F, Math.max(16.0F, iw - 18.0F));
      float c0 = ry + rh / 2.0F;
      float lw = Txt.wBold(label, 8.5F);
      float hv = this.xyIEAY2ac(g, 1, this.sZAR6oZK(x - 2.0F, ry, iw + 4.0F, rh, ct, cb) ? 1.0F : 0.0F, 16.0F);
      this.t7C3MgKO(label, x, NXHOiTpDZ8A(c0, 8.5F), 8.5F, NeQhjmqjYo(-7554817, -1, hv * 0.5F));
      this.vgGzaFRWyI7(x + lw + 6.0F, c0, Math.max(0.0F, iw - lw - 6.0F - 12.0F), 1.0F, 0.0F, 419430399);
      this.jQKd9VWgGo(x + iw - 4.0F, c0, this.xyIEAY2ac(g, 2, g.open ? 1.0F : 0.0F, 14.0F), -1);
      this.dYlrsEO4HpL(x - 2.0F, ry, iw + 4.0F, rh, ct, cb, () -> g.open = !g.open, null);
   }

   public void qGe2HRIA5Ax(Modules.Button b, float x, float ry, float iw, float ct, float cb) {
      float bh = 15.0F;
      float by = ry + 2.5F;
      float hv = this.xyIEAY2ac(b, 1, this.sZAR6oZK(x, by, iw, bh, ct, cb) ? 1.0F : 0.0F, 16.0F);
      float pr = this.xyIEAY2ac(b, 8, 0.0F, 10.0F);
      this.vgGzaFRWyI7(x, by, iw, bh, 6.0F, -871294680);
      this.CevQUeceofF(x, by, iw, bh, 6.0F, 0.4F + 0.4F * hv + 0.2F * pr);
      if (hv > 0.01F) {
         this.vgGzaFRWyI7(x, by, iw, bh, 6.0F, (int)(20.0F * hv) << 24 | 16777215);
      }

      String title = E87MiN(b.name, 8.5F, Math.max(16.0F, iw - 10.0F));
      float tw = Txt.wBold(title, 8.5F);
      this.t7C3MgKO(title, x + (iw - tw) / 2.0F, NXHOiTpDZ8A(by + bh / 2.0F, 8.5F), 8.5F, -1);
      this.dYlrsEO4HpL(x, by, iw, bh, ct, cb, () -> {
         b.press();
         this.anim.put(new DropDownClickGui.K(b, 8), 1.0F);
      }, null);
   }

   public void cQN6MkoeZLt(Modules.Bool b, float x, float ry, float iw, float rh, float ct, float cb) {
      float maxW = Math.max(20.0F, iw - 30.0F);
      List<String> lines = MNmEPZDXu5tC(b.name, 8.5F, maxW);
      float c0 = ry + 9.0F;

      for (int i = 0; i < lines.size(); i++) {
         this.t7C3MgKO(E87MiN(lines.get(i), 8.5F, maxW), x, NXHOiTpDZ8A(c0 + i * 10.0F, 8.5F), 8.5F, -1);
      }

      float tw = 22.0F;
      float th = 11.0F;
      float tx = x + iw - tw;
      float tyy = ry + rh / 2.0F - th / 2.0F;
      float kn = th - 3.0F;
      float t = this.xyIEAY2ac(b, 2, b.value ? 1.0F : 0.0F, 14.0F);
      float kw = kn + (float)Math.sin(Math.PI * t) * 3.0F;
      this.vgGzaFRWyI7(tx, tyy, tw, th, 5.5F, -14141362);
      this.CevQUeceofF(tx, tyy, tw, th, 5.5F, t);
      this.vgGzaFRWyI7(tx + 1.5F + t * (tw - 3.0F - kw), tyy + 1.5F, kw, kn, kn / 2.0F, -525569);
      this.dYlrsEO4HpL(x - 2.0F, ry, iw + 4.0F, rh, ct, cb, () -> b.set(!b.value), null);
   }

   public void mevRTpT(Modules.Slider sl, float x, float ry, float iw, float ct, float cb) {
      String val = sl.text();
      float valW = Txt.wBold(val, 8.0F);
      float maxW = Math.max(24.0F, iw - valW - 6.0F);
      List<String> lines = MNmEPZDXu5tC(sl.name, 8.0F, maxW);

      for (int i = 0; i < lines.size(); i++) {
         this.t7C3MgKO(E87MiN(lines.get(i), 8.0F, maxW), x, NXHOiTpDZ8A(ry + 6.5F + i * 9.5F, 8.0F), 8.0F, -1);
      }

      this.t7C3MgKO(val, x + iw - valW, NXHOiTpDZ8A(ry + 6.5F, 8.0F), 8.0F, -7554817);
      float lh = Math.max(12.0F, lines.size() * 9.5F + 2.5F);
      float trY = ry + lh + 6.0F;
      boolean dragging = this.dragSlider == sl;
      boolean over = this.sZAR6oZK(x - 4.0F, ry + lh - 1.0F, iw + 8.0F, 15.0F, ct, cb);
      float shown = this.xyIEAY2ac(sl, 6, sl.frac(), dragging ? 40.0F : 16.0F);
      float hv = this.xyIEAY2ac(sl, 1, !dragging && !over ? 0.0F : 1.0F, 16.0F);
      this.vgGzaFRWyI7(x, trY - 2.0F, iw, 4.0F, 2.0F, -15063496);
      this.OBYn69B(x, trY - 2.0F, Math.max(4.0F, iw * shown), 4.0F, 2.0F);
      float kr = 3.5F + 1.5F * hv;
      float kx = x + iw * shown;
      this.yaOGsNm9yQ(kx - kr, trY - kr, kr * 2.0F, kr * 2.0F, kr, 5.0F, 96, hv);
      this.vgGzaFRWyI7(kx - kr, trY - kr, kr * 2.0F, kr * 2.0F, kr, -525569);
      this.dYlrsEO4HpL(x - 4.0F, ry + lh - 1.0F, iw + 8.0F, 15.0F, ct, cb, () -> {
         this.dragSlider = sl;
         this.dragSliderX = x;
         this.dragSliderW = iw;
         sl.set(sl.min + wkxyVur((this.cx - x) / iw) * (sl.max - sl.min));
      }, null);
   }

   public void djUYPQ8SyvBe(Modules.Mod owner, Modules.Mode md, float x, float ry, float iw, float ct, float cb) {
      float lh = this.hO61Le95n(md.name, x, ry, iw, -7628112);
      float by = ry + lh;
      float bh = 15.0F;
      float dd = this.ALFMQr(md, 4, md.open ? 1.0F : 0.0F);
      int n = md.modes.length;
      float listH = dd * (n * 14.0F + 4.0F);
      this.vgGzaFRWyI7(x, by, iw, bh + listH, 6.0F, -670231518);
      this.CevQUeceofF(x, by, iw, bh, 6.0F, 0.5F + 0.42F * dd);
      this.t7C3MgKO(E87MiN(md.get(), 8.5F, iw - 22.0F), x + 7.0F, NXHOiTpDZ8A(by + bh / 2.0F, 8.5F), 8.5F, -1);
      this.jQKd9VWgGo(x + iw - 8.0F, by + bh / 2.0F, dd, -1);
      this.dYlrsEO4HpL(x, by, iw, bh, ct, cb, () -> {
         if (!md.open) {
            for (Modules.Setting o : owner.flat()) {
               if (o instanceof Modules.Mode om && om != md) {
                  om.open = false;
               }
            }
         }

         md.open = !md.open;
      }, null);
      if (!(listH < 1.0F)) {
         float listTop = by + bh + 2.0F;
         float sa = this.xyIEAY2ac(md, 5, md.index, 16.0F);
         float pillA = wkxyVur((listH - 2.0F - sa * 14.0F) / 14.0F);
         this.CevQUeceofF(x + 3.0F, listTop + sa * 14.0F, iw - 6.0F, 12.0F, 5.0F, pillA);
         float baseA = this.alpha;

         for (int i = 0; i < n; i++) {
            float oy = listTop + i * 14.0F;
            float oa = wkxyVur((listH - 2.0F - i * 14.0F) / 14.0F);
            if (oa <= 0.01F) {
               break;
            }

            this.alpha = baseA * oa;
            boolean sel = i == md.index;
            if (!sel && md.open && this.sZAR6oZK(x + 3.0F, oy, iw - 6.0F, 12.0F, ct, cb)) {
               this.vgGzaFRWyI7(x + 3.0F, oy, iw - 6.0F, 12.0F, 5.0F, 486539263);
            }

            this.t7C3MgKO(E87MiN(md.modes[i], 8.5F, iw - 14.0F), x + 7.0F, NXHOiTpDZ8A(oy + 6.0F, 8.5F), 8.5F, sel ? -1 : -5723982);
            this.alpha = baseA;
            if (md.open && dd > 0.6F) {
               int pick = i;
               this.dYlrsEO4HpL(x + 3.0F, oy, iw - 6.0F, 12.0F, ct, cb, () -> {
                  md.select(pick);
                  md.open = false;
               }, null);
            }
         }
      }
   }

   public void hegNox6(float x, float by, float iw, float bh, boolean active) {
      this.vgGzaFRWyI7(x, by, iw, bh, 6.0F, -871294680);
      if (active) {
         this.DWNC9qBIeWu(x, by, iw, bh, 6.0F, 0.8F, Theme.accent1());
      }
   }

   public void EFYByo8XRg7G(Modules.TextValue v, float x, float ry, float iw, float ct, float cb) {
      float lh = this.hO61Le95n(v.name, x, ry, iw, -7628112);
      float by = ry + lh;
      float bh = 15.0F;
      boolean ed = this.editingText == v;
      String shown = ed ? this.editBuffer + "|" : v.text();
      if (shown.isEmpty()) {
         shown = "—";
      }

      this.hegNox6(x, by, iw, bh, ed);
      this.t7C3MgKO(pYl85qRjp(shown, iw - 10.0F, 8.0F), x + 5.0F, NXHOiTpDZ8A(by + bh / 2.0F, 8.0F), 8.0F, ed ? -7554817 : -4601638);
      this.dYlrsEO4HpL(x, by, iw, bh, ct, cb, () -> {
         this.editingText = v;
         this.editingColor = null;
         this.editBuffer = v.text();
      }, null);
   }

   public void IqDn3IVa(Modules.ColorValue v, float x, float ry, float iw, float ct, float cb) {
      float lh = this.hO61Le95n(v.name, x, ry, iw, -7628112);
      float by = ry + lh;
      float bh = 15.0F;
      boolean ed = this.editingColor == v;
      String shown = ed ? this.editBuffer + "|" : v.text();
      this.hegNox6(x, by, iw, bh, ed);
      this.vgGzaFRWyI7(x + 3.0F, by + 3.0F, 10.0F, bh - 6.0F, 3.0F, v.value.getRGB());
      this.t7C3MgKO(pYl85qRjp(shown, iw - 22.0F, 8.0F), x + 17.0F, NXHOiTpDZ8A(by + bh / 2.0F, 8.0F), 8.0F, ed ? -7554817 : -4601638);
      this.dYlrsEO4HpL(x, by, iw, bh, ct, cb, () -> {
         this.editingColor = v;
         this.editingText = null;
         this.editBuffer = v.text();
      }, null);
   }

   public void QowOqUB2(Modules.BindValue v, float x, float ry, float iw, float ct, float cb) {
      float lh = this.hO61Le95n(v.name, x, ry, iw, -7628112);
      float by = ry + lh;
      float bh = 15.0F;
      boolean waiting = this.bindingSetting == v;
      String shown = waiting ? "PRESS KEY" : v.text();
      this.hegNox6(x, by, iw, bh, waiting);
      String fitted = E87MiN(shown, 8.0F, iw - 8.0F);
      float tw = Txt.wBold(fitted, 8.0F);
      this.t7C3MgKO(fitted, x + (iw - tw) / 2.0F, NXHOiTpDZ8A(by + bh / 2.0F, 8.0F), 8.0F, waiting ? -7554817 : -4601638);
      this.dYlrsEO4HpL(x, by, iw, bh, ct, cb, () -> {
         this.bindingSetting = v;
         this.editingText = null;
         this.editingColor = null;
      }, () -> v.set(KeyBind.NONE));
   }

   public void bQCTzzHIcI(String label, float x, float y, float w, float h, boolean enabled, boolean primary, float ct, float cb, Runnable action) {
      String key = "dd:" + label;
      float hv = this.xyIEAY2ac(key, 1, enabled && this.sZAR6oZK(x, y, w, h, ct, cb) ? 1.0F : 0.0F, 16.0F);
      float pr = this.xyIEAY2ac(key, 8, 0.0F, 10.0F);
      this.vgGzaFRWyI7(x, y, w, h, 6.0F, -871294680);
      if (enabled) {
         this.CevQUeceofF(x, y, w, h, 6.0F, primary ? 0.8F + 0.2F * hv : 0.3F + 0.4F * hv + 0.25F * pr);
      }

      if (enabled && hv > 0.01F) {
         this.vgGzaFRWyI7(x, y, w, h, 6.0F, (int)(20.0F * hv) << 24 | 16777215);
      }

      float tw = Txt.wBold(label, 8.5F);
      this.t7C3MgKO(label, x + (w - tw) / 2.0F, NXHOiTpDZ8A(y + h / 2.0F, 8.5F), 8.5F, enabled ? -1 : -10588540);
      if (enabled) {
         this.dYlrsEO4HpL(x, y, w, h, ct, cb, () -> {
            action.run();
            this.anim.put(new DropDownClickGui.K(key, 8), 1.0F);
         }, null);
      }
   }

   public void tCePdntZViLD(float px, float y0, float vt, float vb) {
      float x = px + 4.0F;
      float w = 140.0F;
      List<String> list = ConfigsBridge.list();
      boolean hasSel = ConfigsBridge.selected != null;
      float fo = this.xyIEAY2ac("dd:cfgfield", 0, this.cfgFocus ? 1.0F : 0.0F, 14.0F);
      this.vgGzaFRWyI7(x, y0, w, 18.0F, 6.0F, -871294680);
      this.DWNC9qBIeWu(x, y0, w, 18.0F, 6.0F, 1.0F, NeQhjmqjYo(452984831, -7554817, fo));
      String typed = ConfigsBridge.name;
      if (typed.isEmpty() && !this.cfgFocus) {
         this.OyIq7hm("Имя конфига...", x + 7.0F, NXHOiTpDZ8A(y0 + 9.0F, 8.5F), 8.5F, -7628112);
      } else {
         String shown = typed + (this.cfgFocus && System.currentTimeMillis() / 500L % 2L == 0L ? "|" : "");
         this.t7C3MgKO(pYl85qRjp(shown, w - 14.0F, 8.5F), x + 7.0F, NXHOiTpDZ8A(y0 + 9.0F, 8.5F), 8.5F, -1);
      }

      this.dYlrsEO4HpL(x, y0, w, 18.0F, vt, vb, () -> this.cfgFocus = true, null);
      float bw = (w - 4.0F) / 2.0F;
      this.bQCTzzHIcI("Сохранить", x, y0 + 21.0F, bw, 17.0F, true, true, vt, vb, ConfigsBridge::save);
      this.bQCTzzHIcI("Загрузить", x + bw + 4.0F, y0 + 21.0F, bw, 17.0F, hasSel, false, vt, vb, ConfigsBridge::loadSelected);
      this.bQCTzzHIcI("Удалить", x, y0 + 41.0F, bw, 17.0F, hasSel, false, vt, vb, ConfigsBridge::deleteSelected);
      this.bQCTzzHIcI("Папка", x + bw + 4.0F, y0 + 41.0F, bw, 17.0F, true, false, vt, vb, ConfigsBridge::openFolder);
      String status = ConfigsBridge.status();
      if (!status.isEmpty()) {
         int kind = ConfigsBridge.statusKind();
         int col = kind == 1 ? -9249628 : (kind == 2 ? -33652 : -7554817);
         this.t7C3MgKO(E87MiN(status, 7.5F, w - 4.0F), x + 2.0F, NXHOiTpDZ8A(y0 + 67.0F, 7.5F), 7.5F, col);
      }

      String label = "Файлы (" + list.size() + ")";
      float lw = Txt.wBold(label, 8.5F);
      this.t7C3MgKO(label, x + 2.0F, NXHOiTpDZ8A(y0 + 83.0F, 8.5F), 8.5F, -7554817);
      this.vgGzaFRWyI7(x + lw + 8.0F, y0 + 83.0F, Math.max(0.0F, w - lw - 10.0F), 1.0F, 0.0F, 419430399);
      float ry = y0 + 92.0F;
      if (list.isEmpty()) {
         this.OyIq7hm("Пока пусто", x + 2.0F, NXHOiTpDZ8A(ry + 8.0F, 8.5F), 8.5F, -7628112);
      } else {
         for (String name : list) {
            if (ry + 18.0F >= vt && ry <= vb) {
               this.jvuLgpeEmu(name, x, ry, w, vt, vb);
            }

            ry += 21.0F;
         }
      }
   }

   public void jvuLgpeEmu(String name, float x, float ry, float w, float vt, float vb) {
      boolean sel = name.equals(ConfigsBridge.selected);
      String key = "dd:row:" + name;
      float en = this.xyIEAY2ac(key, 0, sel ? 1.0F : 0.0F, 11.0F);
      float hv = this.xyIEAY2ac(key, 1, this.sZAR6oZK(x, ry, w, 18.0F, vt, vb) ? 1.0F : 0.0F, 16.0F);
      this.yaOGsNm9yQ(x, ry, w, 18.0F, 6.0F, 6.0F, 72, en);
      this.vgGzaFRWyI7(x, ry, w, 18.0F, 6.0F, -1374611161);
      this.CevQUeceofF(x, ry, w, 18.0F, 6.0F, en * 0.9F);
      if (hv > 0.01F) {
         this.vgGzaFRWyI7(x, ry, w, 18.0F, 6.0F, (int)(20.0F * hv) << 24 | 16777215);
      }

      this.t7C3MgKO(E87MiN(name, 9.0F, w - 14.0F), x + 7.0F, NXHOiTpDZ8A(ry + 9.0F, 9.0F), 9.0F, -1);
      this.dYlrsEO4HpL(x, ry, w, 18.0F, vt, vb, () -> {
         ConfigsBridge.selected = name;
         if (this.dblClick) {
            ConfigsBridge.loadSelected();
         }
      }, () -> ConfigsBridge.selected = name);
   }

   public void kBRp7rpCXey() {
      if (this.tip != this.lastTip) {
         this.lastTip = this.tip;
         this.tipT = 0.0F;
      } else if (this.tip != null) {
         this.tipT = this.tipT + this.dt;
      }

      if (this.tip != null && this.dragPanel == null && !this.closing && !(this.tipT < 0.35F)) {
         String desc = this.tip.desc;
         if (desc != null && !desc.isBlank()) {
            float a = wkxyVur((this.tipT - 0.35F) * 6.0F);
            List<String> lines = MNmEPZDXu5tC(desc, 8.0F, 150.0F);
            float tw = 0.0F;

            for (String l : lines) {
               tw = Math.max(tw, Txt.wBold(l, 8.0F));
            }

            float w = tw + 16.0F;
            float h = lines.size() * 10.0F + 8.0F;
            float x = this.mlx + 12.0F;
            float y = this.mly + 14.0F;
            if (x + w > this.dw - 6.0F) {
               x = this.mlx - w - 8.0F;
            }

            if (y + h > this.dh - 6.0F) {
               y = this.dh - 6.0F - h;
            }

            x = Math.max(6.0F, x);
            y = Math.max(6.0F, y);
            this.alpha = this.ga * a;
            this.QrlcDZ(x, y, w, h, 6.0F, 7.0F, 64);
            this.vgGzaFRWyI7(x, y, w, h, 6.0F, -234221025);
            this.DWNC9qBIeWu(x, y, w, h, 6.0F, 1.0F, 486539263);
            this.CevQUeceofF(x + 3.0F, y + 4.0F, 2.0F, h - 8.0F, 1.0F, 1.0F);

            for (int i = 0; i < lines.size(); i++) {
               this.t7C3MgKO(lines.get(i), x + 10.0F, NXHOiTpDZ8A(y + 9.0F + i * 10.0F, 8.0F), 8.0F, -2628106);
            }

            this.alpha = this.ga;
         }
      }
   }

   public boolean mouseClicked(Click click, boolean doubled) {
      OverlayEditor editor = OverlayEditors.active();
      if (editor != null) {
         float sf = this.w1lIq9();
         return editor.mouseClicked((float)(click.x() / sf), (float)(click.y() / sf), click.button());
      } else {
         int button = click.button();
         if (this.closing) {
            return true;
         } else if (this.bindingSetting != null) {
            this.bindingSetting.set(KeyBind.mouse(button));
            this.bindingSetting = null;
            return true;
         } else if (this.binding != null) {
            this.binding.setBind(KeyBind.mouse(button));
            this.binding = null;
            return true;
         } else {
            this.cx = (float)(click.x() / this.S);
            this.cy = (float)(click.y() / this.S);
            this.dblClick = doubled;
            boolean wasEditing = this.editingText != null || this.editingColor != null;
            this.searchFocus = false;
            this.cfgFocus = false;
            if (wasEditing) {
               this.tmIlTMLl();
            }

            for (int i = this.hits.size() - 1; i >= 0; i--) {
               DropDownClickGui.Hit h = this.hits.get(i);
               if (this.cx >= h.x && this.cx < h.x + h.w && this.cy >= h.y && this.cy < h.y + h.h) {
                  Runnable r = button == 1 ? h.right : (button == 2 ? h.mid : h.left);
                  if (r != null) {
                     r.run();
                  }

                  return true;
               }
            }

            return super.mouseClicked(click, doubled);
         }
      }
   }

   public boolean mouseDragged(Click click, double offsetX, double offsetY) {
      OverlayEditor editor = OverlayEditors.active();
      if (editor != null) {
         float sf = this.w1lIq9();
         return editor.mouseDragged((float)(click.x() / sf), (float)(click.y() / sf));
      } else if (this.dragSlider != null) {
         float lx = (float)(click.x() / this.S);
         this.dragSlider.set(this.dragSlider.min + wkxyVur((lx - this.dragSliderX) / this.dragSliderW) * (this.dragSlider.max - this.dragSlider.min));
         return true;
      } else if (this.dragPanel != null) {
         this.dragPanel.st.x = (float)(click.x() / this.S) - this.dragDX;
         this.dragPanel.st.y = (float)(click.y() / this.S) - this.dragDY;
         return true;
      } else {
         return super.mouseDragged(click, offsetX, offsetY);
      }
   }

   public boolean mouseReleased(Click click) {
      OverlayEditor editor = OverlayEditors.active();
      if (editor != null) {
         return editor.mouseReleased(click.button());
      } else {
         if (this.dragPanel != null) {
            TzykKkixTXKT();
         }

         this.dragPanel = null;
         this.dragSlider = null;
         return super.mouseReleased(click);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      OverlayEditor editor = OverlayEditors.active();
      if (editor != null) {
         float sf = this.w1lIq9();
         return editor.mouseScrolled((float)(mouseX / sf), (float)(mouseY / sf), verticalAmount);
      } else {
         float lx = (float)(mouseX / this.S);
         float ly = (float)(mouseY / this.S);

         for (int i = this.frameOrder.size() - 1; i >= 0; i--) {
            DropDownClickGui.Panel p = this.frameOrder.get(i);
            if (lx >= p.st.x && lx < p.st.x + 148.0F && ly >= p.st.y && ly < p.st.y + p.h) {
               p.scrollT = Math.max(0.0F, Math.min(p.maxScroll, p.scrollT - (float)verticalAmount * 26.0F));
               return true;
            }
         }

         return true;
      }
   }

   public boolean charTyped(CharInput input) {
      if (OverlayEditors.active() != null) {
         return true;
      } else {
         String chr = input.asString();
         boolean printable = !chr.isEmpty() && chr.codePointAt(0) >= 32;
         if ((this.editingText != null || this.editingColor != null) && printable) {
            if (this.editBuffer.length() < 160) {
               this.editBuffer = this.editBuffer + chr;
            }

            this.pQPew5();
            return true;
         } else if (this.cfgFocus && printable) {
            if (ConfigsBridge.name.length() < 32) {
               ConfigsBridge.name = ConfigsBridge.name + chr;
            }

            return true;
         } else {
            return super.charTyped(input);
         }
      }
   }

   public boolean keyPressed(KeyInput input) {
      int keyCode = input.key();
      OverlayEditor editor = OverlayEditors.active();
      if (editor != null) {
         if (keyCode == 256) {
            editor.saveAndExit();
         }

         return true;
      } else if (this.bindingSetting != null) {
         this.bindingSetting.set(keyCode != 256 && keyCode != 259 && keyCode != 261 ? KeyBind.keyboard(keyCode) : KeyBind.NONE);
         this.bindingSetting = null;
         return true;
      } else if (this.binding != null) {
         this.binding.setBind(keyCode != 256 && keyCode != 259 && keyCode != 261 ? KeyBind.keyboard(keyCode) : KeyBind.NONE);
         this.binding = null;
         return true;
      } else if (this.editingText == null && this.editingColor == null) {
         if (!this.cfgFocus) {
            if (this.searchFocus && keyCode == 259 && !this.query.isEmpty()) {
               this.query = this.query.substring(0, this.query.length() - 1);
               return true;
            } else if (this.searchFocus && keyCode == 256) {
               this.searchFocus = false;
               return true;
            } else {
               ClickGui cg = Instance.get(ClickGui.class);
               int toggleKey = cg != null ? cg.getKey() : 344;
               if (keyCode == toggleKey) {
                  if (System.currentTimeMillis() - this.openedAtMs < 150L) {
                     return true;
                  } else {
                     if (!this.closing) {
                        this.close();
                     }

                     return true;
                  }
               } else if (keyCode == 256) {
                  if (!this.closing) {
                     this.close();
                  }

                  return true;
               } else {
                  return super.keyPressed(input);
               }
            }
         } else if (keyCode == 257 || keyCode == 335) {
            ConfigsBridge.save();
            return true;
         } else if (keyCode == 256) {
            this.cfgFocus = false;
            return true;
         } else {
            if ((keyCode == 259 || keyCode == 261) && !ConfigsBridge.name.isEmpty()) {
               ConfigsBridge.name = ConfigsBridge.name.substring(0, ConfigsBridge.name.length() - 1);
            }

            return true;
         }
      } else if (keyCode == 257 || keyCode == 335) {
         this.tmIlTMLl();
         return true;
      } else if (keyCode == 256) {
         this.editingText = null;
         this.editingColor = null;
         this.editBuffer = "";
         return true;
      } else {
         if ((keyCode == 259 || keyCode == 261) && !this.editBuffer.isEmpty()) {
            this.editBuffer = this.editBuffer.substring(0, this.editBuffer.length() - 1);
            this.pQPew5();
         }

         return true;
      }
   }

   public void pQPew5() {
      if (this.editingText != null) {
         this.editingText.set(this.editBuffer);
      }

      if (this.editingColor != null) {
         Color parsed = ves8lhUKE(this.editBuffer);
         if (parsed != null) {
            this.editingColor.set(parsed);
         }
      }
   }

   public void tmIlTMLl() {
      this.pQPew5();
      this.editingText = null;
      this.editingColor = null;
      this.editBuffer = "";
   }

   public static Color ves8lhUKE(String text) {
      if (text == null) {
         return null;
      } else {
         String value = text.trim();
         if (value.startsWith("#")) {
            value = value.substring(1);
         }

         if (value.startsWith("0x") || value.startsWith("0X")) {
            value = value.substring(2);
         }

         try {
            long number = Long.parseLong(value, 16);
            if (value.length() == 6) {
               return new Color((int)number);
            }

            if (value.length() == 8) {
               return new Color((int)number, true);
            }
         } catch (NumberFormatException var4) {
         }

         return null;
      }
   }

   @Environment(EnvType.CLIENT)
   public record Cat(String label, int icon, int id) {
   }

   @Environment(EnvType.CLIENT)
   public record Hit(float x, float y, float w, float h, Runnable left, Runnable right, Runnable mid) {
   }

   @Environment(EnvType.CLIENT)
   public record K(Object o, int kind) {
   }

   @Environment(EnvType.CLIENT)
   public static final class Panel {
      public final DropDownClickGui.Cat cat;
      public final DropDownClickGui.PanelState st;
      public float scroll;
      public float scrollT;
      public float maxScroll;
      public float contentH;
      public float bodyH;
      public float h;
      public float col = 1.0F;
      public List<Modules.Mod> mods = List.of();
      public boolean visible;

      public Panel(DropDownClickGui.Cat cat, DropDownClickGui.PanelState st) {
         this.cat = cat;
         this.st = st;
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class PanelState {
      public float x;
      public float y;
      public boolean collapsed;
      public boolean placed;
   }

   @Environment(EnvType.CLIENT)
   public record Row(Modules.Setting s, int depth) {
   }
}
