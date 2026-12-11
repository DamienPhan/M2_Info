package fr.utln.logic.propositional.normal;

import fr.utln.logic.propositional.Formula;
import fr.utln.logic.propositional.Var;
import fr.utln.logic.propositional.connector.And;
import fr.utln.logic.propositional.connector.Equiv;
import fr.utln.logic.propositional.connector.Imp;
import fr.utln.logic.propositional.connector.Not;
import fr.utln.logic.propositional.connector.Or;

import static fr.utln.logic.propositional.factory.FormulaFactory.*;

/**
 * Calcul des formes normales d'une formule propositionnelle.
 */
public final class NormalForms {

    private NormalForms() {
    }

    /**
     * Forme normale (négative) : élimine les implications et équivalences puis
     * pousse les négations jusqu'aux variables.
     */
    public static Formula toNormalForm(Formula f) {
        return switch (f) {
            case Var v -> v;
            case And a -> and(toNormalForm(a.getOperandLeft()), toNormalForm(a.getOperandRight()));
            case Or o -> or(toNormalForm(o.getOperandLeft()), toNormalForm(o.getOperandRight()));
            // A -> B  ≡  ¬A ∨ B
            case Imp i -> or(negate(i.getOperandLeft()), toNormalForm(i.getOperandRight()));
            // A <-> B  ≡  (¬A ∨ B) ∧ (¬B ∨ A)
            case Equiv e -> and(
                    or(negate(e.getOperandLeft()), toNormalForm(e.getOperandRight())),
                    or(negate(e.getOperandRight()), toNormalForm(e.getOperandLeft())));
            case Not n -> negate(n.getOperand());
            default -> throw new IllegalArgumentException("Unsupported formula: " + f);
        };
    }

    /**
     * Forme normale de ¬f.
     */
    private static Formula negate(Formula f) {
        return switch (f) {
            case Var v -> not(v);
            // ¬¬A ≡ A
            case Not n -> toNormalForm(n.getOperand());
            // ¬(A ∧ B) ≡ ¬A ∨ ¬B
            case And a -> or(negate(a.getOperandLeft()), negate(a.getOperandRight()));
            // ¬(A ∨ B) ≡ ¬A ∧ ¬B
            case Or o -> and(negate(o.getOperandLeft()), negate(o.getOperandRight()));
            // ¬(A -> B) ≡ A ∧ ¬B
            case Imp i -> and(toNormalForm(i.getOperandLeft()), negate(i.getOperandRight()));
            // ¬(A <-> B) ≡ (A ∧ ¬B) ∨ (¬A ∧ B)
            case Equiv e -> or(
                    and(toNormalForm(e.getOperandLeft()), negate(e.getOperandRight())),
                    and(negate(e.getOperandLeft()), toNormalForm(e.getOperandRight())));
            default -> throw new IllegalArgumentException("Unsupported formula: " + f);
        };
    }

    /**
     * Forme normale conjonctive : conjonction de disjonctions de littéraux.
     */
    public static Formula toCNF(Formula f) {
        return cnf(toNormalForm(f));
    }

    private static Formula cnf(Formula f) {
        return switch (f) {
            case And a -> and(cnf(a.getOperandLeft()), cnf(a.getOperandRight()));
            case Or o -> distributeOr(cnf(o.getOperandLeft()), cnf(o.getOperandRight()));
            default -> f; // littéral
        };
    }

    /**
     * Calcule a ∨ b en CNF, a et b étant eux-mêmes en CNF.
     */
    private static Formula distributeOr(Formula a, Formula b) {
        // (A1 ∧ A2) ∨ B ≡ (A1 ∨ B) ∧ (A2 ∨ B)
        if (a instanceof And conj) {
            return and(distributeOr(conj.getOperandLeft(), b), distributeOr(conj.getOperandRight(), b));
        }
        // A ∨ (B1 ∧ B2) ≡ (A ∨ B1) ∧ (A ∨ B2)
        if (b instanceof And conj) {
            return and(distributeOr(a, conj.getOperandLeft()), distributeOr(a, conj.getOperandRight()));
        }
        return or(a, b);
    }

    /**
     * Forme normale disjonctive : disjonction de conjonctions de littéraux.
     */
    public static Formula toDNF(Formula f) {
        return dnf(toNormalForm(f));
    }

    private static Formula dnf(Formula f) {
        return switch (f) {
            case Or o -> or(dnf(o.getOperandLeft()), dnf(o.getOperandRight()));
            case And a -> distributeAnd(dnf(a.getOperandLeft()), dnf(a.getOperandRight()));
            default -> f; // littéral
        };
    }

    /**
     * Calcule a ∧ b en DNF, a et b étant eux-mêmes en DNF.
     */
    private static Formula distributeAnd(Formula a, Formula b) {
        // (A1 ∨ A2) ∧ B ≡ (A1 ∧ B) ∨ (A2 ∧ B)
        if (a instanceof Or disj) {
            return or(distributeAnd(disj.getOperandLeft(), b), distributeAnd(disj.getOperandRight(), b));
        }
        // A ∧ (B1 ∨ B2) ≡ (A ∧ B1) ∨ (A ∧ B2)
        if (b instanceof Or disj) {
            return or(distributeAnd(a, disj.getOperandLeft()), distributeAnd(a, disj.getOperandRight()));
        }
        return and(a, b);
    }
}
