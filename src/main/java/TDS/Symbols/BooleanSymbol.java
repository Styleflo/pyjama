package TDS.Symbols;

import TDS.Symbol;

public class BooleanSymbol extends Symbol {
    private boolean value;

    public BooleanSymbol(String name, int line, boolean value) {
        super(name, SymbolType.BOOLEAN, line);
        this.value = value;
    }

    public BooleanSymbol(String name, int line, String address, boolean value) {
        super(name, SymbolType.BOOLEAN, line, address);
        this.value = value;
    }

    public boolean getValue() {
        return value;
    }

    public void setValue(boolean value) {
        this.value = value;
    }

    @Override
    public String toString() {
        if (this.getAddress() == null) {
            return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", value : " + getValue() + "}";
        }
        return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", address : " + getAddress() + ", value : " + getValue() + "}";
    }
}
