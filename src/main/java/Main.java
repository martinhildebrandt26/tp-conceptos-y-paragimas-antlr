


import org.antlr.v4.runtime.*;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("Error: debes indicar un archivo fuente.");
            return;
        }

        try {
            // Leer el archivo
            CharStream input = CharStreams.fromFileName(args[0]);

            // Crear lexer y parser
            MiniLangLexer lexer = new MiniLangLexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            MiniLangParser parser = new MiniLangParser(tokens);

            // Analizar sintaxis
            MiniLangParser.ProgramContext tree = parser.program();

            if (parser.getNumberOfSyntaxErrors() > 0) {
                System.out.println("Error: programa con errores sintacticos.");
                return;
            }

            System.out.println("Analisis sintactico correcto.");

            // Analisis semantico
            SemanticAnalyzer analyzer = new SemanticAnalyzer();
            analyzer.visit(tree);

            System.out.println("Analisis semantico correcto.");

            // Ejecutar el programa
            Interpreter interpreter = new Interpreter();
            interpreter.visit(tree);

            System.out.println("Ejecucion finalizada.");

        } catch (IOException e) {
            System.out.println("Error al leer el archivo: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}



