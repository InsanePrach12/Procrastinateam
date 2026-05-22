
import java.util.List;

public abstract class ASTNode {
    //program

    public static class Program extends ASTNode {
        public final List<ASTNode> statements;
        public Program(List<ASTNode> statements) {
            this.statements = statements;
        }
    }



    /** Variable declaration: পূর্ণসংখ্যা ক = ৫; */
    public static class VarDeclaration extends ASTNode {
        public final String typeName;   // "পূর্ণসংখ্যা" | "দশমিক"
        public final String name;
        public final ASTNode initializer; // may be null
        public VarDeclaration(String typeName, String name, ASTNode initializer) {
            this.typeName = typeName;
            this.name = name;
            this.initializer = initializer;
        }
    }

    /** Assignment: ক = ৫; */
    public static class Assignment extends ASTNode {
        public final String name;
        public final ASTNode value;
        public Assignment(String name, ASTNode value) {
            this.name = name;
            this.value = value;
        }
    }

    /** If statement: যদি (শর্ত) { ... } নাহলে { ... } */
    public static class IfStatement extends ASTNode {
        public final ASTNode condition;
        public final List<ASTNode> thenBranch;
        public final List<ASTNode> elseBranch; // may be null
        public IfStatement(ASTNode condition, List<ASTNode> thenBranch, List<ASTNode> elseBranch) {
            this.condition = condition;
            this.thenBranch = thenBranch;
            this.elseBranch = elseBranch;
        }
    }

    /** While loop: যতক্ষণ (শর্ত) { ... } */
    public static class WhileStatement extends ASTNode {
        public final ASTNode condition;
        public final List<ASTNode> body;
        public WhileStatement(ASTNode condition, List<ASTNode> body) {
            this.condition = condition;
            this.body = body;
        }
    }

    /** For loop: প্রতিটি ক মধ্যে রেঞ্জ(০, ১০) { ... } */
    public static class ForStatement extends ASTNode {
        public final String variable;
        public final ASTNode iterable;
        public final List<ASTNode> body;
        public ForStatement(String variable, ASTNode iterable, List<ASTNode> body) {
            this.variable = variable;
            this.iterable = iterable;
            this.body = body;
        }
    }

    /** Print statement: লেখো(মান); */
    public static class PrintStatement extends ASTNode {
        public final ASTNode expression;
        public PrintStatement(ASTNode expression) {
            this.expression = expression;
        }
    }

    /** Return statement: ফেরত মান; */
    public static class ReturnStatement extends ASTNode {
        public final ASTNode value; // may be null
        public ReturnStatement(ASTNode value) {
            this.value = value;
        }
    }

    /** Expression used as a statement */
    public static class ExpressionStatement extends ASTNode {
        public final ASTNode expression;
        public ExpressionStatement(ASTNode expression) {
            this.expression = expression;
        }
    }


    /** Binary expression: a + b, a == b, etc. */
    public static class BinaryExpr extends ASTNode {
        public final ASTNode left;
        public final String operator;
        public final ASTNode right;
        public BinaryExpr(ASTNode left, String operator, ASTNode right) {
            this.left = left;
            this.operator = operator;
            this.right = right;
        }
    }

    /** Unary expression: !a, -a */
    public static class UnaryExpr extends ASTNode {
        public final String operator;
        public final ASTNode operand;
        public UnaryExpr(String operator, ASTNode operand) {
            this.operator = operator;
            this.operand = operand;
        }
    }

    /** Integer literal */
    public static class IntLiteral extends ASTNode {
        public final int value;
        public IntLiteral(int value) { this.value = value; }
    }

    /** Float literal */
    public static class FloatLiteral extends ASTNode {
        public final double value;
        public FloatLiteral(double value) { this.value = value; }
    }

    /** String literal */
    public static class StringLiteral extends ASTNode {
        public final String value;
        public StringLiteral(String value) { this.value = value; }
    }

    /** Boolean literal: সত্য / মিথ্যা */
    public static class BoolLiteral extends ASTNode {
        public final boolean value;
        public BoolLiteral(boolean value) { this.value = value; }
    }

    /** Variable reference */
    public static class Identifier extends ASTNode {
        public final String name;
        public Identifier(String name) { this.name = name; }
    }

    /** Function call / range call */
    public static class CallExpr extends ASTNode {
        public final String callee;
        public final List<ASTNode> arguments;
        public CallExpr(String callee, List<ASTNode> arguments) {
            this.callee = callee;
            this.arguments = arguments;
        }
    }
}
