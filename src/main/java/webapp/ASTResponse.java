package webapp;

import AS.AS;
import AS.ASVisualizer;
import parser.ParserResult;

public class ASTResponse {
    public String data;
    public String data_not_pruned;

    public ASTResponse(ParserResult parserResult) {
        if (!parserResult.isSuccess()) {
            this.data = "<div class=\"error\">" + parserResult.getError() + "</div>";
        } else {
            AS ast = parserResult.getAST();
            String mermaidCode = ASVisualizer.generateMermaidCode(ast);
            this.data_not_pruned = "<div class=\"mermaid\">" + mermaidCode + "</div>";
            ast.toAbstractSyntaxTree();
            String mermaidCode2 = ASVisualizer.generateMermaidCode(ast);
            this.data = "<div class=\"mermaid\">" + mermaidCode2 + "</div>";
        }
    }

    public String getData() {
        return data;
    }

    public String getData_not_pruned() {
        return data_not_pruned;
    }

    public void setData(String data) {
        this.data = "<div class=\"mermaid\">" + data + "</div>";
    }
}
