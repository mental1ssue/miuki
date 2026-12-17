package miuki.su.ui.click.component.value;

public interface BooleanStateAdapter<T> {
    public T setReadOnly(boolean readOnly);

    public boolean isReadOnly();
}
