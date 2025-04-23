package parser;

import AS.AS;

public class ParserResult {
    private final boolean success;
    private final AS as;
    private final String error;

    public ParserResult(boolean success, AS as, String error) {
        this.success = success;
        this.as = as;
        this.error = error;
    }

    public ParserResult(AS as) {
        this.success = true;
        this.as = as;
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

    public AS getAS() {
        return as;
    }

    public String getError() {
        return error;
    }
}
