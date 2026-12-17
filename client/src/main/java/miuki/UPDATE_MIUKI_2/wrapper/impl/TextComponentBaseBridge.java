package miuki.su.wrapper.impl;

import miuki.su.MiukiClient;
import miuki.su.unmap.TextComponentBase;
import miuki.su.wrapper.Wrapper;

import java.util.List;
import java.util.stream.Collectors;

public class TextComponentBaseBridge
extends ITextComponent {
    public TextComponentBaseBridge(Object handle) {
        super(handle);
    }

    public TextComponentBaseBridge setStyle(TextComponentBase style) {
        if (ForgeVersion.MC_1_20_6.v()) {
            MiukiClient.notifyNativeStackTrace();
            throw new UnsupportedOperationException("Unsupported");
        }
        return new TextComponentBaseBridge(TextComponentBaseBridge.vapeInstance.getMappings().mutableComponent.setStyle(this.getObject(), style.getObject()));
    }

    private static UnsupportedOperationException b(UnsupportedOperationException unsupportedOperationException) {
        return unsupportedOperationException;
    }

    public static TextComponentBaseBridge create(StringTextComponentBase contents, List<ITextComponent> siblings, TextComponentBase style) {
        if (ForgeVersion.MC_1_20_6.v()) {
            MiukiClient.notifyNativeStackTrace();
            throw new UnsupportedOperationException("Unsupported");
        }
        return new TextComponentBaseBridge(TextComponentBaseBridge.vapeInstance.getMappings().mutableComponent.create(contents.getObject(), siblings.stream().map(Wrapper::getObject).collect(Collectors.toList()), style.getObject()));
    }
}
