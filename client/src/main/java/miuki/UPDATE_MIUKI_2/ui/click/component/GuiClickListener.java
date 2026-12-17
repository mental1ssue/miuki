package miuki.su.ui.click.component;

public interface GuiClickListener {
    public void onPrimaryClick();

    default public void onSecondaryClick() {
    }
}
