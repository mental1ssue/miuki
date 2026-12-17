package miuki.su.module.render.entity;

import miuki.su.event.EventHandler;
import miuki.su.event.EventListener;
import miuki.su.event.EventPriority;
import miuki.su.event.impl.EventPreTick;
import miuki.su.event.impl.EventWorldChange;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.render.entity.RenderEntityContext;
import miuki.su.module.render.entity.RenderEntityContextCache;
import miuki.su.wrapper.impl.Entity;
import miuki.su.wrapper.impl.EntityLivingBase;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.WorldClient;
import java.util.LinkedHashSet;

public class RenderEntityContextCacheListener
implements EventListener {
    private long tickCounter;

    @EventHandler
    public void onWorldChange(EventWorldChange event) {
        RenderEntityContextCache.clear();
    }

    @EventHandler(priority=EventPriority.LOWEST)
    public void onTick(EventPreTick event) {
        ++this.tickCounter;
        if (this.tickCounter % 10L == 0L) {
            RenderEntityContextCache.clearNameCaches();
        }
        EntityPlayerSP viewer = event.getThePlayer();
        if (viewer.isNull()) {
            return;
        }
        WorldClient world = event.getWorld();
        if (world.isNull()) {
            return;
        }
        LinkedHashSet<Integer> staleEntityIds = new LinkedHashSet<>();
        for (RenderEntityContext context : RenderEntityContextCache.getContexts()) {
            Entity entity = world.V(context.getEntityId());
            if (entity.isNull() || !entity.isInstance(MappedClasses.zm)) {
                staleEntityIds.add(context.getEntityId());
                continue;
            }
            EntityLivingBase livingEntity = new EntityLivingBase(entity.getObject());
            context.update(livingEntity, viewer);
        }
        for (Integer entityId : staleEntityIds) {
            RenderEntityContextCache.remove(entityId);
        }
    }

}

