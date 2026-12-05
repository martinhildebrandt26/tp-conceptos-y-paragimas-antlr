

import org.antlr.v4.runtime.tree.ParseTree;

public class SemanticAnalyzer extends MiniLangBaseVisitor<String> {

    private final SymbolTable symbolTable;
    private final java.util.Map<String, String> variableTypes;

    public SemanticAnalyzer() {
        this.symbolTable = new SymbolTable();
        this.variableTypes = new java.util.HashMap<>();
    }

    // Analizar todo el programa
    @Override
    public String visitProgram(MiniLangParser.ProgramContext ctx) {
        for (int i = 0; i < ctx.getChildCount() - 1; i++) {
            visit(ctx.getChild(i));
        }
        return null;
    }

    // Declaracion de variables
    @Override
    public String visitVariableDeclaration(
            MiniLangParser.VariableDeclarationContext ctx) {

        String name = ctx.ID().getText();
        String type = ctx.type().getText();

        if (symbolTable.contains(name)) {
            throw new RuntimeException(
                "Error semantico: la variable '" + name + "' ya fue declarada."
            );
        }

        if (ctx.expression() != null) {
            String expressionType = visit(ctx.expression());

            if (!compatible(type, expressionType)) {
                throw new RuntimeException(
                    "Error semantico: tipo incompatible al declarar '" + name + "'."
                );
            }
        }

        symbolTable.declare(name, null);
        variableTypes.put(name, type);

        return null;
    }

    // Asignacion de variables
    @Override
    public String visitAssignment(MiniLangParser.AssignmentContext ctx) {

        String name = ctx.ID().getText();

        if (!symbolTable.contains(name)) {
            throw new RuntimeException(
                "Error semantico: la variable '" + name + "' no fue declarada."
            );
        }

        String expectedType = variableTypes.get(name);
        String actualType = visit(ctx.expression());

        if (!compatible(expectedType, actualType)) {
            throw new RuntimeException(
                "Error semantico: tipo incompatible en la asignacion de '" + name + "'."
            );
        }

        return null;
    }

    // Verificar condiciones de SI
    @Override
    public String visitIfStatement(MiniLangParser.IfStatementContext ctx) {

        String conditionType = visit(ctx.expression());

        if (!"bool".equals(conditionType)) {
            throw new RuntimeException(
                "Error semantico: la condicion de 'si' debe ser booleana."
            );
        }

        return visitChildren(ctx) == null ? null : null;
    }

    // Verificar condiciones de MIENTRAS
    @Override
    public String visitWhileStatement(MiniLangParser.WhileStatementContext ctx) {

        String conditionType = visit(ctx.expression());

        if (!"bool".equals(conditionType)) {
            throw new RuntimeException(
                "Error semantico: la condicion de 'mientras' debe ser booleana."
            );
        }

        return visit(ctx.block());
    }

    // Analizar expresiones
    @Override
    public String visitExpression(MiniLangParser.ExpressionContext ctx) {
        return visit(ctx.logicalOrExpression());
    }

    @Override
    public String visitLogicalOrExpression(
            MiniLangParser.LogicalOrExpressionContext ctx) {

        return checkBinary(ctx, "bool", "||");
    }

    @Override
    public String visitLogicalAndExpression(
            MiniLangParser.LogicalAndExpressionContext ctx) {

        return checkBinary(ctx, "bool", "&&");
    }

    @Override
    public String visitEqualityExpression(
            MiniLangParser.EqualityExpressionContext ctx) {

        if (ctx.getChildCount() == 1) {
            return visit(ctx.getChild(0));
        }

        String first = visit(ctx.getChild(0));

        for (int i = 1; i < ctx.getChildCount(); i += 2) {
            String next = visit(ctx.getChild(i + 1));

            if (!compatible(first, next)) {
                throw new RuntimeException(
                    "Error semantico: tipos incompatibles en comparacion."
                );
            }
        }

        return "bool";
    }

