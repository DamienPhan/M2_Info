package fr.utln.logic.propositional;

import java.util.Objects;

public class VarImpl implements Var {
    private final String name;

    public VarImpl(String name) {
        this.name = Objects.requireNonNull(name);
    }

    @Override
    public String getName() {
        return this.name;
    }

    // Une variable est identifiée de façon unique par son nom
    @Override
    public boolean equals(Object o) {
        return o instanceof Var v && name.equals(v.getName());
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public String toHTML() {
        return name;
    }

    @Override
    public boolean value(Interpretation i) {
        return i.get(this);
    }
}
