package miuki.su.utils;

import miuki.su.unmap.INamed;
import java.util.Comparator;

public final class NameComparator
implements Comparator<INamed> {
    @Override
    public int compare(INamed iNamed, INamed iNamed2) {
        return iNamed.getName().compareTo(iNamed2.getName());
    }
}

