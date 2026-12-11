package fr.utln.logic.propositional;

import fr.utln.logic.propositional.connector.Connector;
import fr.utln.logic.propositional.normal.NormalForms;

public interface Formula {
    String toHTML();

    /**
     * Calcule la valeur de vérité de la formule pour l'interprétation i.
     */
    boolean value(Interpretation i);

    /**
     * Retourne l'ensemble des variables apparaissant dans la formule.
     */
    default VariableSet getVariables() {
        VariableSet set = new VariableSet();
        collectVariables(this, set);
        return set;
    }

    private static void collectVariables(Formula f, VariableSet set) {
        if (f instanceof Var v) {
            set.addVariable(v);
        } else if (f instanceof Connector c) {
            for (Formula operand : c.getOperands()) {
                collectVariables(operand, set);
            }
        }
    }

    /**
     * Forme normale (négative) : sans implication ni équivalence, les négations
     * ne portant que sur des variables.
     */
    default Formula toNormalForm() {
        return NormalForms.toNormalForm(this);
    }

    default Formula toCNF() {
        return NormalForms.toCNF(this);
    }

    default Formula toDNF() {
        return NormalForms.toDNF(this);
    }

    static Formula readFromLatex(String latex) {
        return new LatexFormulaParser(latex).parseFormula();
    }
}
