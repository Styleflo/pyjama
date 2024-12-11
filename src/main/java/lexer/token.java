package lexer;

public class token {
    public int identifier;
    public String content;
    public String type;
    public String non_terminal;

    public token(int identifier) {
        this.identifier = identifier;
    }

    public token(int identifier, String content, String type) {
        this.identifier = identifier;
        this.content = content;
        this.type = type;
    }

    public token(int identifier, String type) {
        this.identifier = identifier;
        this.type = type;
    }

    public token(String non_terminal) {
        this.non_terminal = non_terminal;
    }

    public token() {

    }

    public void add_content(String content) {
        this.content = content;
    }

    public String getContent() {
        return this.content;
    }

    public int getIdentifier() {
        return this.identifier;
    }

    public String getType() {
        return this.type;
    }
}
