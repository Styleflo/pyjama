package webapp;

import AS.AS;
import AS.ASVisualizer;
import ASM.ASMGenerator;
import AST.AST;
import AST.ASTBuilder;
import AST.ASTVisualizer;
import TDS.SymbolTable;
import TDS.SymbolTableBuilder;
import TDS.TDSVisualizer;
import parser.ParserResult;

public class CompilerResponse {
    public final String concrete_tree;
    public final String pruned_concrete_tree;
    public final String abstract_tree;
    public final String assembly_code;
    public final String symbol_table;

    public CompilerResponse(ParserResult parserResult) {
        if (!parserResult.isSuccess()) {
            String errorHtml = "<div class=\"error\">" + parserResult.getError() + "</div>";
            this.concrete_tree = errorHtml;
            this.pruned_concrete_tree = errorHtml;
            this.abstract_tree = errorHtml;
            this.assembly_code = errorHtml;
            this.symbol_table = errorHtml;
        } else {
            // CST
            AS as = parserResult.getAS();
            String mermaidCode = ASVisualizer.generateMermaidCode(as);
            this.concrete_tree = "<div class=\"mermaid\">" + mermaidCode + "</div>";
            // Pruned CST
            as.prune();
            as.fixIfAndForSubtrees();
            String mermaidCode2 = ASVisualizer.generateMermaidCode(as);
            this.pruned_concrete_tree = "<div class=\"mermaid\">" + mermaidCode2 + "</div>";
            // AST
            AST ast = new ASTBuilder(as).build().getAST();
            String mermaidCode3 = ASTVisualizer.generateMermaidCode(ast);
            this.abstract_tree = "<div class=\"mermaid\">" + mermaidCode3 + "</div>";
            // TSD
            SymbolTableBuilder tdsBuilder = new SymbolTableBuilder(ast);
            tdsBuilder.BuildSymbolTables();
            SymbolTable tds = tdsBuilder.main_table;
            this.symbol_table = TDSVisualizer.generateHtml(tds);
            // ASM
            ASMGenerator asmGenerator = new ASMGenerator(ast, tds);
            String asm = asmGenerator.generate();
            this.assembly_code = "<pre class=\"code-block\">" + asm + "</pre>";
        }
    }
}
