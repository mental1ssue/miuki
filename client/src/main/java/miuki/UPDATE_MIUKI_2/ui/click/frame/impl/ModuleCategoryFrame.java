package miuki.su.ui.click.frame.impl;

import com.google.gson.JsonObject;
import miuki.su.MiukiClient;
import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.module.ModuleDisplayScope;
import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.ui.click.component.module.ModuleComponent;
import miuki.su.ui.click.frame.CollapsibleFrame;
import miuki.su.ui.click.frame.FrameHeaderComponent;
import miuki.su.ui.click.frame.OutlinedFrameBase;
import miuki.su.utils.NameComparator;
import java.util.ArrayList;
import java.util.Collections;

public class ModuleCategoryFrame
extends OutlinedFrameBase
implements CollapsibleFrame {
    protected ModuleCategoryFrameHeader HF;
    private Category Hp;
    private static final String fb = "wrap";
    private boolean HU;
    private String HK;
    private Mod HI;

    @Override
    public String getName() {
        return this.Hp.getName();
    }

    public Mod N$src$Lgg_vape_module_Mod_$1rbaf6a() {
        return this.HI;
    }

    public void s$src$V$1a2f6mi() {
        this.HF = new ModuleCategoryFrameHeader(this, this.Hp.getIconKey(), this.HK);
        this.Y(this.HF);
        ArrayList<Mod> arrayList = new ArrayList<Mod>(MiukiClient.INSTANCE.getModManager().collectMods());
        Collections.sort(arrayList, new NameComparator());
        for (Mod mod : arrayList) {
            if (!mod.getCategory().equals(this.Hp) || mod.getModuleDisplayScope() == ModuleDisplayScope.STANDALONE_ONLY) continue;
            ModuleComponent moduleComponent = new ModuleComponent(this, mod);
            this.h(moduleComponent, new Object[0]);
            moduleComponent.buildValueComponents();
        }
    }

    public void G(Mod mod) {
    }


    @Override
    public void w() {
        if (this.HF == null) {
            return;
        }
        this.HU = !this.HU;
        this.HF.h();
    }

    public int A$src$I$wwnvku() {
        int n = 0;
        for (GuiComponent guiComponent : this.f()) {
            if (guiComponent instanceof ModuleComponent) {
                boolean bl = ((ModuleComponent)guiComponent).getModule().isVisible();
                ((ModuleComponent)guiComponent).setExpanded(false);
                if (!bl) {
                    ++n;
                }
                if (ClientSettings.moduleSearchActive) {
                    guiComponent.setVisible(true);
                    continue;
                }
                guiComponent.setVisible(bl);
                continue;
            }
            if (guiComponent instanceof FrameHeaderComponent) continue;
            guiComponent.setVisible(false);
        }
        this.P$src$V$i0cha4();
        return n;
    }

    @Override
    public void t(JsonObject jsonObject) {
        super.t(jsonObject);
        this.G(null);
    }

    public String L$src$Ljava_lang_String_$ahld16() {
        return this.HK;
    }

    @Override
    public void c() {
        super.c();
    }

    public ModuleComponent W(Mod mod) {
        for (GuiComponent guiComponent : this.f()) {
            if (!(guiComponent instanceof ModuleComponent) || !((ModuleComponent)guiComponent).getModule().equals(mod)) continue;
            return (ModuleComponent)guiComponent;
        }
        return null;
    }

    @Override
    public boolean q() {
        return this.HU;
    }

    public ModuleCategoryFrame(Category category) {
        this.HK = category.getName();
        this.Hp = category;
        if (category.equals(Category.NONE)) {
            return;
        }
        this.setDisabledOverlayColor(ModuleCategoryFrame.J.i);
        this.K(200.0);
        this.S(100.0);
        this.l$src$Lmiuki_su_ui_click_layout_ComponentLayout_$di1tij().M(false);
        this.l$src$Lmiuki_su_ui_click_layout_ComponentLayout_$di1tij().M(fb);
        this.s$src$V$1a2f6mi();
        this.setVisible(false);
    }

    public Category G$src$Lgg_vape_module_Category_$qyt4o7() {
        return this.Hp;
    }
}
