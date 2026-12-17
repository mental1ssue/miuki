package miuki.su.mapping.mappings;

import miuki.su.MiukiClient;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;
import miuki.su.mapping.MappingMethod;
import miuki.su.mapping.mappings.MEntityPlayerSP;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.wrapper.impl.ForgeVersion;

public class MAbstractClientPlayerBridge
extends Mapping {
    private MappingField clientAvatarStateField;
    private MappingMethod locationSkinMethod;

    public Object getClientAvatarState(Object playerHandle) {
        return this.clientAvatarStateField.getObject(playerHandle);
    }

    public MAbstractClientPlayerBridge() {
        this(MEntityPlayerSP.r());
    }

    private MAbstractClientPlayerBridge(GuiComponent[] guiComponentArray) {
        super(MappedClasses.zt);
        if (guiComponentArray != null) {
            if (ForgeVersion.MC_1_21_10.d() && MiukiClient.INSTANCE.isFabricMinecraftPresent()) {
                this.locationSkinMethod = this.registerInstanceMethodForOwner(
                        MappedClasses.lB, "getSkin", true, MappedClasses.uZ, new Class[]{});
            } else {
                this.locationSkinMethod = this.Y("getLocationSkin", true, MappedClasses.zC, new Class[]{});
            }
            if (ForgeVersion.MC_1_21_10.d()) {
                this.clientAvatarStateField = this.J("clientAvatarState", true, MappedClasses.zT);
            }
            return;
        }
        if (ForgeVersion.MC_1_21_10.d()) {
            this.locationSkinMethod = this.registerInstanceMethodForOwner(
                    MappedClasses.lB, "getSkin", true, MappedClasses.uZ, new Class[]{});
        }
        this.locationSkinMethod = this.Y("getLocationSkin", true, MappedClasses.zC, new Class[]{});
        if (ForgeVersion.MC_1_21_10.d()) {
            this.clientAvatarStateField = this.J("clientAvatarState", true, MappedClasses.zT);
        }
    }

    public Object getLocationSkin(Object playerHandle) {
        return this.locationSkinMethod.invokeObject(playerHandle, new Object[0]);
    }
}
