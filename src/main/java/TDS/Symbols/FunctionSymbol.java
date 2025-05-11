package TDS.Symbols;

import TDS.FunctionSymbolTable;
import TDS.Symbol;
import TDS.SymbolTable;

import java.util.List;
import java.util.Map;

public class FunctionSymbol extends Symbol {
    private SymbolType returnType;
    private List<Symbol> parameters;
    private FunctionSymbolTable localSymbolTable;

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

    public List<Symbol> getParameters() {
        return parameters;
    }

    public void setReturnType(SymbolType returnType) {
        this.returnType = returnType;
    }

    public void setParameters(List<Symbol> parameters) {
        this.parameters = parameters;
    }

    public void setLocalSymbolTable(FunctionSymbolTable localSymbolTable) {
        this.localSymbolTable = localSymbolTable;
    }

    @Override
    public String toString() {
        if (this.getAddress() == null && this.parameters == null) {
            return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", return type : " + getReturnType() + "}";
        }
        if (this.getAddress() == null) {
            return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", return type : " + getReturnType() + ", parameters : " + getParameters().toString() + "}";
        }
        return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", address : " + getAddress() + ", return type : " + getReturnType() + ", parameters : " + getParameters().toString() + "}";
    }

}
