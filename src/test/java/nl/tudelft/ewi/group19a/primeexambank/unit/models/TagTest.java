package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class TagTest {
    @Test
    public void constructorTest() {
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("CSE2000", "fac4ed");
        assertEquals(tag1, tag2);

        Tag tag3 = new TestTag();
        Tag tag4 = new TestTag();
        assertEquals(tag3, tag4);

        assertEquals("Tag{name='CSE2000', colour='fac4ed'}", tag1.toString());

        Tag tag5 = new Tag("CSE2000", "fac4ed");
        Tag tag6 = new Tag("CSE2000", "fac4ed");
        assertEquals(tag5, tag6);
    }

    @Test
    public void hashTest() {
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("CSE2000", "fac4ed");
        assertEquals(tag1.hashCode(), tag2.hashCode());

        Tag tag3 = new Tag("CSE2000", "fac4ed");
        Tag tag4 = new Tag("CSE2000", "fac4ed");
        assertEquals(tag3.hashCode(), tag4.hashCode());
    }

    @Test
    public void setterTest() {
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag(null, null);
        tag2.setName("CSE2000");
        tag2.setColour("fac4ed");
        assertEquals(tag1, tag2);
    }

    @Test
    public void getterTest() {
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag(tag1.getName(), tag1.getColour());
        assertEquals(tag1, tag2);
    }
}
