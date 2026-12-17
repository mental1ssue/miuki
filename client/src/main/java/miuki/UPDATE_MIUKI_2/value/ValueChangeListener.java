package miuki.su.value;

import miuki.su.value.Value;

public interface ValueChangeListener<V extends Value<?, V>> {
    public void onValueChanged(V value);
}
