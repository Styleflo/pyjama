package AS;

import com.sun.javafx.css.parser.Token;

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

    public static TokenType convert(String value) {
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
}
