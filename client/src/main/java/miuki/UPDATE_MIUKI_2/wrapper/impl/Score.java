package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MScore;
import miuki.su.wrapper.Wrapper;

public class Score
extends Wrapper {
    public Score(Object object) {
        super(object);
    }

    public String getOwner() {
        return MScore.getOwner(Score.vapeInstance.getMappingsMapperCompat().score, this.I);
    }

    public int getScore() {
        return MScore.getScore(Score.vapeInstance.getMappingsMapperCompat().score, this.I);
    }
}
