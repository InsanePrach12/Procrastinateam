
import java.util.List;

public class ASTPrinter {

    private int indentLevel = 0;
    private static final String INDENT = "  ";

    public String print(ASTNode node) {
        if (node == null) return "null";
        StringBuilder sb = new StringBuilder();
        printNode(node, sb);
        return sb.toString();
    }

    private String indent() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < indentLevel; i++) sb.append(INDENT);
        return sb.toString();
    }

    private void printNode(ASTNode node, StringBuilder sb) {
        if (node instanceof ASTNode.Program p) {
            sb.append(indent()).append("Program\n");
            indentLevel++;
            for (ASTNode stmt : p.statements) printNode(stmt, sb);
            indentLevel--;

        } else if (node instanceof ASTNode.VarDeclaration v) {
            sb.append(indent()).append("VarDecl(").append(v.typeName).append(" ").append(v.name).append(")\n");
            if (v.initializer != null) {
                indentLevel++;
                printNode(v.initializer, sb);
                indentLevel--;
            }

        } else if (node instanceof ASTNode.Assignment a) {
            sb.append(indent()).append("Assign(").append(a.name).append(")\n");
            indentLevel++;
            printNode(a.value, sb);
            indentLevel--;

        } else if (node instanceof ASTNode.IfStatement i) {
            sb.append(indent()).append("If\n");
            indentLevel++;
            sb.append(indent()).append("Condition:\n");
            indentLevel++;
            printNode(i.condition, sb);
            indentLevel--;
            sb.append(indent()).append("Then:\n");
            indentLevel++;
            for (ASTNode s : i.thenBranch) printNode(s, sb);
            indentLevel--;
            if (i.elseBranch != null) {
                sb.append(indent()).append("Else:\n");
                indentLevel++;
                for (ASTNode s : i.elseBranch) printNode(s, sb);
                indentLevel--;
            }
            indentLevel--;

        } else if (node instanceof ASTNode.WhileStatement w) {
            sb.append(indent()).append("While\n");
            indentLevel++;
            sb.append(indent()).append("Condition:\n");
            indentLevel++;
            printNode(w.condition, sb);
            indentLevel--;
            sb.append(indent()).append("Body:\n");
            indentLevel++;
            for (ASTNode s : w.body) printNode(s, sb);
            indentLevel--;
            indentLevel--;

        } else if (node instanceof ASTNode.ForStatement f) {
            sb.append(indent()).append("For(").append(f.variable).append(")\n");
            indentLevel++;
            sb.append(indent()).append("Iterable:\n");
            indentLevel++;
            printNode(f.iterable, sb);
            indentLevel--;
            sb.append(indent()).append("Body:\n");
            indentLevel++;
            for (ASTNode s : f.body) printNode(s, sb);
            indentLevel--;
            indentLevel--;

        } else if (node instanceof ASTNode.PrintStatement pr) {
            sb.append(indent()).append("Print\n");
            indentLevel++;
            printNode(pr.expression, sb);
            indentLevel--;

        } else if (node instanceof ASTNode.ReturnStatement r) {
            sb.append(indent()).append("Return\n");
            if (r.value != null) {
                indentLevel++;
                printNode(r.value, sb);
                indentLevel--;
            }

        } else if (node instanceof ASTNode.ExpressionStatement es) {
            sb.append(indent()).append("ExprStmt\n");
            indentLevel++;
            printNode(es.expression, sb);
            indentLevel--;

        } else if (node instanceof ASTNode.BinaryExpr b) {
            sb.append(indent()).append("BinaryExpr(").append(b.operator).append(")\n");
            indentLevel++;
            printNode(b.left, sb);
            printNode(b.right, sb);
            indentLevel--;

        } else if (node instanceof ASTNode.UnaryExpr u) {
            sb.append(indent()).append("UnaryExpr(").append(u.operator).append(")\n");
            indentLevel++;
            printNode(u.operand, sb);
            indentLevel--;

        } else if (node instanceof ASTNode.IntLiteral i) {
            sb.append(indent()).append("Int(").append(i.value).append(")\n");

        } else if (node instanceof ASTNode.FloatLiteral f) {
            sb.append(indent()).append("Float(").append(f.value).append(")\n");

        } else if (node instanceof ASTNode.StringLiteral s) {
            sb.append(indent()).append("String(\"").append(s.value).append("\")\n");

        } else if (node instanceof ASTNode.BoolLiteral b) {
            sb.append(indent()).append("Bool(").append(b.value).append(")\n");

        } else if (node instanceof ASTNode.Identifier id) {
            sb.append(indent()).append("Identifier(").append(id.name).append(")\n");

        } else if (node instanceof ASTNode.CallExpr c) {
            sb.append(indent()).append("Call(").append(c.callee).append(")\n");
            indentLevel++;
            for (ASTNode arg : c.arguments) printNode(arg, sb);
            indentLevel--;

        } else {
            sb.append(indent()).append("Unknown(").append(node.getClass().getSimpleName()).append(")\n");
        }
    }
}
