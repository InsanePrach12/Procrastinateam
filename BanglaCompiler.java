

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class BanglaCompiler {

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            System.exit(1);
        }

        // Parse arguments
        String sourceFile = null;
        String outputFile = null;
        boolean dumpAst    = false;
        boolean dumpTokens = false;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-o" -> {
                    if (i + 1 < args.length) outputFile = args[++i];
                    else { System.err.println("Error: -o requires a filename"); System.exit(1); }
                }
                case "--ast"    -> dumpAst    = true;
                case "--tokens" -> dumpTokens = true;
                default -> {
                    if (sourceFile == null) sourceFile = args[i];
                    else { System.err.println("Error: Unknown argument: " + args[i]); System.exit(1); }
                }
            }
        }

        if (sourceFile == null) {
            System.err.println("Error: No source file specified");
            printUsage();
            System.exit(1);
        }

        // Derive output filename
        if (outputFile == null) {
            outputFile = sourceFile.replaceAll("\\.bangla$", "") + ".py";
        }
        String source;
        try {
            source = Files.readString(Paths.get(sourceFile), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Error: Cannot read file '" + sourceFile + "': " + e.getMessage());
            System.exit(1);
            return;
        }

        ErrorReporter reporter = new ErrorReporter(sourceFile);
        System.out.println("BanglaC: Compiling " + sourceFile + " → " + outputFile);

        Lexer lexer = new Lexer(source);
        List<Token> tokens = lexer.tokenize();
        reporter.reportErrors("Lexer", lexer.getErrors());

        if (dumpTokens) {
            System.out.println("\n Tokens ");
            for (Token t : tokens) System.out.println("  " + t);
        }
        Parser parser = new Parser(tokens);
        ASTNode.Program ast = parser.parse();
        reporter.reportErrors("Parser", parser.getErrors());

        if (dumpAst) {
            System.out.println("\n AST");
            System.out.println(new ASTPrinter().print(ast));
        }

        //semantic analysis
        SemanticAnalyzer analyzer = new SemanticAnalyzer();
        analyzer.analyze(ast);
        reporter.reportErrors("SemanticAnalyzer", analyzer.getErrors());
        reporter.reportWarnings("SemanticAnalyzer", analyzer.getWarnings());

        // abort if any errors detected
        if (reporter.hasErrors(lexer.getErrors(), parser.getErrors(), analyzer.getErrors())) {
            System.err.println("\nCompilation failed due to errors.");
            System.exit(1);
        }

        //code generation
        PythonCodeGenerator codegen = new PythonCodeGenerator();
        String pythonCode = codegen.generate(ast);

        // write output
        try {
            Path outPath = Paths.get(outputFile);
            Files.writeString(outPath, pythonCode, StandardCharsets.UTF_8);
            System.out.println("BanglaC: Success! Output written to " + outputFile);
        } catch (IOException e) {
            System.err.println("Error: Cannot write output file '" + outputFile + "': " + e.getMessage());
            System.exit(1);
        }
    }

    private static void printUsage() {
        System.out.println("""
            BanglaC - Bangla to Python Compiler
            Usage: java -jar banglac.jar <source.bangla> [options]
            
            Options:
              -o <file>     Output Python file (default: <source>.py)
              --ast         Print the Abstract Syntax Tree
              --tokens      Print the token list from the lexer
              
            Example:
              java -jar banglac.jar hello.bangla -o hello.py
              java -jar banglac.jar program.bangla --ast --tokens
            """);
    }
}
