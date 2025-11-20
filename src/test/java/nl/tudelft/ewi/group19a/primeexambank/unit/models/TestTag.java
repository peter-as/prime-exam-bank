package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import java.util.Objects;

public class TestTag extends Tag {
    public TestTag() {
        super();
    }

    public TestTag(String name, String colour) {
        super(name, colour);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tag tag = (Tag) o;
        return Objects.equals(getName(), tag.getName()) &&
                Objects.equals(getColour(), tag.getColour());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getColour());
    }
}
