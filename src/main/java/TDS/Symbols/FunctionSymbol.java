package TDS.Symbols;

import TDS.FunctionSymbolTable;
import TDS.Symbol;
import TDS.SymbolTable;

import java.util.List;
import java.util.Map;

public class FunctionSymbol extends Symbol {
    private SymbolType returnType;
    private FunctionSymbolTable localSymbolTable;
    private List<Symbol> parameters;

    public FunctionSymbol(SymbolTable globalSymbolsTable, String name, SymbolType returnType, int line, List<Symbol> parameters) {
        super(name, SymbolType.FUNCTION, line);
        this.returnType = returnType;
        this.localSymbolTable = new FunctionSymbolTable(globalSymbolsTable);
        this.parameters = parameters;
    }

    public FunctionSymbolTable getLocalSymbolTable() {
        return localSymbolTable;
    }

    public SymbolType getReturnType() {
        return returnType;
    }

    @Override
    public String toString() {
        if (this.getAddress() == null) {
            return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", return type : " + getReturnType() + "}";
        }
        return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", address : " + getAddress() + ", return type : " + getReturnType() + "}";
    }

}
