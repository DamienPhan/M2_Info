package fr.utln.logic.propositional.connector;

import fr.utln.logic.propositional.Formula;
import fr.utln.logic.propositional.Interpretation;

public class Equiv implements BinaryConnector {
    private final Formula[] formulas;

    public Equiv(Formula left, Formula right) {
        this.formulas = new Formula[]{left, right};
    }

    @Override
    public Formula getOperandLeft() {
        return formulas[LEFT];
    }

    @Override
    public Formula getOperandRight() {
        return formulas[RIGHT];
    }

    @Override
    public Formula[] getOperands() {
        return formulas.clone();
    }

    @Override
    public String toString() {
        return "(" + getOperandLeft() + " <-> " + getOperandRight() + ")";
    }

    @Override
    public String toHTML() {
        return "(" + getOperandLeft().toHTML() + " &leftrightarrow; " + getOperandRight().toHTML() + ")";
    }

    @Override
    public boolean value(Interpretation i) {
        return getOperandLeft().value(i) == getOperandRight().value(i);
    }
}
