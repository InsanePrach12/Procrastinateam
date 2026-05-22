
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

public class SymbolTable {

    public enum Type {
        INT,
        FLOAT,
        STRING,
        BOOL,
        UNKNOWN;

        public static Type fromKeyword(String keyword) {
            return switch (keyword) {
                case "পূর্ণসংখ্যা" -> INT;
                case "দশমিক"        -> FLOAT;
                default             -> UNKNOWN;
            };
        }

        public String toPythonType() {
            return switch (this) {
                case INT    -> "int";
                case FLOAT  -> "float";
                case STRING -> "str";
                case BOOL   -> "bool";
                default     -> "object";
            };
        }
    }

    public static class Symbol {
        public final String name;
        public Type type;

        public Symbol(String name, Type type) {
            this.name = name;
            this.type = type;
        }
    }

    private final Stack<Map<String, Symbol>> scopes = new Stack<>();

    public SymbolTable() {
        pushScope(); // global scope
    }

    public void pushScope() {
        scopes.push(new HashMap<>());
    }

    public void popScope() {
        if (scopes.size() > 1) scopes.pop();
    }

    public void declare(String name, Type type) {
        scopes.peek().put(name, new Symbol(name, type));
    }

    /** Looks up a symbol across all scopes (innermost first). */
    public Symbol lookup(String name) {
        for (int i = scopes.size() - 1; i >= 0; i--) {
            Symbol s = scopes.get(i).get(name);
            if (s != null) return s;
        }
        return null;
    }

    /** Checks if a symbol is declared in the *current* scope only. */
    public boolean isDeclaredInCurrentScope(String name) {
        return scopes.peek().containsKey(name);
    }
}
