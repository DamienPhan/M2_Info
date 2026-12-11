package fr.utln.logic.propositional.connector;

import fr.utln.logic.propositional.Formula;

public interface BinaryConnector extends Connector {
    public static final int LEFT = 0;
    public static final int RIGHT = 1;

    public Formula getOperandLeft();
    public Formula getOperandRight();

}
