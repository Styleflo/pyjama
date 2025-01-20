package webapp;

import AS.ASVisualizer;
import AS.ParserResult;

public class ASTResponse {
    private String data;

    public ASTResponse(ParserResult parserResult) {
        if (!parserResult.isSuccess()) {
            this.data = "<div class=\"error\">" + parserResult.getError() + "</div>";
        } else {
            String mermaidCode = ASVisualizer.generateMermaidCode(parserResult.getAST());
            this.data = "<div class=\"mermaid\">" + mermaidCode + "</div>";
        }
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = "<div class=\"mermaid\">" + data + "</div>";
    }
}
