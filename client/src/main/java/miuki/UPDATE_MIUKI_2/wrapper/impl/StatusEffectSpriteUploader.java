package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MStatusEffectSpriteUploader;
import miuki.su.wrapper.Wrapper;

public class StatusEffectSpriteUploader
extends Wrapper {
    public StatusEffectSpriteUploader(Object handle) {
        super(handle);
    }

    public TextureAtlasSprite getSprite(StatusEffect statusEffect) {
        return new TextureAtlasSprite(MStatusEffectSpriteUploader.getSprite(StatusEffectSpriteUploader.vapeInstance.getMappingsMapperCompat().statusEffectSpriteUploader, this.I, statusEffect.getObject()));
    }

    public TextureAtlasSprite getSprite(Holder holder) {
        return new TextureAtlasSprite(MStatusEffectSpriteUploader.getSprite(StatusEffectSpriteUploader.vapeInstance.getMappingsMapperCompat().statusEffectSpriteUploader, this.I, holder.getObject()));
    }

    public static StatusEffectSpriteUploader getPotionSprites() {
        Object uploaderHandle = MStatusEffectSpriteUploader.getPotionSprites(StatusEffectSpriteUploader.vapeInstance.getMappingsMapperCompat().statusEffectSpriteUploader, Minecraft.i());
        return new StatusEffectSpriteUploader(uploaderHandle);
    }
}
