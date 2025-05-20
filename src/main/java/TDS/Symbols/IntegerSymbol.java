package TDS.Symbols;

import TDS.Symbol;

public class IntegerSymbol extends Symbol {
    private int value;

    public IntegerSymbol(String name, int line, int value) {
        super(name, SymbolType.INTEGER, line);
        this.value = value;
    }

    public IntegerSymbol(String name, int line, int offset, int value) {
        super(name, SymbolType.INTEGER, line, offset);
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", offet : " + getOffset() + ", value : " + getValue() + "}";
    }
}
