package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MTeam;
import miuki.su.wrapper.Wrapper;

public class Team
extends Wrapper {
    public boolean isSameTeam(Team team) {
        return MTeam.isSameTeam(Team.vapeInstance.getMappingsMapperCompat().qW, this.I, team.getObject());
    }

    public Team(Object wrappedObject) {
        super(wrappedObject);
    }
}
