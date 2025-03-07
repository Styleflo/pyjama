package TDS.Symbols;

import TDS.FunctionSymbolTable;
import TDS.Symbol;
import TDS.SymbolTable;

import java.util.Map;

public class FunctionSymbol extends Symbol {
    private SymbolType returnType;
    private FunctionSymbolTable localSymbolTable;

    public FunctionSymbol(SymbolTable globalSymbolsTable, String name, int line) {
        super(name, SymbolType.FUNCTION, line);
        this.localSymbolTable = new FunctionSymbolTable(globalSymbolsTable);
    }

    public FunctionSymbolTable getLocalSymbolTable() {
        return localSymbolTable;
    }

    @Override
    public String toString() {
        if (this.getAddress() == null) {
            return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + "}";
        }
        return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", address : " + getAddress() + "}";
    }

}
