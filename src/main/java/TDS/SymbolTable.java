package TDS;

import TDS.Symbols.*;
import java.util.*;

public class SymbolTable {
    private LinkedHashMap<String, Symbol> globalSymbols;


    public SymbolTable() {
        globalSymbols = new LinkedHashMap<>();
    }

    public void addSymbol(String name, SymbolType type, int line, String value) throws IllegalArgumentException {
        if (type.equals(SymbolType.STRING)) {
            globalSymbols.put(name, new StringSymbol(name, line, value));
        }
        else {
            throw new IllegalArgumentException("Invalid type for String value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, String address, String value) throws IllegalArgumentException {
        if (type.equals(SymbolType.STRING)) {
            globalSymbols.put(name, new StringSymbol(name, line, address, value));
        }
        else {
            throw new IllegalArgumentException("Invalid type for String value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, int value) throws IllegalArgumentException {
        if (type.equals(SymbolType.INTEGER)) {
            globalSymbols.put(name, new IntegerSymbol(name, line, value));
        }
        else {
            throw new IllegalArgumentException("Invalid type for int value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, String address, int value) throws IllegalArgumentException {
        if (type.equals(SymbolType.INTEGER)) {
            globalSymbols.put(name, new IntegerSymbol(name, line, address, value));
        }
        else {
            throw new IllegalArgumentException("Invalid type for int value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, boolean value) throws IllegalArgumentException {
        if (type.equals(SymbolType.BOOLEAN)) {
            globalSymbols.put(name, new BooleanSymbol(name, line, value));
        }
        else {
            throw new IllegalArgumentException("Invalid type for boolean value");
        }
    }

    public void addSymbol(String name, SymbolType type, int line, String address, boolean value) throws IllegalArgumentException {
        if (type.equals(SymbolType.BOOLEAN)) {
            globalSymbols.put(name, new BooleanSymbol(name, line, address, value));
        }
        else {
            throw new IllegalArgumentException("Invalid type for boolean value");
        }
    }


    public void addFunctionSymbol(String name, SymbolType returnType, int line) {
        globalSymbols.put(name, new FunctionSymbol(name, returnType, line));
    }

    public Symbol lookup(String name) {
        return globalSymbols.get(name);
    }

    public void printSymbolTable() {
        for (Map.Entry<String, Symbol> entry : globalSymbols.entrySet()) {
            System.out.println("    " + entry.getKey() + " -> " + entry.getValue());
        }
    }

    public static void main(String[] args) {
        try {
            SymbolTable symbolTable = new SymbolTable();
            symbolTable.addSymbol("x", SymbolType.INTEGER, 1, "00" , 4);
            symbolTable.addSymbol("y", SymbolType.STRING, 2, "Bonjour");
            symbolTable.addFunctionSymbol("fonction", SymbolType.INTEGER, 3);
            symbolTable.printSymbolTable();
            Symbol Symbol1 = symbolTable.lookup("fonction");
            if (Symbol1 instanceof FunctionSymbol) {
                FunctionSymbol functionSymbol = (FunctionSymbol) Symbol1;
                functionSymbol.getLocalSymbolTable().addSymbol("z", SymbolType.INTEGER, 1, 4);
                functionSymbol.getLocalSymbolTable().printSymbolTable();
            }

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

    }
}