package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingMethod;
import miuki.su.mapping.mappings.MEntityPlayerSP;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.wrapper.impl.ForgeVersion;

public class MEntityOtherPlayerMP
extends Mapping {
    private static final String CONSTRUCTOR = "<init>";
    private final MappingMethod constructor;

    public Object create(Object worldHandle, Object gameProfileHandle) {
        return this.constructor.newInstance(worldHandle, gameProfileHandle);
    }

    public MEntityOtherPlayerMP() {
        this(MEntityPlayerSP.r());
    }

    private MEntityOtherPlayerMP(GuiComponent[] legacyComponentState) {
        super(MappedClasses.lG);
        if (legacyComponentState != null) {
            if (ForgeVersion.MC_1_16_5.d()) {
                this.constructor = this.Y(CONSTRUCTOR, false, Void.TYPE, MappedClasses.Z, MappedClasses.VD);
            } else {
                this.constructor = this.Y(CONSTRUCTOR, false, Void.TYPE, MappedClasses.YU, MappedClasses.VD);
            }
            return;
        }
        this.constructor = this.Y(CONSTRUCTOR, false, Void.TYPE, MappedClasses.YU, MappedClasses.VD);
    }
}
