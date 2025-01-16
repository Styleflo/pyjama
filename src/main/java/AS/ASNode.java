package AS;

import static AS.ASNodeType.NON_TERMINAL;
import static AS.ASNodeType.TOKEN;

public class ASNode {
    public final ASNodeType nodeType;
    public final TokenType tokenType;
    private final String value;
    private final int line;
    private final int column;

    public ASNode(String type, int line, int column) {
        nodeType = NON_TERMINAL;
        tokenType = TokenType.NON_TERMINAL;
        this.value = type;
        this.line = line;
        this.column = column;
    }

    public ASNode(String type) {
        this(type, -1, -1);
    }

    public ASNode(TokenType type, String value, int line, int column) {
        nodeType = TOKEN;
        tokenType = type;
        this.value = value;
        this.line = line;
        this.column = column;
    }

    public ASNode(TokenType type, int line, int column) {
        this(type, null, line, column);
    }

    public String toString() {
        if (nodeType.equals(TOKEN)) {
            return tokenType + " : " + value + " (" + line + ":" + column + ")";
        } else {
            return value;
        }
    }

    public String getName() {
        if (nodeType.equals(TOKEN)) {
            return tokenType.toString();
        } else {
            return value;
        }
    }

    public TokenType getTokenType() {
        return tokenType;
    }

    public ASNodeType getNodeType() {
        return nodeType;
    }
}
