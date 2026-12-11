package fr.utln.logic.propositional;

import fr.utln.logic.propositional.connector.And;
import fr.utln.logic.propositional.connector.Equiv;
import fr.utln.logic.propositional.connector.Imp;
import fr.utln.logic.propositional.connector.Not;
import fr.utln.logic.propositional.connector.Or;

import java.util.ArrayList;
import java.util.List;

/**
 * Analyseur par descente récursive d'une formule ou d'une déduction écrite en LaTeX.
 * Respecte les priorités et associativités des connecteurs :
 * <pre>
 *   \neg            4  droite
 *   \wedge          3  gauche
 *   \vee            2  gauche
 *   \rightarrow     1  droite
 *   \leftrightarrow 0  gauche
 * </pre>
 * Grammaire :
 * <pre>
 *   deduction := [ equiv ( ',' equiv )* ] '\vdash' equiv
 *   equiv   := imp ( '\leftrightarrow' imp )*
 *   imp     := or ( '\rightarrow' imp )?
 *   or      := and ( '\vee' and )*
 *   and     := unary ( '\wedge' unary )*
 *   unary   := '\neg' unary | primary
 *   primary := VAR | '(' equiv ')'
 * </pre>
 */
class LatexFormulaParser {

    private enum TokenType { NOT, AND, OR, IMP, EQUIV, LPAREN, RPAREN, COMMA, VDASH, VAR, EOF }

    private record Token(TokenType type, String text, int pos) {
    }

    private final List<Token> tokens;
    private final VariableSet variables;
    private int current;

    LatexFormulaParser(String input) {
        this(input, new VariableSet());
    }

    LatexFormulaParser(String input, VariableSet variables) {
        this.tokens = tokenize(input);
        this.variables = variables;
        this.current = 0;
    }

    Formula parseFormula() {
        Formula f = parseEquiv();
        expect(TokenType.EOF);
        return f;
    }

    Deduction parseDeduction() {
        List<Formula> hypotheses = new ArrayList<>();
        if (peek().type() != TokenType.VDASH) {
            hypotheses.add(parseEquiv());
            while (accept(TokenType.COMMA)) {
                hypotheses.add(parseEquiv());
            }
        }
        expect(TokenType.VDASH);
        Formula conclusion = parseEquiv();
        expect(TokenType.EOF);
        return new Deduction(hypotheses, conclusion);
    }

    /* ---------------------------- Analyse lexicale ---------------------------- */

    private static List<Token> tokenize(String input) {
        List<Token> result = new ArrayList<>();
        int pos = 0;
        int n = input.length();
        while (pos < n) {
            char c = input.charAt(pos);
            if (Character.isWhitespace(c) || c == '$') {
                // les délimiteurs du mode mathématique sont ignorés
                pos++;
            } else if (c == '(') {
                result.add(new Token(TokenType.LPAREN, "(", pos++));
            } else if (c == ')') {
                result.add(new Token(TokenType.RPAREN, ")", pos++));
            } else if (c == ',') {
                result.add(new Token(TokenType.COMMA, ",", pos++));
            } else if (c == '{' && pos + 1 < n && input.charAt(pos + 1) == '}') {
                // groupe vide servant de séparateur : \neg{}a
                pos += 2;
            } else if (c == '\\') {
                int start = pos++;
                while (pos < n && Character.isLetter(input.charAt(pos))) {
                    pos++;
                }
                String command = input.substring(start, pos);
                TokenType type = switch (command) {
                    case "\\neg" -> TokenType.NOT;
                    case "\\wedge" -> TokenType.AND;
                    case "\\vee" -> TokenType.OR;
                    case "\\rightarrow" -> TokenType.IMP;
                    case "\\leftrightarrow" -> TokenType.EQUIV;
                    case "\\vdash" -> TokenType.VDASH;
                    default -> throw new IllegalArgumentException(
                            "Unknown command " + command + " at position " + start);
                };
                result.add(new Token(type, command, start));
            } else if (Character.isLetter(c)) {
                int start = pos;
                while (pos < n && (Character.isLetterOrDigit(input.charAt(pos)) || input.charAt(pos) == '_')) {
                    pos++;
                }
                result.add(new Token(TokenType.VAR, input.substring(start, pos), start));
            } else {
                throw new IllegalArgumentException("Unexpected character '" + c + "' at position " + pos);
            }
        }
        result.add(new Token(TokenType.EOF, "", n));
        return result;
    }

    /* --------------------------- Analyse syntaxique --------------------------- */

    private Formula parseEquiv() {
        Formula left = parseImp();
        while (accept(TokenType.EQUIV)) {
            left = new Equiv(left, parseImp());
        }
        return left;
    }

    private Formula parseImp() {
        Formula left = parseOr();
        if (accept(TokenType.IMP)) {
            return new Imp(left, parseImp());
        }
        return left;
    }

    private Formula parseOr() {
        Formula left = parseAnd();
        while (accept(TokenType.OR)) {
            left = new Or(left, parseAnd());
        }
        return left;
    }

    private Formula parseAnd() {
        Formula left = parseUnary();
        while (accept(TokenType.AND)) {
            left = new And(left, parseUnary());
        }
        return left;
    }

    private Formula parseUnary() {
        if (accept(TokenType.NOT)) {
            return new Not(parseUnary());
        }
        return parsePrimary();
    }

    private Formula parsePrimary() {
        Token token = peek();
        if (accept(TokenType.VAR)) {
            return variables.getOrAddVariable(token.text());
        }
        if (accept(TokenType.LPAREN)) {
            Formula f = parseEquiv();
            expect(TokenType.RPAREN);
            return f;
        }
        throw new IllegalArgumentException(
                "Unexpected token '" + token.text() + "' at position " + token.pos());
    }

    private Token peek() {
        return tokens.get(current);
    }

    private boolean accept(TokenType type) {
        if (peek().type() == type) {
            current++;
            return true;
        }
        return false;
    }

    private void expect(TokenType type) {
        Token token = peek();
        if (!accept(type)) {
            throw new IllegalArgumentException(
                    "Expected " + type + " but found '" + token.text() + "' at position " + token.pos());
        }
    }
}
