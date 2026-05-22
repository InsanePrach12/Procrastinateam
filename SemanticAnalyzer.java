

import java.util.ArrayList;
import java.util.List;


public class SemanticAnalyzer {

    private final SymbolTable symbolTable;
    private final List<String> errors;
    private final List<String> warnings;

    public SemanticAnalyzer() {
        this.symbolTable = new SymbolTable();
        this.errors = new ArrayList<>();
        this.warnings = new ArrayList<>();
    }

    public List<String> getErrors()   { return errors;   }
    public List<String> getWarnings() { return warnings; }
    public SymbolTable  getSymbolTable() { return symbolTable; }



    public void analyze(ASTNode.Program program) {
        for (ASTNode stmt : program.statements) {
            analyzeStatement(stmt);
        }
    }


    private void analyzeStatement(ASTNode node) {
        if (node == null) return;

        if (node instanceof ASTNode.VarDeclaration v) {
            analyzeVarDeclaration(v);

        } else if (node instanceof ASTNode.Assignment a) {
            analyzeAssignment(a);

        } else if (node instanceof ASTNode.IfStatement i) {
            analyzeIfStatement(i);

        } else if (node instanceof ASTNode.WhileStatement w) {
            analyzeWhileStatement(w);

        } else if (node instanceof ASTNode.ForStatement f) {
            analyzeForStatement(f);

        } else if (node instanceof ASTNode.PrintStatement p) {
            analyzeExpression(p.expression); // any type is printable

        } else if (node instanceof ASTNode.ReturnStatement r) {
            if (r.value != null) analyzeExpression(r.value);

        } else if (node instanceof ASTNode.ExpressionStatement es) {
            analyzeExpression(es.expression);
        }
    }

    private void analyzeVarDeclaration(ASTNode.VarDeclaration v) {
        SymbolTable.Type declaredType = SymbolTable.Type.fromKeyword(v.typeName);

        if (symbolTable.isDeclaredInCurrentScope(v.name)) {
            errors.add("Semantic error: Variable '" + v.name + "' is already declared in this scope");
            return;
        }

        symbolTable.declare(v.name, declaredType);

        if (v.initializer != null) {
            SymbolTable.Type initType = analyzeExpression(v.initializer);
            if (!isCompatible(declaredType, initType)) {
                errors.add("Type error: Cannot assign " + initType + " to variable '" +
                           v.name + "' of type " + declaredType);
            }
        }
    }

    private void analyzeAssignment(ASTNode.Assignment a) {
        SymbolTable.Symbol sym = symbolTable.lookup(a.name);
        if (sym == null) {
            errors.add("Semantic error: Variable '" + a.name + "' is not declared");
            analyzeExpression(a.value);
            return;
        }
        SymbolTable.Type valueType = analyzeExpression(a.value);
        if (!isCompatible(sym.type, valueType)) {
            errors.add("Type error: Cannot assign " + valueType + " to variable '" +
                       a.name + "' of type " + sym.type);
        }
    }

    private void analyzeIfStatement(ASTNode.IfStatement i) {
        SymbolTable.Type condType = analyzeExpression(i.condition);
        if (condType != SymbolTable.Type.BOOL && condType != SymbolTable.Type.UNKNOWN) {
            warnings.add("Warning: Condition in 'যদি' is not a boolean expression (got " + condType + ")");
        }
        symbolTable.pushScope();
        for (ASTNode s : i.thenBranch) analyzeStatement(s);
        symbolTable.popScope();

        if (i.elseBranch != null) {
            symbolTable.pushScope();
            for (ASTNode s : i.elseBranch) analyzeStatement(s);
            symbolTable.popScope();
        }
    }

    private void analyzeWhileStatement(ASTNode.WhileStatement w) {
        SymbolTable.Type condType = analyzeExpression(w.condition);
        if (condType != SymbolTable.Type.BOOL && condType != SymbolTable.Type.UNKNOWN) {
            warnings.add("Warning: Condition in 'যতক্ষণ' is not a boolean expression (got " + condType + ")");
        }
        symbolTable.pushScope();
        for (ASTNode s : w.body) analyzeStatement(s);
        symbolTable.popScope();
    }

