// Generated from MiniLang.g4 by ANTLR 4.13.1
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link MiniLangParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface MiniLangVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#program}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgram(MiniLangParser.ProgramContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#statement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStatement(MiniLangParser.StatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#variableDeclaration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVariableDeclaration(MiniLangParser.VariableDeclarationContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#type}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitType(MiniLangParser.TypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#assignment}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAssignment(MiniLangParser.AssignmentContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#printStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrintStatement(MiniLangParser.PrintStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#ifStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIfStatement(MiniLangParser.IfStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#whileStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWhileStatement(MiniLangParser.WhileStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#block}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBlock(MiniLangParser.BlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExpression(MiniLangParser.ExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#logicalOrExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLogicalOrExpression(MiniLangParser.LogicalOrExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#logicalAndExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLogicalAndExpression(MiniLangParser.LogicalAndExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#equalityExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEqualityExpression(MiniLangParser.EqualityExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#relationalExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRelationalExpression(MiniLangParser.RelationalExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#additiveExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAdditiveExpression(MiniLangParser.AdditiveExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#multiplicativeExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMultiplicativeExpression(MiniLangParser.MultiplicativeExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#unaryExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUnaryExpression(MiniLangParser.UnaryExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link MiniLangParser#primaryExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrimaryExpression(MiniLangParser.PrimaryExpressionContext ctx);
}