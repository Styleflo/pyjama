package AST;

public class ASTNode {
    private final ASTNodeType type;
    private final String value;

    public ASTNode(ASTNodeType type, String value) {
        this.type = type;
        this.value = value;
    }

    public ASTNode(ASTNodeType type) {
        this(type, null);
    }

    public String getValue() {
        return value;
    }

    public ASTNodeType getType() {
        return type;
    }

    public String toString() {
        if (value == null) {
            return type.toString();
        } else {
            return type + " : " + value;
        }
    }
}
