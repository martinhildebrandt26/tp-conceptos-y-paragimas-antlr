

import java.util.Objects;
import org.antlr.v4.runtime.tree.ParseTree;

public class Interpreter extends MiniLangBaseVisitor<Object> {

    private final SymbolTable symbolTable;

    public Interpreter() {
        symbolTable = new SymbolTable();
    }

    // Ejecutar el programa completo
    @Override
    public Object visitProgram(MiniLangParser.ProgramContext ctx) {
        for (int i = 0; i < ctx.statement().size(); i++) {
            visit(ctx.statement(i));
        }
        return null;
    }

    // Ejecutar instrucciones
    @Override
    public Object visitStatement(MiniLangParser.StatementContext ctx) {
        return visit(ctx.getChild(0));
    }

    // Declarar variables
    @Override
    public Object visitVariableDeclaration(
            MiniLangParser.VariableDeclarationContext ctx) {

        String name = ctx.ID().getText();
        String type = ctx.type().getText();

        Object value;

        if (ctx.expression() != null) {
            value = visit(ctx.expression());
        } else {
            switch (type) {
                case "entero":
                    value = 0;
                    break;
                case "real":
                    value = 0.0;
                    break;
                case "palabra":
                    value = "";
                    break;
                case "bool":
                    value = false;
                    break;
                default:
                    throw new RuntimeException("Tipo desconocido: " + type);
            }
        }

        symbolTable.declare(name, value);
        return null;
    }

    // Asignar valores
    @Override
    public Object visitAssignment(MiniLangParser.AssignmentContext ctx) {
        String name = ctx.ID().getText();
        Object value = visit(ctx.expression());

        symbolTable.assign(name, value);

        return null;
    }

    // Imprimir valores
    @Override
    public Object visitPrintStatement(
            MiniLangParser.PrintStatementContext ctx) {

        Object value = visit(ctx.expression());
        System.out.println(value);

        return null;
    }

    // Ejecutar SI - SINO
    @Override
    public Object visitIfStatement(MiniLangParser.IfStatementContext ctx) {

        boolean condition = asBoolean(visit(ctx.expression()));

        if (condition) {
            visit(ctx.block(0));
        } else if (ctx.block().size() > 1) {
            visit(ctx.block(1));
        }

        return null;
    }

    // Ejecutar MIENTRAS
    @Override
    public Object visitWhileStatement(
            MiniLangParser.WhileStatementContext ctx) {

        while (asBoolean(visit(ctx.expression()))) {
            visit(ctx.block());
        }

        return null;
    }

    // Ejecutar bloques
    @Override
    public Object visitBlock(MiniLangParser.BlockContext ctx) {
        for (int i = 0; i < ctx.statement().size(); i++) {
            visit(ctx.statement(i));
        }
        return null;
    }

    // Expresiones
    @Override
    public Object visitExpression(MiniLangParser.ExpressionContext ctx) {
        return visit(ctx.logicalOrExpression());
    }

    
// Operador OR
@Override
public Object visitLogicalOrExpression(
        MiniLangParser.LogicalOrExpressionContext ctx) {

    Object result = visit(ctx.logicalAndExpression(0));

    for (int i = 1; i < ctx.logicalAndExpression().size(); i++) {
        if (asBoolean(result)) {
            return true;
        }

        result = visit(ctx.logicalAndExpression(i));
    }

    if (ctx.logicalAndExpression().size() == 1) {
        return result;
    }

    return asBoolean(result);
}

// Operador AND
@Override
public Object visitLogicalAndExpression(
        MiniLangParser.LogicalAndExpressionContext ctx) {

    Object result = visit(ctx.equalityExpression(0));

    for (int i = 1; i < ctx.equalityExpression().size(); i++) {
        if (!asBoolean(result)) {
            return false;
        }

        result = visit(ctx.equalityExpression(i));
    }

    if (ctx.equalityExpression().size() == 1) {
        return result;
    }

    return asBoolean(result);
}


    // Comparaciones de igualdad
    @Override
    public Object visitEqualityExpression(
            MiniLangParser.EqualityExpressionContext ctx) {

        Object result = visit(ctx.relationalExpression(0));

        for (int i = 1; i < ctx.relationalExpression().size(); i++) {
            String operator = ctx.getChild(2 * i - 1).getText();
            Object right = visit(ctx.relationalExpression(i));

            boolean equal = areEqual(result, right);

            result = operator.equals("==") ? equal : !equal;
        }

        return result;
    }

