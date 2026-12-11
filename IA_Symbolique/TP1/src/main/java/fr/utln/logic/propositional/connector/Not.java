package fr.utln.logic.propositional.connector;

import fr.utln.logic.propositional.Formula;
import fr.utln.logic.propositional.Interpretation;

public class Not implements UnaryConnector{
    private final Formula operand;

    public Not(Formula operand) {
        this.operand = operand;
    }

    @Override
    public Formula[] getOperands() {
        return new Formula[]{operand};
    }

    @Override
    public Formula getOperand() {
        return operand;
    }

    @Override
    public String toString() {
        return "!" + operand;
    }

    @Override
    public String toHTML() {
        return "&not;" + operand.toHTML();
    }

    @Override
    public boolean value(Interpretation i) {
        return !operand.value(i);
    }
}
