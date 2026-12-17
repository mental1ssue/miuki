package miuki.su.value;

import miuki.su.mapping.MappedClasses;
import miuki.su.value.AbstractListValueSuggestionProvider;
import miuki.su.wrapper.impl.EntityPlayer;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.WorldClient;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.UnmodifiableView;

public class PlayerNameSuggestionProvider
extends AbstractListValueSuggestionProvider {

    @Override
    public @UnmodifiableView List<String> getValues() {
        ArrayList<String> playerNames = new ArrayList<String>();
        WorldClient world = Minecraft.theWorld();
        if (world.isNull()) {
            return playerNames;
        }
        for (Object entity : world.X()) {
            if (!MappedClasses.Yl.isInstance(entity)) continue;
            EntityPlayer player = new EntityPlayer(entity);
            playerNames.add(player.getName());
        }
        return playerNames;
    }
}