    @Override
    public String visitRelationalExpression(
            MiniLangParser.RelationalExpressionContext ctx) {

        if (ctx.getChildCount() == 1) {
            return visit(ctx.getChild(0));
        }

        String first = visit(ctx.getChild(0));

        if (!isNumeric(first)) {
            throw new RuntimeException(
                "Error semantico: la comparacion requiere numeros."
            );
        }

        for (int i = 1; i < ctx.getChildCount(); i += 2) {
            String next = visit(ctx.getChild(i + 1));

            if (!isNumeric(next)) {
                throw new RuntimeException(
                    "Error semantico: la comparacion requiere numeros."
                );
            }
        }

        return "bool";
    }

    @Override
    public String visitAdditiveExpression(
            MiniLangParser.AdditiveExpressionContext ctx) {

        return checkArithmetic(ctx);
    }

    @Override
    public String visitMultiplicativeExpression(
            MiniLangParser.MultiplicativeExpressionContext ctx) {

        return checkArithmetic(ctx);
    }

    // Expresiones con operadores aritmeticos
    private String checkArithmetic(ParseTree ctx) {

        if (ctx.getChildCount() == 1) {
            return visit(ctx.getChild(0));
        }

        String result = visit(ctx.getChild(0));

        if (!isNumeric(result)) {
            throw new RuntimeException(
                "Error semantico: operacion aritmetica con tipo invalido."
            );
        }

        for (int i = 1; i < ctx.getChildCount(); i += 2) {
            String next = visit(ctx.getChild(i + 1));

            if (!isNumeric(next)) {
                throw new RuntimeException(
                    "Error semantico: operacion aritmetica con tipo invalido."
                );
            }

            if ("real".equals(next)) {
                result = "real";
            }
        }

        return result;
    }

    // Operadores logicos
    private String checkBinary(ParseTree ctx, String expected, String operator) {

        if (ctx.getChildCount() == 1) {
            return visit(ctx.getChild(0));
        }

        for (int i = 0; i < ctx.getChildCount(); i += 2) {
            String type = visit(ctx.getChild(i));

            if (!expected.equals(type)) {
                throw new RuntimeException(
                    "Error semantico: el operador '" + operator +
                    "' requiere valores booleanos."
                );
            }
        }

        return expected;
    }

    // Expresiones unarias
    @Override
    public String visitUnaryExpression(
            MiniLangParser.UnaryExpressionContext ctx) {

        if (ctx.getChildCount() == 1) {
            return visit(ctx.getChild(0));
        }

        String operator = ctx.getChild(0).getText();
        String type = visit(ctx.getChild(1));

        if (operator.equals("-") && isNumeric(type)) {
            return type;
        }

        if (operator.equals("!") && "bool".equals(type)) {
            return "bool";
        }

        throw new RuntimeException(
            "Error semantico: operador unario incompatible."
        );
    }

    // Valores literales e identificadores
    @Override
    public String visitPrimaryExpression(
            MiniLangParser.PrimaryExpressionContext ctx) {

        if (ctx.INT_LITERAL() != null) {
            return "entero";
        }

        if (ctx.REAL_LITERAL() != null) {
            return "real";
        }

        if (ctx.STRING_LITERAL() != null) {
            return "palabra";
        }

        if (ctx.BOOL_LITERAL() != null) {
            return "bool";
        }

        if (ctx.ID() != null) {
            String name = ctx.ID().getText();

            if (!symbolTable.contains(name)) {
                throw new RuntimeException(
                    "Error semantico: la variable '" + name + "' no fue declarada."
                );
            }

            return variableTypes.get(name);
        }

        return visit(ctx.expression());
    }

    // Comprobar compatibilidad de tipos
    private boolean compatible(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }

        if (expected.equals(actual)) {
            return true;
        }

        return expected.equals("real") && actual.equals("entero");
    }

    private boolean isNumeric(String type) {
        return "entero".equals(type) || "real".equals(type);
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }
}
