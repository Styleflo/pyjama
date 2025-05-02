package TDS.Symbols;

import TDS.Symbol;

public class IdentifierSymbol extends Symbol {
    private String value;

    public IdentifierSymbol(String name,int line, String value){
        super(name, SymbolType.IDENTIFIER,line);
        this.value = value;
    }

    public IdentifierSymbol(String name,int line,String address, String value){
        super(name, SymbolType.IDENTIFIER,line,address);
    }

    public String getValue() {return value;}

    public void setValue(String value) {this.value = value;}
    @Override
    public String toString() {
        if (this.getAddress() == null) {
            return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", value : " + getValue() + "}";
        }
        return "{ name : " + getName() + ", type : " + getType() + ", line : " + getLine() + ", address : " + getAddress() + ", value : " + getValue() + "}";
    }
}
