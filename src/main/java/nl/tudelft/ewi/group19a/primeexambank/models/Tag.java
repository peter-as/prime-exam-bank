package nl.tudelft.ewi.group19a.primeexambank.models;

import jakarta.persistence.*;
import org.hibernate.proxy.HibernateProxy;

import java.util.Objects;

@Entity
@Table(name = "tag")
public class Tag {

    @Id
    @Column(name = "tag_name", nullable = false)
    private String name;

    @Column(name = "colour", length = 6)
    private String colour;

    protected Tag() {}

    /**
     * Constructs a Tag object with specified tag ID, name and colour
     *
     * @param name      the name of the tag
     * @param colour    the colour of the tag as a hex string
     */
    public Tag(String name, String colour) {
        this.name = name;
        this.colour = colour;
    }

    /**
     * Retrieves the name of the tag
     *
     * @return  the name of the tag
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the tag
     *
     * @param name  the new name for this tag
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Retrieves the colour as a hex string for the tag
     *
     * @return  the colour as a hex string
     */
    public String getColour() {
        return colour;
    }

    /**
     * Sets a new colour to the tag
     *
     * @param colour    the new colour as hex string
     */
    public void setColour(String colour) {
        this.colour = colour;
    }

    /**
     * Equals method to determine whether an object is the same as this tag
     *
     * @param o the other object to compare to
     *
     * @return  true if the two objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> ooEffectiveClass = o instanceof HibernateProxy ? ((HibernateProxy) o)
                .getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this)
                .getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != ooEffectiveClass) return false;
        Tag tag = (Tag) o;
        return Objects.equals(getName(), tag.getName());
    }

    /**
     * Generates a hash value of this tag
     *
     * @return  the hash value of this tag
     */
    @Override
    public int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }

    /**
     * Generates a string of this tag
     *
     * @return  the string format of this tag
     */
    @Override
    public String toString() {
        return "Tag{" +
                "name='" + name + '\'' +
                ", colour='" + colour + '\'' +
                '}';
    }
}
