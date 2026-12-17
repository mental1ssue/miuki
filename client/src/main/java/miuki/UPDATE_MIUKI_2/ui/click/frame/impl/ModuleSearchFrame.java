package miuki.su.ui.click.frame.impl;

import miuki.su.MiukiClient;
import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.component.module.ModuleComponent;
import miuki.su.ui.click.frame.impl.ModuleCategoryFrame;
import miuki.su.ui.click.frame.impl.ModuleSearchFrameHeader;
import miuki.su.unmap.ModeSelection;
import miuki.su.utils.StringUtils;
import miuki.su.wrapper.impl.Minecraft;

public class ModuleSearchFrame
extends ModuleCategoryFrame {
    private ModuleSearchFrameHeader Rt;

    public void D(String string) {
        this.removeMarkedChildren();
        ClientSettings.activeTooltips = null;
        if (string == null || string.length() < 1) {
            return;
        }
        for (Mod mod : MiukiClient.INSTANCE.getModManager().collectMods()) {
            if (mod.getCategory().equals(Category.NONE)) continue;
            String string2 = StringUtils.y(mod.getName());
            String string3 = StringUtils.y(string);
            if (mod.getCategory().equals(Category.OTHER) ? !string2.equals(string3) : !string2.contains(string3)) continue;
            ModuleComponent moduleComponent = new ModuleComponent(this, mod);
            this.h(moduleComponent, new Object[0]);
            moduleComponent.buildValueComponents();
        }
    }

    @Override
    public boolean V$src$Z$1xhop3l() {
        return ((ModeSelection)ClientSettings.INSTANCE.searchBarStyle.getValue()).equals(ClientSettings.INSTANCE.floatingSearchBarMode) || ClientSettings.INSTANCE.showLegitMode.getEffectiveValue() != false;
    }

    @Override
    public void w() {
    }

    @Override
    public String getName() {
        return "ModuleSearch";
    }

    public ModuleSearchFrame() {
        super(Category.NONE);
        this.setDisabledOverlayColor(ModuleSearchFrame.J.r);
        this.l$src$Lmiuki_su_ui_click_layout_ComponentLayout_$di1tij().M(false);
        this.l$src$Lmiuki_su_ui_click_layout_ComponentLayout_$di1tij().M("wrap");
        this.I2 = false;
        this.Rt = new ModuleSearchFrameHeader(this);
        this.Y(this.Rt);
    }

    public ModuleSearchFrameHeader n$src$Lgg_vape_ui_click_frame_impl_ModuleSearchFrameHe$xia8v2() {
        return this.Rt;
    }

    public void p() {
        this.M((double)Minecraft.J() / (4.0 * MiukiClient.INSTANCE.getClientSettings().getGuiScaleFactor()) - this.A() / 2.0, 7.0);
    }


    @Override
    public void v() {
    }

    @Override
    public void Y() {
        if (this.n() != 7.0) {
            this.p();
        }
    }

    @Override
    public void V() {
    }
}

