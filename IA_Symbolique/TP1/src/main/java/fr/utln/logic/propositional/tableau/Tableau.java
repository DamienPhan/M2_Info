package fr.utln.logic.propositional.tableau;

import fr.utln.logic.propositional.Formula;
import fr.utln.logic.propositional.Interpretation;
import fr.utln.logic.propositional.Var;
import fr.utln.logic.propositional.connector.And;
import fr.utln.logic.propositional.connector.Equiv;
import fr.utln.logic.propositional.connector.Imp;
import fr.utln.logic.propositional.connector.Not;
import fr.utln.logic.propositional.connector.Or;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static fr.utln.logic.propositional.factory.FormulaFactory.not;

/**
 * Méthode des tableaux sémantiques.
 * <p>
 * Un ensemble de formules est développé en branches à l'aide des règles :
 * <pre>
 *   α :  ¬¬A → A          A∧B → A, B        ¬(A∨B) → ¬A, ¬B      ¬(A→B) → A, ¬B
 *   β :  A∨B → A | B      ¬(A∧B) → ¬A | ¬B  A→B → ¬A | B
 *        A↔B → A, B | ¬A, ¬B                ¬(A↔B) → A, ¬B | ¬A, B
 * </pre>
 * Une branche est fermée lorsqu'elle contient une variable et sa négation.
 * Le tableau est fermé lorsque toutes ses branches sont fermées.
 */
public final class Tableau {

    private Tableau() {
    }

    /**
     * @return true si toutes les branches du tableau construit à partir des formules sont fermées
     * (l'ensemble de formules est insatisfiable).
     */
    public static boolean isClosed(List<Formula> formulas) {
        return findOpenBranch(formulas) == null;
    }

    /**
     * Développe le tableau et retourne les littéraux d'une branche ouverte sous la forme
     * d'une interprétation, ou null si toutes les branches sont fermées.
     * L'interprétation retournée ne contient que les variables apparaissant sur la branche.
     */
    public static Interpretation findOpenBranch(List<Formula> formulas) {
        Map<Var, Boolean> literals = expand(new ArrayList<>(formulas), new HashMap<>());
        if (literals == null) {
            return null;
        }
        Interpretation interpretation = new Interpretation();
        literals.forEach(interpretation::set);
        return interpretation;
    }

    /**
     * Développe une branche.
     *
     * @param pending  formules restant à traiter sur la branche
     * @param literals littéraux déjà présents sur la branche (variable → polarité)
     * @return les littéraux d'une branche ouverte, ou null si la branche se ferme
     */
    private static Map<Var, Boolean> expand(List<Formula> pending, Map<Var, Boolean> literals) {
        while (!pending.isEmpty()) {
            // Les littéraux et règles α sont appliqués avant les règles β
            int index = indexOfNonBranching(pending);
            if (index < 0) {
                return branch(pending, literals);
            }
            Formula f = pending.remove(index);
            switch (f) {
                case Var v -> {
                    if (!addLiteral(literals, v, true)) {
                        return null;
                    }
                }
                case Not n when n.getOperand() instanceof Var v -> {
                    if (!addLiteral(literals, v, false)) {
                        return null;
                    }
                }
                case Not n when n.getOperand() instanceof Not nn -> pending.add(nn.getOperand());
                case And a -> {
                    pending.add(a.getOperandLeft());
                    pending.add(a.getOperandRight());
                }
                case Not n when n.getOperand() instanceof Or o -> {
                    pending.add(not(o.getOperandLeft()));
                    pending.add(not(o.getOperandRight()));
                }
                case Not n when n.getOperand() instanceof Imp i -> {
                    pending.add(i.getOperandLeft());
                    pending.add(not(i.getOperandRight()));
                }
                default -> throw new IllegalStateException("Not an alpha formula: " + f);
            }
        }
        return literals;
    }

    /**
     * Applique une règle β à la première formule de la liste (qui n'en contient plus d'autres).
     */
    private static Map<Var, Boolean> branch(List<Formula> pending, Map<Var, Boolean> literals) {
        Formula f = pending.removeFirst();
        List<Formula> left = new ArrayList<>(pending);
        List<Formula> right = new ArrayList<>(pending);
        switch (f) {
            case Or o -> {
                left.add(o.getOperandLeft());
                right.add(o.getOperandRight());
            }
            case Imp i -> {
                left.add(not(i.getOperandLeft()));
                right.add(i.getOperandRight());
            }
            case Equiv e -> {
                left.add(e.getOperandLeft());
                left.add(e.getOperandRight());
                right.add(not(e.getOperandLeft()));
                right.add(not(e.getOperandRight()));
            }
            case Not n when n.getOperand() instanceof And a -> {
                left.add(not(a.getOperandLeft()));
                right.add(not(a.getOperandRight()));
            }
            case Not n when n.getOperand() instanceof Equiv e -> {
                left.add(e.getOperandLeft());
                left.add(not(e.getOperandRight()));
                right.add(not(e.getOperandLeft()));
                right.add(e.getOperandRight());
            }
            default -> throw new IllegalArgumentException("Unsupported formula: " + f);
        }
        Map<Var, Boolean> open = expand(left, new HashMap<>(literals));
        if (open != null) {
            return open;
        }
        return expand(right, new HashMap<>(literals));
    }

    private static int indexOfNonBranching(List<Formula> pending) {
        for (int i = 0; i < pending.size(); i++) {
            if (!isBeta(pending.get(i))) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isBeta(Formula f) {
        return f instanceof Or || f instanceof Imp || f instanceof Equiv
                || (f instanceof Not n && (n.getOperand() instanceof And || n.getOperand() instanceof Equiv));
    }

    /**
     * Ajoute un littéral sur la branche.
     *
     * @return false si le littéral contredit un littéral déjà présent (la branche est fermée)
     */
    private static boolean addLiteral(Map<Var, Boolean> literals, Var v, boolean polarity) {
        Boolean previous = literals.putIfAbsent(v, polarity);
        return previous == null || previous == polarity;
    }
}
