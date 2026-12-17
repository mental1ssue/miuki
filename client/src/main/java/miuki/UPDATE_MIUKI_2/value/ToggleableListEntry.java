package miuki.su.value;

public interface ToggleableListEntry {
    public void toggleEnabled();

    public boolean isEnabled();

    public void setEnabled(boolean enabled);
}
