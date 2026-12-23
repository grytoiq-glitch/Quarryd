package radatiz.arwik.screen.dropdown;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.Client;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.settings.impl.BindSetting;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.BooleanSettingHud;
import radatiz.arwik.module.api.settings.impl.ButtonSetting;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.DelimiterSetting;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.ModeSettingHud;
import radatiz.arwik.module.api.settings.impl.MultiBooleanSetting;
import radatiz.arwik.module.api.settings.impl.PixelGridSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.module.api.settings.impl.StringSetting;

@Environment(EnvType.CLIENT)
public final class Modules {
   public static final List<Modules.Mod> ALL = new ArrayList<>();
   public static final Map<Module, Modules.Mod> CACHE = new IdentityHashMap<>();

   public static boolean useMsdf() {
      return true;
   }

   public static float weight() {
      return 0.0F;
   }

   public static void refreshFromTarget() {
      Client client = Client.get();
      if (client != null && client.moduleManager() != null) {
         Collection<Module> values = client.moduleManager().values();
         if (ALL.size() != values.size()) {
            ALL.clear();
            CACHE.clear();

            for (Module m : values) {
               if (!m.isHidden()) {
                  Modules.Mod wrapped = new Modules.Mod(m);
                  CACHE.put(m, wrapped);
                  ALL.add(wrapped);
               }
            }
         }

         for (Modules.Mod mod : ALL) {
            mod.sync();
         }
      }
   }

   public static int nLNALfmle(Category c) {
      if (c == null) {
         return 4;
      } else {
         return switch (c) {
            case COMBAT -> 0;
            case MOVEMENT -> 1;
            case RENDER -> 2;
            case PLAYER -> 3;
            case OTHER -> 4;
         };
      }
   }

