package TDS.Symbols;

import TDS.FunctionSymbolTable;
import TDS.Symbol;

public class FunctionSymbol extends Symbol {
    private FunctionSymbolTable localSymbolTable;

    public FunctionSymbol(String name, SymbolType returnType, int line) {
        super(name, returnType, line);
        this.localSymbolTable = new FunctionSymbolTable();
    }

    public FunctionSymbolTable getLocalSymbolTable() {
        return localSymbolTable;
    }

}
