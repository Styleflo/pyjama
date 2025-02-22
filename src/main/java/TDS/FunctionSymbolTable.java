package TDS;

import TDS.Symbols.BooleanSymbol;
import TDS.Symbols.IntegerSymbol;
import TDS.Symbols.StringSymbol;
import TDS.Symbols.SymbolType;

import java.util.*;

public class FunctionSymbolTable {
    private LinkedHashMap<String, Symbol> localSymbols;
    private SymbolTable globalSymbolsTable;


    public FunctionSymbolTable(SymbolTable globalSymbolsTable) {
        localSymbols = new LinkedHashMap<>();
        this.globalSymbolsTable = globalSymbolsTable;
    }

    public void addSymbol(String name, SymbolType type, int line, String value) throws IllegalArgumentException {
        if (type.equals(SymbolType.STRING)) {
            localSymbols.put(name, new StringSymbol(name, line, value));
        }
        else {
            throw new IllegalArgumentException("Invalid type for String value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, String address, String value) throws IllegalArgumentException {
        if (type.equals(SymbolType.STRING)) {
            localSymbols.put(name, new StringSymbol(name, line, address, value));
        }
        else {
            throw new IllegalArgumentException("Invalid type for String value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, int value) throws IllegalArgumentException {
        if (type.equals(SymbolType.INTEGER)) {
            localSymbols.put(name, new IntegerSymbol(name, line, value));
        }
        else {
            throw new IllegalArgumentException("Invalid type for int value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, String address, int value) throws IllegalArgumentException {
        if (type.equals(SymbolType.INTEGER)) {
            localSymbols.put(name, new IntegerSymbol(name, line, address, value));
        }
        else {
            throw new IllegalArgumentException("Invalid type for int value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, boolean value) throws IllegalArgumentException {
        if (type.equals(SymbolType.BOOLEAN)) {
            localSymbols.put(name, new BooleanSymbol(name, line, value));
        }
        else {
            throw new IllegalArgumentException("Invalid type for boolean value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, String address, boolean value) throws IllegalArgumentException {
        if (type.equals(SymbolType.BOOLEAN)) {
            localSymbols.put(name, new BooleanSymbol(name, line, address, value));
        }
        else {
            throw new IllegalArgumentException("Invalid type for boolean value");
        }
    }

    public Symbol lookup(String name) {
        Symbol symbol = localSymbols.get(name);
        if (symbol == null) {
            symbol = globalSymbolsTable.lookup(name);
        }
        return symbol;
    }




    public void printSymbolTable(int indentLevel) {
        for (Map.Entry<String, Symbol> entry : localSymbols.entrySet()) {
            printEntry(entry, indentLevel);
        }
    }

    private void printEntry(Map.Entry<String, Symbol> entry, int indentLevel) {
        String indent = "    ".repeat(indentLevel);
        System.out.println(indent + "• " + entry.getKey() + " -> " + entry.getValue());
    }

}