   public static Modules.Setting dkfjqzsHJw(radatiz.arwik.module.api.settings.Setting<?> src) {
      if (src instanceof DelimiterSetting ds) {
         return new Modules.Section(ds);
      } else if (src instanceof ButtonSetting btn) {
         return new Modules.Button(btn);
      } else if (src instanceof BooleanSetting bs) {
         return new Modules.Bool(bs);
      } else if (src instanceof BooleanSettingHud bsh) {
         return new Modules.BoolHud(bsh);
      } else if (src instanceof SliderSetting ss) {
         return new Modules.Slider(ss);
      } else if (src instanceof ModeSetting ms) {
         return new Modules.Mode(ms);
      } else if (src instanceof ModeSettingHud msh) {
         return new Modules.ModeHud(msh);
      } else if (src instanceof MultiBooleanSetting mbs) {
         return new Modules.Multi(mbs);
      } else if (src instanceof StringSetting str) {
         return new Modules.TextValue(str);
      } else if (src instanceof ColorSetting cs) {
         return new Modules.ColorValue(cs);
      } else {
         return src instanceof BindSetting bind ? new Modules.BindValue(bind) : null;
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class BindValue extends Modules.Setting {
      public KeyBind value = KeyBind.NONE;
      public final BindSetting bs;

      public BindValue(BindSetting src) {
         super(src);
         this.bs = src;
         this.sync();
      }

      @Override
      public void sync() {
         Integer v = this.bs.getValue();
         this.value = v != null && v >= 0 ? new KeyBind(v) : KeyBind.NONE;
      }

      public void set(KeyBind kb) {
         this.value = kb == null ? KeyBind.NONE : kb;
         this.bs.set(this.value.code());
      }

      public String text() {
         return this.value.label();
      }
   }

   @Environment(EnvType.CLIENT)
   public static class Bool extends Modules.Setting {
      public boolean value;
      public final BooleanSetting bs;

      public Bool(BooleanSetting src) {
         super(src);
         this.bs = src;
         this.sync();
      }

      public Bool(radatiz.arwik.module.api.settings.Setting<?> src) {
         super(src);
         this.bs = null;
      }

      @Override
      public void sync() {
         if (this.bs != null) {
            this.value = this.bs.getValue() instanceof Boolean b && b;
         }
      }

      public void set(boolean v) {
         this.value = v;
         if (this.bs != null) {
            this.bs.set(v);
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class BoolHud extends Modules.Bool {
      public final BooleanSettingHud bsh;

      public BoolHud(BooleanSettingHud src) {
         super(src);
         this.bsh = src;
         this.sync();
      }

      @Override
      public void sync() {
         if (this.bsh != null) {
            this.value = this.bsh.getValue() instanceof Boolean b && b;
         }
      }

      @Override
      public void set(boolean v) {
         this.value = v;
         this.bsh.set(v);
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class Button extends Modules.Setting {
      public final ButtonSetting btn;

      public Button(ButtonSetting src) {
         super(src);
         this.btn = src;
      }

      public void press() {
         this.btn.press();
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class ColorValue extends Modules.Setting {
      public Color value = Color.WHITE;
      public final ColorSetting cs;

      public ColorValue(ColorSetting src) {
         super(src);
         this.cs = src;
         this.sync();
      }

      @Override
      public void sync() {
         Integer v = this.cs.getValue();
         this.value = new Color(v != null ? v : -1, true);
      }

      public void set(Color c) {
         if (c != null) {
            this.value = c;
            this.cs.set(c.getRGB());
         }
      }

      public String text() {
         return String.format("#%08X", this.value.getRGB());
      }
   }

   @Environment(EnvType.CLIENT)
   public static class Group extends Modules.Setting {
      public boolean open;
      public final List<Modules.Setting> children = new ArrayList<>();

      public Group(radatiz.arwik.module.api.settings.Setting<?> src) {
         super(src);
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class Mod {
      public final Module src;
      public final String name;
      public final String desc;
      public final int category;
      public final List<Modules.Setting> settings = new ArrayList<>();
      public boolean enabled;
      public KeyBind bind = KeyBind.NONE;

      public Mod(Module src) {
         this.src = src;
         this.name = src.getBigName() != null ? src.getBigName() : src.getName();
         this.desc = src.getDesc() != null ? src.getDesc() : "";
         this.category = Modules.nLNALfmle(src.getCategory());

         for (radatiz.arwik.module.api.settings.Setting<?> s : src.getSettings()) {
            if (!(s instanceof DragSetting) && !(s instanceof PixelGridSetting)) {
               Modules.Setting wrapped = Modules.dkfjqzsHJw(s);
               if (wrapped != null) {
                  this.settings.add(wrapped);
               }
            }
         }

         this.sync();
      }

      public void sync() {
         this.enabled = this.src.isEnabled();
         int k = this.src.getKey();
         this.bind = k < 0 ? KeyBind.NONE : new KeyBind(k);

         for (Modules.Setting s : this.settings) {
            s.sync();
         }
      }

      public boolean hasSettings() {
         for (Modules.Setting s : this.settings) {
            if (s.isVisible()) {
               return true;
            }
         }

         return false;
      }

      public List<Modules.Setting> flat() {
         List<Modules.Setting> out = new ArrayList<>();

         for (Modules.Setting s : this.settings) {
            out.add(s);
            if (s instanceof Modules.Group g) {
               out.addAll(g.children);
            }
         }

         return out;
      }

      public void setEnabled(boolean v) {
         if (this.src.isAllowDisable() || v) {
            this.src.setEnabled(v);
            this.enabled = this.src.isEnabled();
         }
      }

      public boolean hasBind() {
         return !this.bind.isNone();
      }

      public String keyDisplay() {
         return this.bind.label();
      }

      public void setBind(KeyBind kb) {
         this.bind = kb == null ? KeyBind.NONE : kb;
         this.src.setKey(this.bind.code());
      }
   }

   @Environment(EnvType.CLIENT)
   public static class Mode extends Modules.Setting {
      public String[] modes;
      public int index;
      public boolean open;
      public final ModeSetting ms;

      public Mode(ModeSetting src) {
         super(src);
         this.ms = src;
         this.modes = src.values.toArray(new String[0]);
         this.sync();
      }

      public Mode(radatiz.arwik.module.api.settings.Setting<?> src, List<String> vals) {
         super(src);
         this.ms = null;
         this.modes = vals.toArray(new String[0]);
      }

      @Override
      public void sync() {
         if (this.ms != null) {
            this.index = Math.max(0, Math.min(this.modes.length - 1, this.ms.getIndex()));
         }
      }

      public String get() {
         return this.index >= 0 && this.index < this.modes.length ? this.modes[this.index] : "";
      }

      public void select(int i) {
         if (i >= 0 && i < this.modes.length) {
            this.index = i;
            if (this.ms != null) {
               this.ms.set(this.modes[i]);
            }
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class ModeHud extends Modules.Mode {
      public final ModeSettingHud msh;

      public ModeHud(ModeSettingHud src) {
         super(src, src.values);
         this.msh = src;
         this.sync();
      }

      @Override
      public void sync() {
         if (this.msh != null) {
            this.index = Math.max(0, Math.min(this.modes.length - 1, this.msh.getIndex()));
         }
      }

      @Override
      public void select(int i) {
         if (i >= 0 && i < this.modes.length) {
            this.index = i;
            this.msh.set(this.modes[i]);
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class Multi extends Modules.Group {
      public final MultiBooleanSetting mbs;

      public Multi(MultiBooleanSetting src) {
         super(src);
         this.mbs = src;

         for (BooleanSetting b : src.getValues()) {
            this.children.add(new Modules.Bool(b));
         }

         this.sync();
      }

      @Override
      public void sync() {
         for (Modules.Setting s : this.children) {
            s.sync();
         }
      }

      public int selectedCount() {
         int count = 0;

         for (BooleanSetting b : this.mbs.getValues()) {
            if (b.getValue() instanceof Boolean bl && bl) {
               count++;
            }
         }

         return count;
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class Section extends Modules.Setting {
      public Section(DelimiterSetting src) {
         super(src);
      }
   }

   @Environment(EnvType.CLIENT)
   public abstract static class Setting {
      public final String name;
      public final radatiz.arwik.module.api.settings.Setting<?> src;

      public Setting(radatiz.arwik.module.api.settings.Setting<?> src) {
         this.src = src;
         this.name = src.getName();
      }

      public boolean isVisible() {
         try {
            return this.src.getVisible() == null || Boolean.TRUE.equals(this.src.getVisible().get());
         } catch (Exception var2) {
            return true;
         }
      }

      public void sync() {
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class Slider extends Modules.Setting {
      public float min;
      public float max;
      public float step;
      public double value;
      public final SliderSetting ss;

      public Slider(SliderSetting src) {
         super(src);
         this.ss = src;
         this.min = src.min;
         this.max = src.max;
         this.step = src.increment;
         this.sync();
      }

      @Override
      public void sync() {
         this.min = this.ss.min;
         this.max = this.ss.max;
         this.step = this.ss.increment;
         this.value = this.ss.getValue().floatValue();
      }

      public float frac() {
         float span = this.max - this.min;
         if (span <= 0.0F) {
            return 0.0F;
         } else {
            float f = (float)((this.value - this.min) / span);
            return Math.max(0.0F, Math.min(1.0F, f));
         }
      }

      public void set(double raw) {
         double clamped = Math.max((double)this.min, Math.min((double)this.max, raw));
         if (this.step > 0.0F) {
            clamped = (double)Math.round((clamped - this.min) / this.step) * this.step + this.min;
            clamped = Math.max((double)this.min, Math.min((double)this.max, clamped));
         }

         this.value = clamped;
         this.ss.set((float)clamped);
      }

      public String text() {
         float v = (float)this.value;
         if (this.step >= 1.0F && Math.abs(v - Math.round(v)) < 1.0E-4F) {
            return Integer.toString(Math.round(v));
         } else {
            return this.step >= 0.1F && Math.abs(v * 10.0F - Math.round(v * 10.0F)) < 0.001F
               ? String.format(Locale.ROOT, "%.1f", v)
               : String.format(Locale.ROOT, "%.2f", v);
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class TextValue extends Modules.Setting {
      public String value = "";
      public final StringSetting ss;

      public TextValue(StringSetting src) {
         super(src);
         this.ss = src;
         this.sync();
      }

      @Override
      public void sync() {
         String v = this.ss.getValue();
         this.value = v != null ? v : "";
      }

      public void set(String v) {
         this.value = v != null ? v : "";
         this.ss.set(this.value);
      }

      public String text() {
         return this.value;
      }
   }
}
