package fr.utln.logic.propositional.factory;

import fr.utln.logic.propositional.Formula;
import fr.utln.logic.propositional.Var;
import fr.utln.logic.propositional.VarImpl;
import fr.utln.logic.propositional.connector.And;
import fr.utln.logic.propositional.connector.Equiv;
import fr.utln.logic.propositional.connector.Imp;
import fr.utln.logic.propositional.connector.Not;
import fr.utln.logic.propositional.connector.Or;

public final class FormulaFactory {

    private FormulaFactory() {
    }

    public static Var var(String name) {
        return new VarImpl(name);
    }

    public static Not not(Formula f) {
        return new Not(f);
    }

    public static And and(Formula a, Formula b) {
        return new And(a, b);
    }

    public static Or or(Formula a, Formula b) {
        return new Or(a, b);
    }

    public static Imp imp(Formula a, Formula b) {
        return new Imp(a, b);
    }

    public static Equiv equiv(Formula a, Formula b) {
        return new Equiv(a, b);
    }
}
