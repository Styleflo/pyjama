package AS;

import static AS.ASNodeType.NON_TERMINAL;
import static AS.ASNodeType.TOKEN;

public class ASNode {
    public final ASNodeType nodeType;
    public final TokenType tokenType;
    private String value;
    private final int line;
    private final int column;

    public ASNode(String type, int line, int column) {
        nodeType = NON_TERMINAL;
        tokenType = TokenType.NON_TERMINAL;
        this.value = type;
        this.line = line + 1;
        this.column = column;
    }

    public ASNode(String type) {
        this(type, -1, -1);
    }

    public ASNode(TokenType type, String value, int line, int column) {
        nodeType = TOKEN;
        tokenType = type;
        this.value = value;
        this.line = line + 1;
        this.column = column;
    }

    public ASNode(TokenType type, int line, int column) {
        this(type, null, line, column);
    }

    public String toString() {
        if (nodeType.equals(NON_TERMINAL)) {
            return value;
        } else {
            if (tokenType.equals(TokenType.IDENTIFIER) || tokenType.equals(TokenType.STRING) || tokenType.equals(TokenType.INTEGER)) {
                return tokenType + " : " + value;
            } else {
                return TokenTypeConverter.toString(tokenType);
            }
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
        return this.tokenType;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String name) {
        value = name;
    }

    public String toStringWithPosition() {
        return this + " (" + line + ", " + column + ")";
    }

    public boolean isTerminal() {
        return nodeType.equals(TOKEN);
    }

    public boolean isNonTerminal() {
        return nodeType.equals(NON_TERMINAL);
    }
}
