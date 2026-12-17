package miuki.su.module.control;

import miuki.su.event.impl.SyntheticAttackRequestEvent;

public class SyntheticAttackCancellationAdapter
implements AttackCancellationAdapter {
    private final SyntheticAttackRequestEvent attackRequestEvent;

    @Override
    public void setCancelled(boolean cancelled) {
        this.attackRequestEvent.setCancelled(cancelled);
    }

    public SyntheticAttackCancellationAdapter(SyntheticAttackRequestEvent attackRequestEvent) {
        this.attackRequestEvent = attackRequestEvent;
    }
}

