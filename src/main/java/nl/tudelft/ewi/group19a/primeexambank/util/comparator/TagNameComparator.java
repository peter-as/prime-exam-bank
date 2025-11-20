package nl.tudelft.ewi.group19a.primeexambank.util.comparator;

import java.util.Comparator;
import nl.tudelft.ewi.group19a.primeexambank.models.Tag;

public class TagNameComparator implements Comparator<Tag> {

    @Override
    public int compare(Tag t1, Tag t2) {
        return t1.getName().compareTo(t2.getName());
    }
}
