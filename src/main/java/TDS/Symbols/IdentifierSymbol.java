package TDS.Symbols;

import TDS.Symbol;

public class IdentifierSymbol extends Symbol {
    private String value;

    public IdentifierSymbol(String name, int line, String value) {
        super(name, SymbolType.IDENTIFIER, line);
        this.value = value;
    }

    public IdentifierSymbol(String name, int line, int offset, String value) {
        super(name, SymbolType.IDENTIFIER, line, offset);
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
