package TDS;

import TDS.Symbols.SymbolType;

/**
 * Chaque objet symbol contient :
 * un nom
 * un type
 * une adresse qui peut être null grace à un constructeur spécifique
 * un entier complement qui sert pour les tailles de listes par éxemple
 */
public class Symbol {
    private final String name;
    private final SymbolType type;
    private final int line;
    String address;

    public Symbol(String name, SymbolType type, int line) {
        this.name = name;
        this.type = type;
        this.line = line;
        this.address = null;
    }

    public Symbol(String name, SymbolType type, int line, String address) {
        this.name = name;
        this.type = type;
        this.line = line;
        this.address = address;
    }


    @Override
    public String toString() {
        if (address == null) {
            return "{ name : " + name + ", type : " + type + ", line : " + line + "}";
        }
        return "{ name : " + name + ", type : " + type + ", line : " + line + ", address : " + address + "}";
    }

    public String getName() {
        return name;
    }

    public SymbolType getType() {
        return type;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getLine() {
        return line;
    }

}


