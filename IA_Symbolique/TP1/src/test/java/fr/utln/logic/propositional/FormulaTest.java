package fr.utln.logic.propositional;

import org.junit.jupiter.api.Test;

import static fr.utln.logic.propositional.factory.FormulaFactory.*;
import static org.junit.jupiter.api.Assertions.*;

class FormulaTest {

    private static final String EXPECTED = "(((!a | b) & (c -> d)) <-> (a | d))";

    private static Formula example() {
        return equiv(and(or(not(var("a")), var("b")), imp(var("c"), var("d"))), or(var("a"), var("d")));
    }

    @Test
    void toStringUsesTextualNotation() {
        assertEquals(EXPECTED, example().toString());
    }

    @Test
    void toHtmlUsesEntities() {
        assertEquals("(((&not;a &vee; b) &wedge; (c &rightarrow; d)) &leftrightarrow; (a &vee; d))",
                example().toHTML());
    }

    @Test
    void readFromLatexWithEmptyGroups() {
        Formula f = Formula.readFromLatex(
                "(((\\neg{}a\\vee{}b)\\wedge{}(c\\rightarrow{}d))\\leftrightarrow{}(a\\vee{}d))");
        assertEquals(EXPECTED, f.toString());
    }

    @Test
    void readFromLatexWithSpaces() {
        Formula f = Formula.readFromLatex(
                "(((\\neg a\\vee b)\\wedge (c \\rightarrow d))\\leftrightarrow (a\\vee d))");
        assertEquals(EXPECTED, f.toString());
    }

    @Test
    void readFromLatexRespectsPriorities() {
        assertEquals("((!a | (b & c)) -> d)",
                Formula.readFromLatex("\\neg a \\vee b \\wedge c \\rightarrow d").toString());
    }

    @Test
    void readFromLatexRespectsAssociativity() {
        assertEquals("(a -> (b -> c))", Formula.readFromLatex("a \\rightarrow b \\rightarrow c").toString());
        assertEquals("((a & b) & c)", Formula.readFromLatex("a \\wedge b \\wedge c").toString());
        assertEquals("((a <-> b) <-> c)",
                Formula.readFromLatex("a \\leftrightarrow b \\leftrightarrow c").toString());
        assertEquals("!!a", Formula.readFromLatex("\\neg\\neg a").toString());
    }

    @Test
    void readFromLatexRejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> Formula.readFromLatex("a b"));
        assertThrows(IllegalArgumentException.class, () -> Formula.readFromLatex("(a \\wedge b"));
        assertThrows(IllegalArgumentException.class, () -> Formula.readFromLatex("a \\wedge"));
        assertThrows(IllegalArgumentException.class, () -> Formula.readFromLatex("a \\foo b"));
        assertThrows(IllegalArgumentException.class, () -> Formula.readFromLatex(""));
    }

    @Test
    void readFromLatexSharesVariables() {
        Formula f = Formula.readFromLatex("a \\wedge a");
        var and = (fr.utln.logic.propositional.connector.And) f;
        assertSame(and.getOperandLeft(), and.getOperandRight());
    }

    @Test
    void variableSet() {
        VariableSet set = new VariableSet();
        assertTrue(set.addVariable("a"));
        assertFalse(set.addVariable("a"));
        Var a = set.getVariable("a");
        assertEquals("a", a.getName());
        assertSame(a, set.getOrAddVariable("a"));
        assertNull(set.getVariable("b"));
        Var b = set.getOrAddVariable("b");
        assertSame(b, set.getVariable("b"));
        assertSame(a, set.removeVariable("a"));
        assertNull(set.removeVariable("a"));
        set.clearVariable();
        assertNull(set.getVariable("b"));
    }
}
