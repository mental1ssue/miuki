package miuki.su.ui.click.frame.impl.profile;

import miuki.su.ui.click.component.PagedResultListComponent;

public class PublicProfileResultsListComponent
extends PagedResultListComponent {
    public PublicProfileResultsListComponent(double d, double d2) {
        super(d, d2);
        this.setLoadThreshold(6);
    }
}
