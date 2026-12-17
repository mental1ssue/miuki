package miuki.su.runtime.model;

import miuki.su.runtime.model.DetachedStringTreeEntry;
import miuki.su.runtime.model.DetachedStringTreeNode;
import java.util.List;

class DetachedStringTreeListEntry
extends DetachedStringTreeEntry {
    final DetachedStringTreeNode listOwnerNode;
    List<String> values;

    DetachedStringTreeListEntry(DetachedStringTreeNode ownerNode) {
        super(ownerNode);
        this.listOwnerNode = ownerNode;
    }
}
