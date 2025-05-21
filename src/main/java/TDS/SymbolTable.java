package TDS;


import TDS.Symbols.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SymbolTable {
    public int imbrication_number;
    public int block_number;
    public LinkedHashMap<String, Symbol> globalSymbols;

    public SymbolTable() {
        globalSymbols = new LinkedHashMap<>();
    }

    public static void main(String[] args) {
        try {
            SymbolTable symbolTable = new SymbolTable();
            symbolTable.addSymbol("x", SymbolType.INTEGER, 1, 4);
            symbolTable.addSymbol("y", SymbolType.STRING, 2, "Bonjour");
            Symbol x = new Symbol("z", 1);
            List<Symbol> parameters = new ArrayList<>();
            parameters.add(x);
            symbolTable.addFunctionSymbol("fonction", 3, parameters);
            Symbol Symbol1 = symbolTable.lookup("fonction");
            if (Symbol1.getType().equals(SymbolType.FUNCTION)) {
                FunctionSymbol functionSymbol = (FunctionSymbol) Symbol1;
                functionSymbol.getLocalSymbolTable().addSymbol("z", SymbolType.INTEGER, 4, 4);
            }
            symbolTable.addSymbol("baba", SymbolType.BOOLEAN, 5, true);
            symbolTable.printSymbolTable(true);

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

    }

    public void addSymbol(String name, SymbolType type, int line, String value) throws IllegalArgumentException {
        if (type.equals(SymbolType.STRING)) {
            globalSymbols.put(name, new StringSymbol(name, line, value));
        } else {
            System.out.println(name);
            throw new IllegalArgumentException("Invalid type for String value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, int offset, String value) throws IllegalArgumentException {
        if (type.equals(SymbolType.STRING)) {
            globalSymbols.put(name, new StringSymbol(name, line, offset, value));
        } else {
            throw new IllegalArgumentException("Invalid type for String value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, int value) throws IllegalArgumentException {
        if (type.equals(SymbolType.INTEGER)) {
            globalSymbols.put(name, new IntegerSymbol(name, line, value));
        } else {
            throw new IllegalArgumentException("Invalid type for int value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, int offset, int value) throws IllegalArgumentException {
        if (type.equals(SymbolType.INTEGER)) {
            globalSymbols.put(name, new IntegerSymbol(name, line, offset, value));
        } else {
            throw new IllegalArgumentException("Invalid type for int value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, boolean value) throws IllegalArgumentException {
        if (type.equals(SymbolType.BOOLEAN)) {
            globalSymbols.put(name, new BooleanSymbol(name, line, value));
        } else {
            throw new IllegalArgumentException("Invalid type for boolean value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line) throws IllegalArgumentException {
        if (type.equals(SymbolType.IDENTIFIER)) {
            globalSymbols.put(name, new IdentifierSymbol(name, line));
        } else {
            throw new IllegalArgumentException("Invalid type for indentifier value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, int offset, boolean value) throws IllegalArgumentException {
        if (type.equals(SymbolType.BOOLEAN)) {
            globalSymbols.put(name, new BooleanSymbol(name, line, offset, value));
        } else {
            throw new IllegalArgumentException("Invalid type for boolean value");
        }
    }

    public void addSymbol_identifier(String name, SymbolType type, int line) throws IllegalArgumentException {
        if (type.equals(SymbolType.IDENTIFIER)) {
            globalSymbols.put(name, new IdentifierSymbol(name, line));
        } else {
            throw new IllegalArgumentException("Invalid type for identifier value");
        }
    }

    public void addSymbol_identifier(String name, SymbolType type, int line, int offset) throws IllegalArgumentException {
        if (type.equals(SymbolType.IDENTIFIER)) {
            globalSymbols.put(name, new IdentifierSymbol(name, line, offset));
        } else {
            throw new IllegalArgumentException("Invalid type for identifier value");
        }
    }

    public void addFunctionSymbol(String name, SymbolType returnType, int line, List<Symbol> parameters) {
        globalSymbols.put(name, new FunctionSymbol(this, name, returnType, line, parameters));
    }

    public void addFunctionSymbol(String name, int line, List<Symbol> parameters) {
        if (!symbolfunctionexist(name)) {
            globalSymbols.put(name, new FunctionSymbol(this, name, null, line, parameters));

        } else {
            throw new IllegalArgumentException("Symbol table already contains a function with this name");
        }
    }

    public void addFunctionSymbol(String name, int line) {
        globalSymbols.put(name, new FunctionSymbol(this, name, null, line, null));
    }

    public boolean symbolfunctionexist(String name) {
        return globalSymbols.containsKey(name);
    }

    public Symbol lookup(String name) {
        if (globalSymbols.containsKey(name)) {
            return globalSymbols.get(name);
        }
        throw new IllegalArgumentException("Symbol does not exist");
    }

    public Symbol lookup(String name, boolean withlocal) {
        if (globalSymbols.containsKey(name)) {
            return globalSymbols.get(name);
        }
        if (withlocal) {
            for (Map.Entry<String, Symbol> entry : globalSymbols.entrySet()) {
                if (entry.getValue().getType().equals(SymbolType.FUNCTION)) {
                    FunctionSymbol functionSymbol = (FunctionSymbol) entry.getValue();
                     Symbol symbol = functionSymbol.getLocalSymbolTable().lookup(name, true);
                     if (symbol != null) {
                         return symbol;
                     }
                }
            }
        }
        throw new IllegalArgumentException("Symbol does not exist");
    }

    public void printSymbolTable() {
        System.out.println("\n====Symbol Table=====");
        System.out.println("Block number: " + block_number);
        System.out.println("Imbrication number: " + imbrication_number);
        for (Map.Entry<String, Symbol> entry : globalSymbols.entrySet()) {
            if (entry.getValue().getType().equals(SymbolType.FUNCTION)) {
                System.out.println("▶ " + entry.getKey() + " -> " + entry.getValue());
            } else {
                printEntry(entry, 0);
            }
        }
    }

    public void printSymbolTable(boolean detailed) {
        System.out.println("\n===== Global Symbol Table =====");
        for (Map.Entry<String, Symbol> entry : globalSymbols.entrySet()) {
            if (detailed && entry.getValue().getType().equals(SymbolType.FUNCTION)) {
                System.out.println("▼ " + entry.getKey() + " -> " + entry.getValue());
                FunctionSymbol functionSymbol = (FunctionSymbol) entry.getValue();
                functionSymbol.getLocalSymbolTable().printSymbolTable(1);
            } else {
                printEntry(entry, 0);
            }
        }
    }

    private void printEntry(Map.Entry<String, Symbol> entry, int indentLevel) {
        String indent = "    ".repeat(indentLevel);
        System.out.println(indent + "• " + entry.getKey() + " -> " + entry.getValue());
    }
}
