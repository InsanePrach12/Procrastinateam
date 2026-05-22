

import java.util.ArrayList;
import java.util.List;

/**
 * Recursive-descent parser for the Bangla language.
 *
 * Grammar (simplified):
 *   program       → statement* EOF
 *   statement     → varDecl | assignment | ifStmt | whileStmt | forStmt
 *                 | printStmt | returnStmt | exprStmt
 *   varDecl       → TYPE IDENTIFIER ( '=' expression )? ';'
 *   assignment    → IDENTIFIER '=' expression ';'
 *   ifStmt        → 'যদি' '(' expression ')' block ( 'নাহলে' block )?
 *   whileStmt     → 'যতক্ষণ' '(' expression ')' block
 *   forStmt       → 'প্রতিটি' IDENTIFIER 'মধ্যে' expression block
 *   printStmt     → 'লেখো' '(' expression ')' ';'
 *   returnStmt    → 'ফেরত' expression? ';'
 *   block         → '{' statement* '}'
 *   expression    → logicalOr
 *   logicalOr     → logicalAnd ( '||' logicalAnd )*
 *   logicalAnd    → equality ( '&&' equality )*
 *   equality      → comparison ( ( '==' | '!=' ) comparison )*
 *   comparison    → addition ( ( '<' | '>' | '<=' | '>=' ) addition )*
 *   addition      → multiplication ( ( '+' | '-' ) multiplication )*
 *   multiplication→ unary ( ( '*' | '/' | '%' ) unary )*
 *   power         → unary ( '^' unary )*
 *   unary         → ( '!' | '-' ) unary | primary
 *   primary       → INT | FLOAT | STRING | BOOL | IDENTIFIER | callExpr | '(' expression ')'
 */
public class Parser {

