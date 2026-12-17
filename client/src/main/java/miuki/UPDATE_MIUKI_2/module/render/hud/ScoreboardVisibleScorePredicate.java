package miuki.su.module.render.hud;

import com.google.common.base.Predicate;
import miuki.su.module.render.hud.ScoreboardHudModule;
import miuki.su.wrapper.impl.Score;

class ScoreboardVisibleScorePredicate
implements Predicate<Score> {
    @Override
    public boolean apply(Score score) {
        return score.getOwner() != null && !score.getOwner().startsWith("#");
    }

    ScoreboardVisibleScorePredicate() {
    }
}
