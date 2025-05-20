package TDS.Symbols;

import TDS.Symbol;

public class IdentifierSymbol extends Symbol {

    public IdentifierSymbol(String name, int line) {
        super(name, SymbolType.IDENTIFIER, line);
    }

    public IdentifierSymbol(String name, int line, int offset) {
        super(name, SymbolType.IDENTIFIER, line, offset);
    }



    @Override
    public String toString() {
        return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", address : " + getOffset() + "}";
    }
}
