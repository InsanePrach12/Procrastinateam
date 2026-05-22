import java.util.List;

public class ErrorReporter {

    private final String sourceFile;

    public ErrorReporter(String sourceFile) {
        this.sourceFile = sourceFile;
    }

    public void reportErrors(String phase, List<String> errors) {
        if (errors.isEmpty()) return;
        System.err.println("\n[" + phase + "] " + errors.size() + " error(s) in " + sourceFile + ":");
        for (String e : errors) {
            System.err.println("  ✗ " + e);
        }
    }

    public void reportWarnings(String phase, List<String> warnings) {
        if (warnings.isEmpty()) return;
        System.err.println("\n[" + phase + "] " + warnings.size() + " warning(s):");
        for (String w : warnings) {
            System.err.println("  ⚠ " + w);
        }
    }

    public boolean hasErrors(List<String>... errorLists) {
        for (List<String> list : errorLists) {
            if (!list.isEmpty()) return true;
        }
        return false;
    }
}
