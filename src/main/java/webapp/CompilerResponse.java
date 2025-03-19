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
            this.pruned_concrete_tree = "<div class=\"error\">" + parserResult.getError() + "</div>";
        } else {
            AS as = parserResult.getAS();
            String mermaidCode = ASVisualizer.generateMermaidCode(as);
            this.concrete_tree = "<div class=\"mermaid\">" + mermaidCode + "</div>";
            as.prune();
            String mermaidCode2 = ASVisualizer.generateMermaidCode(as);
            this.pruned_concrete_tree = "<div class=\"mermaid\">" + mermaidCode2 + "</div>";
            AST ast = new ASTBuilder(as).build().getAst();
            String mermaidCode3 = ASTVisualizer.generateMermaidCode(ast);
            this.abstract_tree = "<div class=\"mermaid\">" + mermaidCode3 + "</div>";
        }
    }
}
