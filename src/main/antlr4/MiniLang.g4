
grammar MiniLang;

// ==========================================
// REGLA PRINCIPAL
// ==========================================

program
    : statement* EOF
    ;

// ==========================================
// INSTRUCCIONES
// ==========================================

statement
    : variableDeclaration
    | assignment
    | printStatement
    | ifStatement
    | whileStatement
    ;

// ==========================================
// DECLARACION DE VARIABLES
// ==========================================

variableDeclaration
    : 'variable' ID ':' type ('=' expression)? ';'
    ;

// ==========================================
// TIPOS DE DATOS
// ==========================================

type
    : 'entero'
    | 'real'
    | 'palabra'
    | 'bool'
    ;

// ==========================================
// ASIGNACION
// ==========================================

assignment
    : ID '=' expression ';'
    ;

// ==========================================
// SALIDA POR CONSOLA
// ==========================================

printStatement
    : 'imprimir' '(' expression ')' ';'
    ;

// ==========================================
// CONDICIONAL SI - SINO
// ==========================================

ifStatement
    : 'si' '(' expression ')' block
      ('sino' block)?
    ;

// ==========================================
// BUCLE MIENTRAS
// ==========================================

whileStatement
    : 'mientras' '(' expression ')' block
    ;

// ==========================================
// BLOQUES DE INSTRUCCIONES
// ==========================================

block
    : '{' statement* '}'
    ;

// ==========================================
// EXPRESIONES LOGICAS
// ==========================================

expression
    : logicalOrExpression
    ;

logicalOrExpression
    : logicalAndExpression ('||' logicalAndExpression)*
    ;

logicalAndExpression
    : equalityExpression ('&&' equalityExpression)*
    ;

equalityExpression
    : relationalExpression (('==' | '!=') relationalExpression)*
    ;

relationalExpression
    : additiveExpression (('<' | '>' | '<=' | '>=') additiveExpression)*
    ;

// ==========================================
// OPERACIONES ARITMETICAS
// ==========================================

additiveExpression
    : multiplicativeExpression (('+' | '-') multiplicativeExpression)*
    ;

multiplicativeExpression
    : unaryExpression (('*' | '/') unaryExpression)*
    ;

unaryExpression
    : ('!' | '-') unaryExpression
    | primaryExpression
    ;

// ==========================================
// ELEMENTOS BASICOS DE UNA EXPRESION
// ==========================================

primaryExpression
    : INT_LITERAL
    | REAL_LITERAL
    | STRING_LITERAL
    | BOOL_LITERAL
    | ID
    | '(' expression ')'
    ;

// ==========================================
// TOKENS DEL LENGUAJE
// ==========================================

BOOL_LITERAL
    : 'verdadero'
    | 'falso'
    ;

REAL_LITERAL
    : [0-9]+ '.' [0-9]+
    ;

INT_LITERAL
    : [0-9]+
    ;

STRING_LITERAL
    : '"' ('\\' . | ~["\\\r\n])* '"'
    ;

ID
    : [a-zA-Z_] [a-zA-Z_0-9]*
    ;

// ==========================================
// COMENTARIOS
// ==========================================

LINE_COMMENT
    : '//' ~[\r\n]* -> skip
    ;

// ==========================================
// ESPACIOS EN BLANCO
// ==========================================

WS
    : [ \t\r\n]+ -> skip
    ;
