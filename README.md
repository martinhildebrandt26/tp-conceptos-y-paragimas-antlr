# Intérprete MiniLang - Trabajo Práctico Cuatrimestral

**Materia:** Conceptos y Paradigmas de Lenguajes de Programación (2026)  
**Carrera:** Licenciatura en Sistemas  
**Equipo Docente:** Ing. Elida Leoni / Lic. Tomas Silvestre  
* **Alumno** Martin Hildebrandt

---

## Descripción del Lenguaje
**MiniLang** es un lenguaje de programación imperativo, estáticamente tipado y diseñado con palabras clave en español. Permite la declaración de variables, evaluación de expresiones complejas, control de flujo condicional e iterativo y salida estándar por consola.

### Características Principales
* **Tipos de datos:** `entero` (números enteros), `real` (números de punto flotante), `palabra` (cadenas de texto) y `bool` (valores booleanos `verdadero` y `falso`).
* **Variables:** Declaración explícita con tipo (`variable nombre : tipo;`) e inicialización opcional (`variable nombre : tipo = valor;`).
* **Comentarios:** Soporte para comentarios de una sola línea utilizando `//`, los cuales son ignorados en el análisis léxico.
* **Expresiones:**
  * *Aritméticas:* Suma (`+`), resta (`-`), multiplicación (`*`), división (`/`) y negación unaria (`-`).
  * *Relacionales:* Mayor (`>`), menor (`<`), mayor o igual (`>=`), menor o igual (`<=`), igualdad (`==`) y desigualdad (`!=`).
  * *Lógicas:* Conjunción (`&&`), disyunción (`||`) y negación (`!`).
* **Estructuras de control:**
  * Condicional `si` con rama alternativa opcional `sino`.
  * Bucle `mientras` con evaluación de condición booleana al inicio de cada iteración.
* **Salida por consola:** Instrucción `imprimir(expresion);`.

---

## Decisiones de Diseño y Arquitectura
1. **Separación de fases:** El procesamiento del código fuente se divide en cuatro etapas secuenciales: análisis léxico, análisis sintáctico, análisis semántico y ejecución.
2. **ANTLR4 y Patrón Visitor:** Se utiliza ANTLR 4.13.1 para generar automáticamente el lexer, el parser y el árbol sintáctico a partir de `MiniLang.g4`. Para recorrer el árbol se implementó el patrón *Visitor* (`<visitor>true</visitor>`), separando la validación de reglas de la ejecución real.
3. **Tabla de Símbolos y Validaciones Semánticas (`SymbolTable` y `SemanticAnalyzer`):** Antes de interpretar el programa, se recorre el árbol verificando:
   * Uso de variables no declaradas.
   * Redeclaración de variables existentes en el mismo ámbito.
   * Incompatibilidad de tipos en asignaciones, operaciones y condiciones de `si` / `mientras` (que exigen expresiones de tipo `bool`).
   * División por cero.
4. **Precedencia de Operadores:** Definida directamente en las reglas de la gramática (`primaryExpression` $\rightarrow$ `unaryExpression` $\rightarrow$ `multiplicativeExpression` $\rightarrow$ `additiveExpression` $\rightarrow$ `relationalExpression` $\rightarrow$ `equalityExpression` $\rightarrow$ `logicalAndExpression` $\rightarrow$ `logicalOrExpression`) para garantizar la evaluación matemática y lógica correcta sin ambigüedades.

---
## Instrucciones y recomendaciones de compilación

**La raíz del proyecto contiene el archivo "prueba.txt", cuyo contenido es leído y ejecutado por el intérprete. Se puede modificar este archivo para probar las distintas funcionalidades y validaciones del lenguaje. Para ejecutar el proyecto, primero es necesario compilar y generar las clases de ANTLR ejecutando en la terminal el comando "mvn compile". Luego, se puede utilizar la interfaz de Visual Studio Code para ejecutar la clase Main (ya configurada en el archivo launch.json del proyecto para leer "prueba.txt") o ejecutarlo desde la terminal con "mvn exec:java -Dexec.args=prueba.txt".**
---

## Estructura del Proyecto
El repositorio incluye únicamente el código fuente y la configuración del proyecto (excluyendo los archivos autogenerados por ANTLR en `target/`):

```text
tp-interprete/
├── pom.xml
├── prueba.txt
├── README.md
└── src/
    └── main/
        ├── antlr4/
        │   └── MiniLang.g4          # Definición léxica y sintáctica del lenguaje
        └── java/




            ├── Main.java            # Punto de entrada y lectura de archivo fuente
            ├── SymbolTable.java     # Gestión de variables, tipos y valores
            ├── SemanticAnalyzer.java# Validaciones semánticas previas a la ejecución
            └── Interpreter.java     # Ejecución del programa mediante Visitor
