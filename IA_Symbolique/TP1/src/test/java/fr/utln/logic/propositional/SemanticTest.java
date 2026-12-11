package fr.utln.logic.propositional;

import fr.utln.logic.propositional.connector.And;
import fr.utln.logic.propositional.connector.Not;
import fr.utln.logic.propositional.connector.Or;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.List;

import static fr.utln.logic.propositional.factory.FormulaFactory.*;
import static org.junit.jupiter.api.Assertions.*;

class SemanticTest {

    private static final String TP1_FORMULA =
            "(((\\neg a\\vee b)\\wedge (c \\rightarrow d))\\leftrightarrow (a\\vee d))";

    /* -------------------------------- Sémantique -------------------------------- */

    @Test
    void value() {
        Var a = var("a");
        Var b = var("b");
        Interpretation i = new Interpretation();
        i.set(a, true);
        i.set(b, false);
        assertTrue(a.value(i));
        assertFalse(not(a).value(i));
        assertFalse(and(a, b).value(i));
        assertTrue(or(a, b).value(i));
        assertFalse(imp(a, b).value(i));
        assertTrue(imp(b, a).value(i));
        assertFalse(equiv(a, b).value(i));
        assertTrue(equiv(b, b).value(i));
    }

    @Test
    void valueWithoutAssignmentFails() {
        assertThrows(IllegalStateException.class, () -> var("a").value(new Interpretation()));
    }

    @Test
    void getVariables() {
        VariableSet vars = Formula.readFromLatex(TP1_FORMULA).getVariables();
        assertEquals(4, vars.size());
        for (String name : List.of("a", "b", "c", "d")) {
            assertNotNull(vars.getVariable(name));
        }
    }

    @Test
    void getInterpretations() {
        VariableSet vars = new VariableSet();
        vars.addVariable("a");
        vars.addVariable("b");
        vars.addVariable("c");
        List<Interpretation> interpretations = vars.getInterpretations();
        assertEquals(8, interpretations.size());
        assertEquals(8, new HashSet<>(interpretations).size());
        assertEquals(1, new VariableSet().getInterpretations().size());
    }

    /* ----------------------------- Formes normales ----------------------------- */

    @ParameterizedTest
    @ValueSource(strings = {
            TP1_FORMULA,
            "a",
            "\\neg\\neg a",
            "\\neg (a \\leftrightarrow b)",
            "\\neg (a \\rightarrow (b \\vee \\neg c))",
            "(a \\wedge b) \\vee (c \\wedge d) \\vee (e \\wedge f)",
            "(a \\vee b) \\wedge (c \\vee d) \\wedge \\neg (e \\wedge f)",
            "(a \\leftrightarrow b) \\leftrightarrow (c \\leftrightarrow \\neg a)"
    })
    void normalForms(String latex) {
        Formula f = Formula.readFromLatex(latex);
        Formula nf = f.toNormalForm();
        Formula cnf = f.toCNF();
        Formula dnf = f.toDNF();

        assertTrue(isNNF(nf), "NNF: " + nf);
        assertTrue(isCNF(cnf), "CNF: " + cnf);
        assertTrue(isDNF(dnf), "DNF: " + dnf);

        for (Interpretation i : f.getVariables().getInterpretations()) {
            assertEquals(f.value(i), nf.value(i), "NNF " + i);
            assertEquals(f.value(i), cnf.value(i), "CNF " + i);
            assertEquals(f.value(i), dnf.value(i), "DNF " + i);
        }
    }

    @Test
    void normalFormsExamples() {
        assertEquals("(!a | b)", Formula.readFromLatex("a \\rightarrow b").toNormalForm().toString());
        assertEquals("(!a & !b)", Formula.readFromLatex("\\neg (a \\vee b)").toNormalForm().toString());
        assertEquals("((a | b) & (a | c))", Formula.readFromLatex("a \\vee (b \\wedge c)").toCNF().toString());
        assertEquals("((a & b) | (a & c))", Formula.readFromLatex("a \\wedge (b \\vee c)").toDNF().toString());
    }

    private static boolean isLiteral(Formula f) {
        return f instanceof Var || (f instanceof Not n && n.getOperand() instanceof Var);
    }

    private static boolean isNNF(Formula f) {
        return switch (f) {
            case And a -> isNNF(a.getOperandLeft()) && isNNF(a.getOperandRight());
            case Or o -> isNNF(o.getOperandLeft()) && isNNF(o.getOperandRight());
            default -> isLiteral(f);
        };
    }

    private static boolean isClause(Formula f) {
        return f instanceof Or o ? isClause(o.getOperandLeft()) && isClause(o.getOperandRight()) : isLiteral(f);
    }

    private static boolean isCNF(Formula f) {
        return f instanceof And a ? isCNF(a.getOperandLeft()) && isCNF(a.getOperandRight()) : isClause(f);
    }

