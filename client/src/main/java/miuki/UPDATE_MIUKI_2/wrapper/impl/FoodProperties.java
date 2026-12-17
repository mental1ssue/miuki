package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class FoodProperties
extends Wrapper {
    public FoodProperties(Object wrappedObject) {
        super(wrappedObject);
    }

    public boolean canAlwaysEat() {
        return FoodProperties.vapeInstance.getMappingsMapperCompat().foodProperties.canAlwaysEat(this.getObject());
    }

    public int getNutrition() {
        return FoodProperties.vapeInstance.getMappingsMapperCompat().foodProperties.getNutrition(this.getObject());
    }

    public float getSaturation() {
        return FoodProperties.vapeInstance.getMappingsMapperCompat().foodProperties.getSaturation(this.getObject());
    }
}
