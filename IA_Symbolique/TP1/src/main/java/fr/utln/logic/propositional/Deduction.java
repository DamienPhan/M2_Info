package fr.utln.logic.propositional;

import fr.utln.logic.propositional.connector.Not;
import fr.utln.logic.propositional.tableau.Tableau;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Déduction H1, ..., Hn ⊢ G.
 */
public class Deduction {
    private final List<Formula> hypotheses;
    private final Formula conclusion;

    public Deduction(List<Formula> hypotheses, Formula conclusion) {
        this.hypotheses = List.copyOf(hypotheses);
        this.conclusion = Objects.requireNonNull(conclusion);
    }

    public List<Formula> getHypotheses() {
        return hypotheses;
    }

    public Formula getConclusion() {
        return conclusion;
    }

    /**
     * Retourne l'ensemble des variables apparaissant dans les hypothèses et la conclusion.
     */
    public VariableSet getVariables() {
        VariableSet set = new VariableSet();
        for (Formula h : hypotheses) {
            h.getVariables().getVariables().forEach(set::addVariable);
        }
        conclusion.getVariables().getVariables().forEach(set::addVariable);
        return set;
    }

    /**
     * Prouve la déduction par la méthode des tableaux : H1, ..., Hn ⊢ G est prouvée
     * si le tableau construit sur H1, ..., Hn, ¬G est fermé.
     */
    public boolean isProved() {
        return Tableau.isClosed(refutationSet());
    }

    /**
     * Retourne une interprétation rendant toutes les hypothèses vraies et la conclusion
     * fausse (issue d'une branche ouverte du tableau), ou null si la déduction est prouvée.
     */
    public Interpretation getCounterModel() {
        Interpretation branch = Tableau.findOpenBranch(refutationSet());
        if (branch == null) {
            return null;
        }
        // Les variables absentes de la branche peuvent prendre n'importe quelle valeur
        Interpretation model = new Interpretation();
        for (Var v : getVariables().getVariables()) {
            model.set(v, branch.contains(v) && branch.get(v));
        }
        return model;
    }

    private List<Formula> refutationSet() {
        List<Formula> formulas = new ArrayList<>(hypotheses);
        formulas.add(new Not(conclusion));
        return formulas;
    }

    public static Deduction readFromLatex(String latex) {
        return new LatexFormulaParser(latex).parseDeduction();
    }

    @Override
    public String toString() {
        String h = hypotheses.stream().map(Formula::toString).collect(Collectors.joining(", "));
        return (h.isEmpty() ? "" : h + " ") + "|- " + conclusion;
    }
}