    // Comparaciones numéricas
    @Override
    public Object visitRelationalExpression(
            MiniLangParser.RelationalExpressionContext ctx) {

        Object result = visit(ctx.additiveExpression(0));

        for (int i = 1; i < ctx.additiveExpression().size(); i++) {
            String operator = ctx.getChild(2 * i - 1).getText();
            Object right = visit(ctx.additiveExpression(i));

            double leftNumber = asNumber(result);
            double rightNumber = asNumber(right);

            switch (operator) {
                case "<":
                    result = leftNumber < rightNumber;
                    break;
                case ">":
                    result = leftNumber > rightNumber;
                    break;
                case "<=":
                    result = leftNumber <= rightNumber;
                    break;
                case ">=":
                    result = leftNumber >= rightNumber;
                    break;
            }
        }

        return result;
    }

    // Sumas y restas
    @Override
    public Object visitAdditiveExpression(
            MiniLangParser.AdditiveExpressionContext ctx) {

        Object result = visit(ctx.multiplicativeExpression(0));

        for (int i = 1; i < ctx.multiplicativeExpression().size(); i++) {
            String operator = ctx.getChild(2 * i - 1).getText();
            Object right = visit(ctx.multiplicativeExpression(i));

            if (operator.equals("+")) {
                result = add(result, right);
            } else {
                result = subtract(result, right);
            }
        }

        return result;
    }

    // Multiplicaciones y divisiones
    @Override
    public Object visitMultiplicativeExpression(
            MiniLangParser.MultiplicativeExpressionContext ctx) {

        Object result = visit(ctx.unaryExpression(0));

        for (int i = 1; i < ctx.unaryExpression().size(); i++) {
            String operator = ctx.getChild(2 * i - 1).getText();
            Object right = visit(ctx.unaryExpression(i));

            if (operator.equals("*")) {
                result = multiply(result, right);
            } else {
                double divisor = asNumber(right);

                if (divisor == 0) {
                    throw new RuntimeException("Error: division por cero.");
                }

                result = asNumber(result) / divisor;
            }
        }

        return result;
    }

    // Operadores unarios
    @Override
    public Object visitUnaryExpression(
            MiniLangParser.UnaryExpressionContext ctx) {

        if (ctx.getChildCount() == 1) {
            return visit(ctx.primaryExpression());
        }

        String operator = ctx.getChild(0).getText();
        Object value = visit(ctx.unaryExpression());

        if (operator.equals("-")) {
            if (value instanceof Integer) {
                return -(Integer) value;
            }
            return -asNumber(value);
        }

        if (operator.equals("!")) {
            return !asBoolean(value);
        }

        return value;
    }

    // Valores básicos: números, textos, booleanos y variables
    @Override
    public Object visitPrimaryExpression(
            MiniLangParser.PrimaryExpressionContext ctx) {

        if (ctx.INT_LITERAL() != null) {
            return Integer.parseInt(ctx.INT_LITERAL().getText());
        }

        if (ctx.REAL_LITERAL() != null) {
            return Double.parseDouble(ctx.REAL_LITERAL().getText());
        }

        if (ctx.STRING_LITERAL() != null) {
            String text = ctx.STRING_LITERAL().getText();

            return text.substring(1, text.length() - 1)
                    .replace("\\n", "\n")
                    .replace("\\t", "\t")
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\");
        }

        if (ctx.BOOL_LITERAL() != null) {
            return ctx.BOOL_LITERAL().getText().equals("verdadero");
        }

        if (ctx.ID() != null) {
            return symbolTable.get(ctx.ID().getText());
        }

        return visit(ctx.expression());
    }

    // Operaciones auxiliares

    private double asNumber(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }

        throw new RuntimeException("Error: se esperaba un numero.");
    }

    private boolean asBoolean(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value;
        }

        throw new RuntimeException("Error: se esperaba un booleano.");
    }

    private boolean areEqual(Object a, Object b) {
        if (a instanceof Number && b instanceof Number) {
            return Double.compare(
                ((Number) a).doubleValue(),
                ((Number) b).doubleValue()
            ) == 0;
        }

        return Objects.equals(a, b);
    }

    private Object add(Object a, Object b) {
        if (a instanceof Integer && b instanceof Integer) {
            return (Integer) a + (Integer) b;
        }

        return asNumber(a) + asNumber(b);
    }

    private Object subtract(Object a, Object b) {
        if (a instanceof Integer && b instanceof Integer) {
            return (Integer) a - (Integer) b;
        }

        return asNumber(a) - asNumber(b);
    }

    private Object multiply(Object a, Object b) {
        if (a instanceof Integer && b instanceof Integer) {
            return (Integer) a * (Integer) b;
        }

        return asNumber(a) * asNumber(b);
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }
}
