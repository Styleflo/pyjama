package TDS.Symbols;

import TDS.Symbol;

public class BooleanSymbol extends Symbol {
    private boolean value;

    public BooleanSymbol(String name, int line, boolean value) {
        super(name, SymbolType.BOOLEAN, line);
        this.value = value;
    }

    public BooleanSymbol(String name, int line, int offset, boolean value) {
        super(name, SymbolType.BOOLEAN, line, offset);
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
        return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", address : " + getOffset() + ", value : " + getValue() + "}";
    }
}
