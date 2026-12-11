package fr.utln.logic.propositional;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Interprétation : associe une valeur de vérité à chaque variable propositionnelle.
 */
public class Interpretation {
    private final Map<Var, Boolean> values;

    public Interpretation() {
        this.values = new LinkedHashMap<>();
    }

    public void set(Var var, boolean value) {
        values.put(var, value);
    }

    public boolean get(Var var) {
        Boolean value = values.get(var);
        if (value == null) {
            throw new IllegalStateException("No value for variable " + var.getName());
        }
        return value;
    }

    public boolean contains(Var var) {
        return values.containsKey(var);
    }

    public Map<Var, Boolean> getValues() {
        return Collections.unmodifiableMap(values);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Interpretation other && values.equals(other.values);
    }

    @Override
    public int hashCode() {
        return values.hashCode();
    }

    @Override
    public String toString() {
        return values.toString();
    }
}
