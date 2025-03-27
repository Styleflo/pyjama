package webapp;

import AS.AS;
import AS.ASVisualizer;
import AST.AST;
import AST.ASTBuilder;
import AST.ASTVisualizer;
import parser.ParserResult;

public class CompilerResponse {
    public String concrete_tree;
    public String pruned_concrete_tree;
    public String abstract_tree;

    public CompilerResponse(ParserResult parserResult) {
        if (!parserResult.isSuccess()) {
            String errorHtml = "<div class=\"error\">" + parserResult.getError() + "</div>";
            this.concrete_tree = errorHtml;
            this.pruned_concrete_tree = errorHtml;
            this.abstract_tree = errorHtml;
        } else {
            AS as = parserResult.getAS();
            String mermaidCode = ASVisualizer.generateMermaidCode(as);
            this.concrete_tree = "<div class=\"mermaid\">" + mermaidCode + "</div>";
            as.prune();
            as.fixIfAndForSubtrees();
            String mermaidCode2 = ASVisualizer.generateMermaidCode(as);
            this.pruned_concrete_tree = "<div class=\"mermaid\">" + mermaidCode2 + "</div>";
            AST ast = new ASTBuilder(as).build().getAst();
            String mermaidCode3 = ASTVisualizer.generateMermaidCode(ast);
            this.abstract_tree = "<div class=\"mermaid\">" + mermaidCode3 + "</div>";
        }
    }
}
