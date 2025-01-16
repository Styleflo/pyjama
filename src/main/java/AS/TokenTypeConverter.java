package AS;

import java.util.HashMap;
import java.util.Map;

public class TokenTypeConverter {
    private static final Map<String, TokenType> symbolMap = new HashMap<>();

    static {
        symbolMap.put("(", TokenType.LEFT_PAREN);
        symbolMap.put(")", TokenType.RIGHT_PAREN);
        symbolMap.put("{", TokenType.LEFT_BRACE);
        symbolMap.put("}", TokenType.RIGHT_BRACE);
        symbolMap.put("+", TokenType.PLUS);
        symbolMap.put("-", TokenType.MINUS);
        symbolMap.put("*", TokenType.STAR);
        symbolMap.put("//", TokenType.DOUBLE_SLASH);
        symbolMap.put("%", TokenType.MOD);
        symbolMap.put("!=", TokenType.BANG_EQUAL);
        symbolMap.put("==", TokenType.EQUAL_EQUAL);
        symbolMap.put(">", TokenType.GREATER);
        symbolMap.put(">=", TokenType.GREATER_EQUAL);
        symbolMap.put("<", TokenType.LESS);
        symbolMap.put("<=", TokenType.LESS_EQUAL);
        symbolMap.put(";", TokenType.SEMICOLON);
        symbolMap.put(":", TokenType.COLON);
        symbolMap.put(",", TokenType.COMMA);
        symbolMap.put("=", TokenType.EQUAL);
    }

    private static final Map<TokenType, String> tokenMap = new HashMap<>();

    static {
        tokenMap.put(TokenType.LEFT_PAREN, "(");
        tokenMap.put(TokenType.RIGHT_PAREN, ")");
        tokenMap.put(TokenType.LEFT_BRACE, "{");
        tokenMap.put(TokenType.RIGHT_BRACE, "}");
        tokenMap.put(TokenType.PLUS, "+");
        tokenMap.put(TokenType.MINUS, "-");
        tokenMap.put(TokenType.STAR, "*");
        tokenMap.put(TokenType.DOUBLE_SLASH, "//");
        tokenMap.put(TokenType.MOD, "%");
        tokenMap.put(TokenType.BANG_EQUAL, "!=");
        tokenMap.put(TokenType.EQUAL_EQUAL, "==");
        tokenMap.put(TokenType.GREATER, ">");
        tokenMap.put(TokenType.GREATER_EQUAL, ">=");
        tokenMap.put(TokenType.LESS, "<");
        tokenMap.put(TokenType.LESS_EQUAL, "<=");
        tokenMap.put(TokenType.SEMICOLON, ";");
        tokenMap.put(TokenType.COLON, ":");
        tokenMap.put(TokenType.COMMA, ",");
        tokenMap.put(TokenType.EQUAL, "=");
    }

    public static TokenType toToken(String value) {
        TokenType tokenType = symbolMap.get(value);
        if (tokenType != null) {
            return tokenType;
        }
        for (TokenType type : TokenType.values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }

        System.out.println(value);
        return null;
    }

    public static String toString(TokenType type) {
        String res = tokenMap.get(type);

        if (res == null) {
            return type.toString();
        } else {
            return res;
        }
    }
}
