package TDS.Symbols;

import TDS.Symbol;

public class IntegerSymbol extends Symbol {
    private int value;

    public IntegerSymbol(String name, int line, int value) {
        super(name, SymbolType.INTEGER, line);
        this.value = value;
    }

    public IntegerSymbol(String name, int line, String address, int value) {
        super(name, SymbolType.INTEGER, line, address);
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
        if (this.getAddress() == null) {
            return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", value : " + getValue() + "}";
        }
        return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", address : " + getAddress() + ", value : " + getValue() + "}";
    }
}
