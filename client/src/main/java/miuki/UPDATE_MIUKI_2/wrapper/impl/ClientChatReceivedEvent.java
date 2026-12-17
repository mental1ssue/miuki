package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class ClientChatReceivedEvent
extends Wrapper {
    public ClientChatReceivedEvent(Object object) {
        super(object);
    }

    public ITextComponent P() {
        return new ITextComponent(ClientChatReceivedEvent.vapeInstance.getMappingsMapperCompat().qP.V(this.I));
    }

    public void t(ITextComponent iTextComponent) {
        ClientChatReceivedEvent.vapeInstance.getMappingsMapperCompat().qP.i(this.I, iTextComponent.getObject());
    }
}

