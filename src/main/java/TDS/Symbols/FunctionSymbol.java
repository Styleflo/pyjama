package TDS.Symbols;

import TDS.FunctionSymbolTable;
import TDS.Symbol;
import TDS.SymbolTable;

import java.util.List;

public class FunctionSymbol extends Symbol {
    private SymbolType returnType;
    private List<Symbol> parameters;
    private FunctionSymbolTable localSymbolTable;

    public FunctionSymbol(SymbolTable globalSymbolsTable, String name, SymbolType returnType, int line, List<Symbol> parameters) {
        super(name, SymbolType.FUNCTION, line);
        this.returnType = returnType != null ? returnType : SymbolType.INTEGER;
        this.localSymbolTable = new FunctionSymbolTable(globalSymbolsTable, parameters);
        this.parameters = parameters;
    }

    public FunctionSymbolTable getLocalSymbolTable() {
        return localSymbolTable;
    }

    public void setLocalSymbolTable(FunctionSymbolTable localSymbolTable) {
        this.localSymbolTable = localSymbolTable;
    }

    public SymbolType getReturnType() {
        return returnType;
    }

    public void setReturnType(SymbolType returnType) {
        this.returnType = returnType;
    }

    public List<Symbol> getParameters() {
        return parameters;
    }

    public void setParameters(List<Symbol> parameters) {
        this.parameters = parameters;
    }

    @Override
    public String toString() {
        if (this.parameters == null) {
            return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", offset : " + getOffset() + ", return type : " + getReturnType() + "}";
        }

        return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", offset : " + getOffset() + ", return type : " + getReturnType() + ", parameters : " + getParameters().toString() + "}";
    }

}
