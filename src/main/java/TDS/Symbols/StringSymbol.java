package TDS.Symbols;

import TDS.Symbol;

public class StringSymbol extends Symbol {
    private String value;

    public StringSymbol(String name, int line, String value) {
        super(name, SymbolType.STRING, line);
        this.value = value;
    }

    public StringSymbol(String name, int line, int offset, String value) {
        super(name, SymbolType.STRING, line, offset);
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
        return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", address : " + getOffset() + ", value : " + getValue() + "}";
    }
}
