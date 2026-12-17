package miuki.su.event.impl;

import miuki.su.event.impl.EventAttackBase;

public class EventPreAttack
extends EventAttackBase {
    @Override
    public boolean fire() {
        return super.fire();
    }

    public EventPreAttack(Object targetHandle) {
        super(targetHandle);
    }
}
