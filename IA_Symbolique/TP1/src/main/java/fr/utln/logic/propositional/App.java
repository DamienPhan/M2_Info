package fr.utln.logic.propositional;

import static fr.utln.logic.propositional.factory.FormulaFactory.*;

public class App
{
    public static void main( String[] args )
    {
        /* ---------------------------------- TP 1 ---------------------------------- */
        Formula f = equiv(and(or(not(var("a")), var("b")), imp(var("c"), var("d"))), or(var("a"), var("d")));
        System.out.println("F: " + f);
        System.out.println("F (HTML): " + f.toHTML());

        Formula h1 = Formula.readFromLatex("(((\\neg{}a\\vee{}b)\\wedge{}(c\\rightarrow{}d))\\leftrightarrow{}(a\\vee{}d))");
        System.out.println("H1: " + h1);

        Formula h2 = Formula.readFromLatex("(((\\neg a\\vee b)\\wedge (c \\rightarrow d))\\leftrightarrow (a\\vee d))");
        System.out.println("H2: " + h2);

        // Sans parenthèses : utilise les priorités et associativités des connecteurs
        Formula h3 = Formula.readFromLatex("\\neg a \\vee b \\wedge c \\rightarrow d \\rightarrow a \\leftrightarrow d");
        System.out.println("H3: " + h3);

        /* ---------------------------------- TP 2 ---------------------------------- */
        System.out.println();
        Formula g = Formula.readFromLatex("a \\rightarrow (b \\leftrightarrow \\neg c)");
        VariableSet vars = g.getVariables();
        System.out.println("Table de vérité de G: " + g);
        for (Interpretation i : vars.getInterpretations()) {
            System.out.println("  " + i + " -> " + g.value(i));
        }

        System.out.println();
        System.out.println("Forme normale de F: " + f.toNormalForm());
        System.out.println("CNF de F:           " + f.toCNF());
        System.out.println("DNF de F:           " + f.toDNF());

        System.out.println();
        printDeduction(Deduction.readFromLatex("$a \\vee b, a \\vdash a \\rightarrow b$"));
        printDeduction(Deduction.readFromLatex("$a, a \\rightarrow b \\vdash b$"));
        // Exemple du cours (tableau fermé)
        printDeduction(Deduction.readFromLatex(
                "$((p \\rightarrow r) \\wedge (q \\leftrightarrow s) \\wedge (r \\leftrightarrow q) \\wedge p) \\vdash s$"));
        // Version de l'énoncé du TP 2, avec (r <-> p) au lieu de (r <-> q) : non valide
        printDeduction(Deduction.readFromLatex(
                "$((p \\rightarrow r) \\wedge (q \\leftrightarrow s) \\wedge (r \\leftrightarrow p) \\wedge p) \\vdash s$"));
    }

    private static void printDeduction(Deduction d) {
        System.out.println("D: " + d);
        if (d.isProved()) {
            System.out.println("   prouvée");
        } else {
            System.out.println("   non prouvée, contre-modèle: " + d.getCounterModel());
        }
    }
}