    private static boolean isCube(Formula f) {
        return f instanceof And a ? isCube(a.getOperandLeft()) && isCube(a.getOperandRight()) : isLiteral(f);
    }

    private static boolean isDNF(Formula f) {
        return f instanceof Or o ? isDNF(o.getOperandLeft()) && isDNF(o.getOperandRight()) : isCube(f);
    }

    /* -------------------------------- Déductions -------------------------------- */

    @Test
    void readDeduction() {
        Deduction d = Deduction.readFromLatex("$a \\vee b, a \\vdash a \\rightarrow b$");
        assertEquals(2, d.getHypotheses().size());
        assertEquals("(a | b)", d.getHypotheses().get(0).toString());
        assertEquals("a", d.getHypotheses().get(1).toString());
        assertEquals("(a -> b)", d.getConclusion().toString());
        assertEquals("(a | b), a |- (a -> b)", d.toString());

        Deduction noDollar = Deduction.readFromLatex("a \\vee b, a \\vdash a \\rightarrow b");
        assertEquals(d.toString(), noDollar.toString());

        Deduction noHypothesis = Deduction.readFromLatex("\\vdash a \\vee \\neg a");
        assertTrue(noHypothesis.getHypotheses().isEmpty());
    }

    @Test
    void readDeductionRejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> Deduction.readFromLatex("a, b"));
        assertThrows(IllegalArgumentException.class, () -> Deduction.readFromLatex("a \\vdash"));
        assertThrows(IllegalArgumentException.class, () -> Deduction.readFromLatex("a \\vdash b \\vdash c"));
        assertThrows(IllegalArgumentException.class, () -> Deduction.readFromLatex("a, \\vdash b"));
        assertThrows(IllegalArgumentException.class, () -> Formula.readFromLatex("a \\vdash b"));
        assertThrows(IllegalArgumentException.class, () -> Formula.readFromLatex("a, b"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "((p \\rightarrow r) \\wedge (q \\leftrightarrow s) \\wedge (r \\leftrightarrow q) \\wedge p) \\vdash s",
            "a, a \\rightarrow b \\vdash b",
            "(p \\rightarrow r) \\wedge p \\vdash r",
            "\\vdash a \\vee \\neg a",
            "a \\wedge \\neg a \\vdash b",
            "a \\rightarrow b, b \\rightarrow c \\vdash a \\rightarrow c",
            "a \\vee b, \\neg a \\vdash b",
            "\\vdash (a \\rightarrow b) \\leftrightarrow (\\neg b \\rightarrow \\neg a)",
            "\\neg (a \\wedge b) \\vdash \\neg a \\vee \\neg b"
    })
    void provedDeductions(String latex) {
        Deduction d = Deduction.readFromLatex(latex);
        assertTrue(d.isProved(), d.toString());
        assertNull(d.getCounterModel());
        assertTrue(isValid(d));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "a \\vee b, a \\vdash a \\rightarrow b",
            "((p \\rightarrow r) \\wedge (q \\leftrightarrow s) \\wedge (r \\leftrightarrow p) \\wedge p) \\vdash s",
            "a \\rightarrow b, b \\vdash a",
            "\\vdash a",
            "\\neg (a \\leftrightarrow b) \\vdash a"
    })
    void unprovedDeductions(String latex) {
        Deduction d = Deduction.readFromLatex(latex);
        assertFalse(d.isProved(), d.toString());
        assertFalse(isValid(d));

        // Le contre-modèle rend les hypothèses vraies et la conclusion fausse
        Interpretation counterModel = d.getCounterModel();
        assertNotNull(counterModel);
        for (Formula h : d.getHypotheses()) {
            assertTrue(h.value(counterModel), h + " in " + counterModel);
        }
        assertFalse(d.getConclusion().value(counterModel));
    }

    /**
     * L'énoncé du TP 2 écrit (r <-> p) là où le cours utilise (r <-> q) : cette version n'est pas valide.
     */
    @Test
    void subjectExampleCounterModel() {
        Deduction d = Deduction.readFromLatex(
                "((p \\rightarrow r) \\wedge (q \\leftrightarrow s) \\wedge (r \\leftrightarrow p) \\wedge p) \\vdash s");
        Interpretation m = d.getCounterModel();
        VariableSet vars = d.getVariables();
        assertTrue(m.get(vars.getVariable("p")));
        assertTrue(m.get(vars.getVariable("r")));
        assertFalse(m.get(vars.getVariable("q")));
        assertFalse(m.get(vars.getVariable("s")));
    }

    /**
     * Validité sémantique par table de vérité : toute interprétation rendant
     * les hypothèses vraies rend la conclusion vraie.
     */
    private static boolean isValid(Deduction d) {
        for (Interpretation i : d.getVariables().getInterpretations()) {
            boolean hypothesesTrue = d.getHypotheses().stream().allMatch(h -> h.value(i));
            if (hypothesesTrue && !d.getConclusion().value(i)) {
                return false;
            }
        }
        return true;
    }
}
