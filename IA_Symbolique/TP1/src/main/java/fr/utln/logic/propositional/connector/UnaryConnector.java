package fr.utln.logic.propositional.connector;

import fr.utln.logic.propositional.Formula;

public interface UnaryConnector extends Connector {
    public Formula getOperand();
}