    private final List<Token> tokens;
    private int pos;
    private final List<String> errors;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
        this.pos = 0;
        this.errors = new ArrayList<>();
    }

    public List<String> getErrors() { return errors; }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Token current() { return tokens.get(pos); }

    private Token peek(int offset) {
        int idx = pos + offset;
        if (idx >= tokens.size()) return tokens.get(tokens.size() - 1);
        return tokens.get(idx);
    }

    private Token advance() {
        Token t = tokens.get(pos);
        if (pos < tokens.size() - 1) pos++;
        return t;
    }

    private boolean check(TokenType type) { return current().type == type; }

    private boolean match(TokenType... types) {
        for (TokenType t : types) {
            if (check(t)) { advance(); return true; }
        }
        return false;
    }

    private Token expect(TokenType type, String message) {
        if (check(type)) return advance();
        errors.add("Line " + current().line + ": " + message + " (got '" + current().value + "')");
        return current(); // error recovery: return current without consuming
    }

    /**
     * Error recovery: skip tokens until we find a semicolon or end of line
     * (simulated here by finding the next statement boundary).
     */
    private void synchronize() {
        while (!check(TokenType.EOF)) {
            if (check(TokenType.SEMICOLON)) { advance(); return; }
            TokenType t = current().type;
            if (t == TokenType.KEYWORD_IF   || t == TokenType.KEYWORD_WHILE ||
                t == TokenType.KEYWORD_FOR  || t == TokenType.KEYWORD_PRINT ||
                t == TokenType.KEYWORD_RETURN || t == TokenType.RBRACE) {
                return;
            }
            advance();
        }
    }

    // ── Entry Point ───────────────────────────────────────────────────────────

    public ASTNode.Program parse() {
        List<ASTNode> stmts = new ArrayList<>();
        while (!check(TokenType.EOF)) {
            try {
                ASTNode s = parseStatement();
                if (s != null) stmts.add(s);
            } catch (ParseException e) {
                errors.add(e.getMessage());
                synchronize();
            }
        }
        return new ASTNode.Program(stmts);
    }

    // ── Statements ────────────────────────────────────────────────────────────

    private ASTNode parseStatement() {
        TokenType t = current().type;

        if (t == TokenType.KEYWORD_INT || t == TokenType.KEYWORD_FLOAT) {
            return parseVarDeclaration();
        }
        if (t == TokenType.KEYWORD_IF)     return parseIfStatement();
        if (t == TokenType.KEYWORD_WHILE)  return parseWhileStatement();
        if (t == TokenType.KEYWORD_FOR)    return parseForStatement();
        if (t == TokenType.KEYWORD_PRINT)  return parsePrintStatement();
        if (t == TokenType.KEYWORD_RETURN) return parseReturnStatement();

        // Assignment vs expression statement
        if (t == TokenType.IDENTIFIER && peek(1).type == TokenType.ASSIGN) {
            return parseAssignment();
        }

        return parseExpressionStatement();
    }

    private ASTNode parseVarDeclaration() {
        String typeName = current().value;
        advance(); // consume type keyword
        String name = expect(TokenType.IDENTIFIER, "Expected variable name").value;
        ASTNode init = null;
        if (match(TokenType.ASSIGN)) {
            init = parseExpression();
        }
        expect(TokenType.SEMICOLON, "Expected ';' after variable declaration");
        return new ASTNode.VarDeclaration(typeName, name, init);
    }

    private ASTNode parseAssignment() {
        String name = advance().value; // IDENTIFIER
        advance(); // '='
        ASTNode value = parseExpression();
        expect(TokenType.SEMICOLON, "Expected ';' after assignment");
        return new ASTNode.Assignment(name, value);
    }

    private ASTNode parseIfStatement() {
        advance(); // consume 'যদি'
        expect(TokenType.LPAREN, "Expected '(' after 'যদি'");
        ASTNode condition = parseExpression();
        expect(TokenType.RPAREN, "Expected ')' after condition");
        List<ASTNode> thenBranch = parseBlock();
        List<ASTNode> elseBranch = null;
        if (check(TokenType.KEYWORD_ELSE)) {
            advance();
            elseBranch = parseBlock();
        }
        return new ASTNode.IfStatement(condition, thenBranch, elseBranch);
    }

    private ASTNode parseWhileStatement() {
        advance(); // consume 'যতক্ষণ'
        expect(TokenType.LPAREN, "Expected '(' after 'যতক্ষণ'");
        ASTNode condition = parseExpression();
        expect(TokenType.RPAREN, "Expected ')' after condition");
        List<ASTNode> body = parseBlock();
        return new ASTNode.WhileStatement(condition, body);
    }

    private ASTNode parseForStatement() {
        advance(); // consume 'প্রতিটি'
        String variable = expect(TokenType.IDENTIFIER, "Expected loop variable name").value;
        expect(TokenType.KEYWORD_IN, "Expected 'মধ্যে' after loop variable");
        ASTNode iterable = parseExpression();
        List<ASTNode> body = parseBlock();
        return new ASTNode.ForStatement(variable, iterable, body);
    }

    private ASTNode parsePrintStatement() {
        advance(); // consume 'লেখো'
        expect(TokenType.LPAREN, "Expected '(' after 'লেখো'");
        ASTNode expr = parseExpression();
        expect(TokenType.RPAREN, "Expected ')' after print expression");
        expect(TokenType.SEMICOLON, "Expected ';' after print statement");
        return new ASTNode.PrintStatement(expr);
    }

    private ASTNode parseReturnStatement() {
        advance(); // consume 'ফেরত'
        ASTNode value = null;
        if (!check(TokenType.SEMICOLON)) {
            value = parseExpression();
        }
        expect(TokenType.SEMICOLON, "Expected ';' after return statement");
        return new ASTNode.ReturnStatement(value);
    }

    private ASTNode parseExpressionStatement() {
        ASTNode expr = parseExpression();
        expect(TokenType.SEMICOLON, "Expected ';' after expression");
        return new ASTNode.ExpressionStatement(expr);
    }

    private List<ASTNode> parseBlock() {
        expect(TokenType.LBRACE, "Expected '{' to start block");
        List<ASTNode> stmts = new ArrayList<>();
        while (!check(TokenType.RBRACE) && !check(TokenType.EOF)) {
            try {
                ASTNode s = parseStatement();
                if (s != null) stmts.add(s);
            } catch (ParseException e) {
                errors.add(e.getMessage());
                synchronize();
            }
        }
        expect(TokenType.RBRACE, "Expected '}' to end block");
        return stmts;
    }

    // ── Expressions (precedence climbing) ─────────────────────────────────────

    private ASTNode parseExpression() { return parseLogicalOr(); }

    private ASTNode parseLogicalOr() {
        ASTNode left = parseLogicalAnd();
        while (check(TokenType.OR)) {
            String op = advance().value;
            ASTNode right = parseLogicalAnd();
            left = new ASTNode.BinaryExpr(left, op, right);
        }
        return left;
    }

    private ASTNode parseLogicalAnd() {
        ASTNode left = parseEquality();
        while (check(TokenType.AND)) {
            String op = advance().value;
            ASTNode right = parseEquality();
            left = new ASTNode.BinaryExpr(left, op, right);
        }
        return left;
    }

    private ASTNode parseEquality() {
        ASTNode left = parseComparison();
        while (check(TokenType.EQUAL) || check(TokenType.NOT_EQUAL)) {
            String op = advance().value;
            ASTNode right = parseComparison();
            left = new ASTNode.BinaryExpr(left, op, right);
        }
        return left;
    }

    private ASTNode parseComparison() {
        ASTNode left = parseAddition();
        while (check(TokenType.LESS_THAN) || check(TokenType.GREATER_THAN) ||
               check(TokenType.LESS_EQUAL) || check(TokenType.GREATER_EQUAL)) {
            String op = advance().value;
            ASTNode right = parseAddition();
            left = new ASTNode.BinaryExpr(left, op, right);
        }
        return left;
    }

    private ASTNode parseAddition() {
        ASTNode left = parseMultiplication();
        while (check(TokenType.PLUS) || check(TokenType.MINUS)) {
            String op = advance().value;
            ASTNode right = parseMultiplication();
            left = new ASTNode.BinaryExpr(left, op, right);
        }
        return left;
    }

    private ASTNode parseMultiplication() {
        ASTNode left = parsePower();
        while (check(TokenType.MULTIPLY) || check(TokenType.DIVIDE) || check(TokenType.MODULO)) {
            String op = advance().value;
            ASTNode right = parsePower();
            left = new ASTNode.BinaryExpr(left, op, right);
        }
        return left;
    }

    private ASTNode parsePower() {
        ASTNode left = parseUnary();
        while (check(TokenType.POWER)) {
            String op = advance().value;
            ASTNode right = parseUnary(); // right-associative: could recurse
            left = new ASTNode.BinaryExpr(left, op, right);
        }
        return left;
    }

    private ASTNode parseUnary() {
        if (check(TokenType.NOT)) {
            String op = advance().value;
            return new ASTNode.UnaryExpr(op, parseUnary());
        }
        if (check(TokenType.MINUS)) {
            String op = advance().value;
            return new ASTNode.UnaryExpr(op, parseUnary());
        }
        return parsePrimary();
    }

    private ASTNode parsePrimary() {
        Token t = current();

        if (t.type == TokenType.INTEGER_LITERAL) {
            advance();
            return new ASTNode.IntLiteral(Integer.parseInt(t.value));
        }
        if (t.type == TokenType.FLOAT_LITERAL) {
            advance();
            return new ASTNode.FloatLiteral(Double.parseDouble(t.value));
        }
        if (t.type == TokenType.STRING_LITERAL) {
            advance();
            return new ASTNode.StringLiteral(t.value);
        }
        if (t.type == TokenType.BOOLEAN_LITERAL ||
            t.type == TokenType.KEYWORD_TRUE || t.type == TokenType.KEYWORD_FALSE) {
            advance();
            return new ASTNode.BoolLiteral(t.type == TokenType.KEYWORD_TRUE);
        }
        if (t.type == TokenType.KEYWORD_RANGE) {
            return parseRangeCall();
        }
        if (t.type == TokenType.IDENTIFIER) {
            if (peek(1).type == TokenType.LPAREN) {
                return parseCallExpr();
            }
            advance();
            return new ASTNode.Identifier(t.value);
        }
        if (t.type == TokenType.LPAREN) {
            advance();
            ASTNode expr = parseExpression();
            expect(TokenType.RPAREN, "Expected ')' after grouped expression");
            return expr;
        }

        throw new ParseException("Line " + t.line + ": Unexpected token '" + t.value + "'");
    }

    private ASTNode parseCallExpr() {
        String callee = advance().value; // IDENTIFIER
        advance(); // '('
        List<ASTNode> args = new ArrayList<>();
        if (!check(TokenType.RPAREN)) {
            args.add(parseExpression());
            while (match(TokenType.COMMA)) {
                args.add(parseExpression());
            }
        }
        expect(TokenType.RPAREN, "Expected ')' after arguments");
        return new ASTNode.CallExpr(callee, args);
    }

    private ASTNode parseRangeCall() {
        advance(); // consume 'রেঞ্জ'
        expect(TokenType.LPAREN, "Expected '(' after 'রেঞ্জ'");
        List<ASTNode> args = new ArrayList<>();
        args.add(parseExpression());
        while (match(TokenType.COMMA)) {
            args.add(parseExpression());
        }
        expect(TokenType.RPAREN, "Expected ')' after range arguments");
        return new ASTNode.CallExpr("range", args);
    }

    // ── Parse Exception ───────────────────────────────────────────────────────

    public static class ParseException extends RuntimeException {
        public ParseException(String message) { super(message); }
    }
}
