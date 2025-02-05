package parser;

import AS.AS;

public class ParserResult {
    private final boolean success;
    private final AS ast;
    private final String error;

    public ParserResult(boolean success, AS ast, String error) {
        this.success = success;
        this.ast = ast;
        this.error = error;
    }

    public ParserResult(AS ast) {
        this.success = true;
        this.ast = ast;
        this.error = null;
    }

    public ParserResult(String error) {
        this(false, null, error);
    }

    public ParserResult(String parserError, String error) {
        this(false, null, error);
    }

    public boolean isSuccess() {
        return success;
    }

    public AS getAST() {
        return ast;
    }

    public String getError() {
        return error;
    }
}
