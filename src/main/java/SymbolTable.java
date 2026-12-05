

import java.util.HashMap;
import java.util.Map;

public class SymbolTable {

    private Map<String, Object> symbols;

    public SymbolTable() {
        symbols = new HashMap<>();
    }

    // Declarar una variable
    public void declare(String name, Object value) {
        if (symbols.containsKey(name)) {
            throw new RuntimeException(
                "Error semantico: la variable '" + name + "' ya fue declarada."
            );
        }

        symbols.put(name, value);
    }

    // Obtener el valor de una variable
    public Object get(String name) {
        if (!symbols.containsKey(name)) {
            throw new RuntimeException(
                "Error semantico: la variable '" + name + "' no fue declarada."
            );
        }

        return symbols.get(name);
    }

    // Modificar el valor de una variable
    public void assign(String name, Object value) {
        if (!symbols.containsKey(name)) {
            throw new RuntimeException(
                "Error semantico: la variable '" + name + "' no fue declarada."
            );
        }

        symbols.put(name, value);
    }

    // Verificar si una variable existe
    public boolean contains(String name) {
        return symbols.containsKey(name);
    }

    // Mostrar todas las variables
    public void printSymbols() {
        System.out.println(symbols);
    }
}
