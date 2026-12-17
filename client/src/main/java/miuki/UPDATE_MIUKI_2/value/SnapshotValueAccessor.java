package miuki.su.value;

import miuki.su.value.Value;
import miuki.su.value.ValueAccessor;
import miuki.su.value.ValueSnapshot;

public class SnapshotValueAccessor<K, T extends Value<K, T>>
extends ValueAccessor {
    private final ValueSnapshot<T, K> snapshot;

    public Object getValue() {
        return this.snapshot.getValue();
    }

    public SnapshotValueAccessor(ValueSnapshot<T, K> valueSnapshot, Value<K, T> value) {
        super(value);
        this.snapshot = valueSnapshot;
    }

    public void setValue(Object value) {
        this.snapshot.setValue(value);
    }
}
