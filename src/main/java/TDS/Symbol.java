package TDS;

import TDS.Symbols.SymbolType;

/**
 * Chaque objet symbol contient :
 * un nom
 * un type
 * un offset qui peut être 0 grace à un constructeur spécifique
 * un entier complement qui sert pour les tailles de listes par exemple
 */
public class Symbol {
    private final String name;
    private final int line;
    private final SymbolType type;
    public int offset;

    public Symbol(String name, SymbolType type, int line) {
        this.name = name;
        this.type = type;
        this.line = line;
        this.offset = 0;
    }

    public Symbol(String name, int line) {
        this.name = name;
        this.type = null;
        this.line = line;
        this.offset = 0;
    }

    public Symbol(String name, int line, int offset) {
        this.name = name;
        this.type = null;
        this.line = line;
        this.offset = offset;
    }

    public Symbol(String name, SymbolType type, int line, int offset) {
        this.name = name;
        this.type = type;
        this.line = line;
        this.offset = offset;
    }

    public Symbol(String name, SymbolType type) {
        this.name = name;
        this.type = type;
        this.offset = 0;
        this.line = -1;
    }

    @Override
    public String toString() {
        if (offset == 0 && type == null) {
            return "{ name : " + name + ", type : " + line + "}";
        }
        if (offset == 0) {
            return "{ name : " + name + ", type : " + type + ", line : " + line + "}";
        }
        if (type == null) {
            return "{ name : " + name + ", line : " + line + ", offset : " + offset + "}";
        }
        return "{ name : " + name + ", type : " + type + ", line : " + line + ", offset : " + offset + "}";
    }

    public String getName() {
        return name;
    }

    public SymbolType getType() {
        return type;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    public int getLine() {
        return line;
    }

}


