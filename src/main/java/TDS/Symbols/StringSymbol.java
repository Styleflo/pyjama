package TDS.Symbols;

import TDS.Symbol;

public class StringSymbol extends Symbol {
    private String value;

    public StringSymbol(String name, int line, String value) {
        super(name, SymbolType.STRING, line);
        this.value = value;
    }

    public StringSymbol(String name, int line, String address, String value) {
        super(name, SymbolType.STRING, line, address);
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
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
