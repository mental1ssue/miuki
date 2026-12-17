package miuki.su.ui.click.component.value;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.value.ColorChannelSliderComponent;
import miuki.su.ui.click.component.value.ColorPaletteSliderComponent;

public class ColorPaletteRefreshClickListener
implements GuiClickListener {
    final ColorChannelSliderComponent channelSlider;
    final ColorPaletteSliderComponent paletteSlider;

    @Override
    public void onPrimaryClick() {
        this.paletteSlider.resetToMiddleColor();
    }

    public ColorPaletteRefreshClickListener(ColorChannelSliderComponent channelSlider, ColorPaletteSliderComponent paletteSlider) {
        this.channelSlider = channelSlider;
        this.paletteSlider = paletteSlider;
    }
}