    private void analyzeForStatement(ASTNode.ForStatement f) {
        analyzeExpression(f.iterable);
        symbolTable.pushScope();
        symbolTable.declare(f.variable, SymbolTable.Type.INT); // loop var is int
        for (ASTNode s : f.body) analyzeStatement(s);
        symbolTable.popScope();
    }


    private SymbolTable.Type analyzeExpression(ASTNode node) {
        if (node == null) return SymbolTable.Type.UNKNOWN;

        if (node instanceof ASTNode.IntLiteral)    return SymbolTable.Type.INT;
        if (node instanceof ASTNode.FloatLiteral)  return SymbolTable.Type.FLOAT;
        if (node instanceof ASTNode.StringLiteral) return SymbolTable.Type.STRING;
        if (node instanceof ASTNode.BoolLiteral)   return SymbolTable.Type.BOOL;

        if (node instanceof ASTNode.Identifier id) {
            SymbolTable.Symbol sym = symbolTable.lookup(id.name);
            if (sym == null) {
                errors.add("Semantic error: Undefined variable '" + id.name + "'");
                return SymbolTable.Type.UNKNOWN;
            }
            return sym.type;
        }

        if (node instanceof ASTNode.UnaryExpr u) {
            SymbolTable.Type t = analyzeExpression(u.operand);
            if (u.operator.equals("!")) return SymbolTable.Type.BOOL;
            return t; // '-' preserves numeric type
        }

        if (node instanceof ASTNode.BinaryExpr b) {
            return analyzeBinaryExpr(b);
        }

        if (node instanceof ASTNode.CallExpr c) {
            return analyzeCallExpr(c);
        }

        return SymbolTable.Type.UNKNOWN;
    }

    private SymbolTable.Type analyzeBinaryExpr(ASTNode.BinaryExpr b) {
        SymbolTable.Type left  = analyzeExpression(b.left);
        SymbolTable.Type right = analyzeExpression(b.right);
        String op = b.operator;

        // Comparison and logical → bool
        if (op.equals("==") || op.equals("!=") || op.equals("<") || op.equals(">") ||
            op.equals("<=") || op.equals(">=") || op.equals("&&") || op.equals("||")) {
            return SymbolTable.Type.BOOL;
        }

        // String concatenation
        if (op.equals("+") && (left == SymbolTable.Type.STRING || right == SymbolTable.Type.STRING)) {
            return SymbolTable.Type.STRING;
        }

        // Numeric arithmetic
        if (isNumeric(left) && isNumeric(right)) {
            // If either operand is float, result is float
            if (left == SymbolTable.Type.FLOAT || right == SymbolTable.Type.FLOAT) {
                return SymbolTable.Type.FLOAT;
            }
            return SymbolTable.Type.INT;
        }

        if (left != SymbolTable.Type.UNKNOWN && right != SymbolTable.Type.UNKNOWN) {
            errors.add("Type error: Operator '" + op + "' not applicable to types " + left + " and " + right);
        }
        return SymbolTable.Type.UNKNOWN;
    }

    private SymbolTable.Type analyzeCallExpr(ASTNode.CallExpr c) {
        for (ASTNode arg : c.arguments) analyzeExpression(arg);
        // Built-in: range returns iterable of ints
        if (c.callee.equals("range")) return SymbolTable.Type.INT;
        return SymbolTable.Type.UNKNOWN;
    }


    private boolean isNumeric(SymbolTable.Type t) {
        return t == SymbolTable.Type.INT || t == SymbolTable.Type.FLOAT;
    }

    /** Int and float are assignment-compatible (widening). */
    private boolean isCompatible(SymbolTable.Type declared, SymbolTable.Type actual) {
        if (actual == SymbolTable.Type.UNKNOWN) return true; // already reported
        if (declared == actual) return true;
        // Widening: int → float is allowed
        if (declared == SymbolTable.Type.FLOAT && actual == SymbolTable.Type.INT) return true;
        return false;
    }
}
