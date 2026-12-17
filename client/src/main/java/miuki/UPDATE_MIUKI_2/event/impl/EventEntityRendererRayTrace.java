package miuki.su.event.impl;

import miuki.su.Vape;
import miuki.su.event.Event;
import miuki.su.event.EventListeners;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.blatant.BlockIn;
import miuki.su.module.blatant.Scaffold;
import miuki.su.module.none.MouseDelayFix;
import miuki.su.module.utility.Clutch;

public class EventEntityRendererRayTrace
extends Event {
    private static Clutch clutch;
    private static final EventListeners EVENT_LISTENERS;
    private final float partialTicks;
    private static BlockIn blockIn;
    private final Object entityHandle;
    private static MouseDelayFix mouseDelayFix;
    private static Scaffold scaffold;

    public EventEntityRendererRayTrace(Object entityHandle, float partialTicks) {
        this.entityHandle = entityHandle;
        this.partialTicks = partialTicks;
    }

    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }

    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }

    @Override
    public boolean fire() {
        if (mouseDelayFix == null) {
            mouseDelayFix = Vape.INSTANCE.getModManager().getMod(MouseDelayFix.class);
            scaffold = Vape.INSTANCE.getModManager().getMod(Scaffold.class);
            clutch = Vape.INSTANCE.getModManager().getMod(Clutch.class);
            blockIn = Vape.INSTANCE.getModManager().getMod(BlockIn.class);
        }
        if (!mouseDelayFix.boolean_r() && !scaffold.boolean_r()) {
            if (!blockIn.boolean_r()) {
                if (!clutch.boolean_r()) {
                    return false;
                }
            }
        }
        return MappedClasses.z5.isInstance(this.entityHandle);
    }

    public Object getVec() {
        return Vape.INSTANCE.getMappingsMapperCompat().Rr.jL.invokeNativeBridge(this.entityHandle, Float.valueOf(this.partialTicks));
    }


    static {
        EVENT_LISTENERS = new EventListeners();
    }
}

