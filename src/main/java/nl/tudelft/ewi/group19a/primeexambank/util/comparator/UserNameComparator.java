package nl.tudelft.ewi.group19a.primeexambank.util.comparator;

import java.util.Comparator;
import nl.tudelft.ewi.group19a.primeexambank.models.User;

public class UserNameComparator implements Comparator<User> {

    @Override
    public int compare(User u1, User u2) {
        return u1.getName().compareTo(u2.getName());
    }
}
