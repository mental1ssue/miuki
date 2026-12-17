package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MGlyphProvider;
import miuki.su.wrapper.Wrapper;

public class GlyphProvider
extends Wrapper {
    public GlyphProvider(Object handle) {
        super(handle);
    }

    public FontGlyph getGlyph(int codePoint) {
        return new FontGlyph(MGlyphProvider.getGlyph(GlyphProvider.vapeInstance.getMappingsMapperCompat().glyphSource, this.I, codePoint));
    }
}
