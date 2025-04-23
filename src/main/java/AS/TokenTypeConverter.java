package AS;

import java.util.HashMap;
import java.util.Map;

import static AS.TokenType.*;

public class TokenTypeConverter {
    private static final Map<String, TokenType> symbolMap = new HashMap<>();
    private static final Map<TokenType, String> tokenMap = new HashMap<>();

    static {
        symbolMap.put("(", LEFT_PAREN);
        symbolMap.put(")", RIGHT_PAREN);
        symbolMap.put("{", LEFT_BRACE);
        symbolMap.put("}", RIGHT_BRACE);
        symbolMap.put("[", LEFT_BRACKET);
        symbolMap.put("]", RIGHT_BRACKET);
        symbolMap.put("+", PLUS);
        symbolMap.put("-", MINUS);
        symbolMap.put("*", STAR);
        symbolMap.put("//", DOUBLE_SLASH);
        symbolMap.put("%", MOD);
        symbolMap.put("!=", BANG_EQUAL);
        symbolMap.put("==", EQUAL_EQUAL);
        symbolMap.put(">", GREATER);
        symbolMap.put(">=", GREATER_EQUAL);
        symbolMap.put("<", LESS);
        symbolMap.put("<=", LESS_EQUAL);
        symbolMap.put(";", SEMICOLON);
        symbolMap.put(":", COLON);
        symbolMap.put(",", COMMA);
        symbolMap.put("=", EQUAL);
        symbolMap.put("ident", IDENTIFIER);
    }

    static {
        tokenMap.put(LEFT_PAREN, "(");
        tokenMap.put(RIGHT_PAREN, ")");
        tokenMap.put(LEFT_BRACE, "{");
        tokenMap.put(RIGHT_BRACE, "}");
        tokenMap.put(LEFT_BRACKET, "[");
        tokenMap.put(RIGHT_BRACKET, "]");
        tokenMap.put(PLUS, "+");
        tokenMap.put(MINUS, "-");
        tokenMap.put(STAR, "*");
        tokenMap.put(DOUBLE_SLASH, "//");
        tokenMap.put(MOD, "%");
        tokenMap.put(BANG_EQUAL, "!=");
        tokenMap.put(EQUAL_EQUAL, "==");
        tokenMap.put(GREATER, ">");
        tokenMap.put(GREATER_EQUAL, ">=");
        tokenMap.put(LESS, "<");
        tokenMap.put(LESS_EQUAL, "<=");
        tokenMap.put(SEMICOLON, ";");
        tokenMap.put(COLON, ":");
        tokenMap.put(COMMA, ",");
        tokenMap.put(EQUAL, "=");
        tokenMap.put(EOF, "EOF");
        tokenMap.put(TRUE, "TRUE");
        tokenMap.put(FALSE, "FALSE");
        tokenMap.put(NONE, "None");
        tokenMap.put(IDENTIFIER, "ident");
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

        System.out.println("Unable to convert : " + value);
        return null;
    }

    public static String toString(TokenType type) {
        if (type == null) {
            return "";
        }

        String res = tokenMap.get(type);

        if (res == null) {
            return type.toString().toLowerCase();
        } else {
            return res;
        }
    }
}
