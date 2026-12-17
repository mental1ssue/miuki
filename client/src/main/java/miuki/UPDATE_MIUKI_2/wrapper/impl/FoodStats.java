package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MFoodStats;
import miuki.su.wrapper.Wrapper;

public class FoodStats
extends Wrapper {
    public int getFoodLevel() {
        return MFoodStats.getFoodLevel(FoodStats.vapeInstance.getMappingsMapperCompat().DJ, this.I);
    }

    public FoodStats(Object wrappedObject) {
        super(wrappedObject);
    }
}
