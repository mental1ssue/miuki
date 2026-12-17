package miuki.su.module.blatant;

import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPrePlayerTick;
import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.value.NumberValue;
import miuki.su.value.RandomValue;

public class OmniSprint
extends Mod {
    private final RandomValue rate = RandomValue.create(this, "Rate", "#.#", "", 0.0, 1.0, 3.0, 10.0);
    private final NumberValue rateChange = NumberValue.create(this, "Rate Change", "#.#", "", 0.0, 1.0, 5.0);
    private float currentRate;
    private long lastUpdateTime;

    @EventHandler
    public void onTick(EventPrePlayerTick eventPrePlayerTick) {
    }

    public OmniSprint() {
        super("OmniSprint", -256, Category.OTHER);
        this.addValue(this.rate, this.rateChange);
    }
}

