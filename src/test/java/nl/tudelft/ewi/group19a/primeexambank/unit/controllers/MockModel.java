package nl.tudelft.ewi.group19a.primeexambank.unit.controllers;

import org.springframework.ui.Model;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class MockModel implements Model {

    Map<String, Object> model = new HashMap<String, Object>();

    public MockModel() {
        this.model = new HashMap<>();
    }

    /**
     * Adds the object to the map
     *
     * @param attributeName - Key name
     * @param attributeValue - Value object
     * @return - the model (Omitted in tests)
     */
    @Override
    public Model addAttribute(String attributeName, Object attributeValue) {
        model.put(attributeName, attributeValue);
        return this;
    }

    /**
     * UNUSED
     *
     * @param attributeValue - value Object
     * @return - the model
     */
    @Override
    public Model addAttribute(Object attributeValue) {
        return this;
    }

    /**
     * UNUSED
     *
     * @param attributeValues - value Object
     * @return - the model
     */
    @Override
    public Model addAllAttributes(Collection<?> attributeValues) {
        return this;
    }

    /**
     * UNUSED
     *
     * @param attributes - map of attributes
     * @return - the model
     */
    @Override
    public Model addAllAttributes(Map<String, ?> attributes) {
        return this;
    }

    /**
     * UNUSED
     *
     * @param attributes - map of attributes
     * @return - the model
     */
    @Override
    public Model mergeAttributes(Map<String, ?> attributes) {
        return this;
    }

    /**
     * Used
     *
     * @param attributeName - name of the attribute (Key)
     * @return true if there is an object with the given key, false otherwise
     */
    @Override
    public boolean containsAttribute(String attributeName) {
        return model.containsKey(attributeName);
    }

    /**
     * Used - gets the object with the given name
     *
     * @param attributeName - name of the object in the model
     * @return - the object
     */
    @Override
    public Object getAttribute(String attributeName) {
        return model.get(attributeName);
    }

    /**
     * UNUSED
     *
     * @return - empty map
     */
    @Override
    public Map<String, Object> asMap() {
        return Map.of();
    }
}
