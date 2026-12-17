package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.wrapper.Wrapper;
import miuki.su.wrapper.impl.ForgeVersion;

public class MLanguage
extends Mapping {
    private final MappingField unicodeField;

    public boolean isUnicode(Object languageHandle) {
        return this.unicodeField.getBoolean(languageHandle);
    }

    public MLanguage() {
        this(MMappedClassSlotFp.l());
    }

    private MLanguage(GuiComponent[] legacyComponentState) {
        super(MappedClasses.Fn);
        if (ForgeVersion.MC_1_16_5.d()) {
            this.unicodeField = this.registerInstanceFieldForOwner(
                    MappedClasses.Vi, "field_239496_d_", Wrapper.isNativeAvailable, Boolean.TYPE);
        } else if (ForgeVersion.MC_1_7_10.L()) {
            this.unicodeField = this.J("field_135029_d", Wrapper.isNativeAvailable, Boolean.TYPE);
        } else {
            this.unicodeField = this.J("unicode", true, Boolean.TYPE);
        }
    }

}

