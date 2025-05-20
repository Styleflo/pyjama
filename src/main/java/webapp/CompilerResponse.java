package webapp;

import AS.AS;
import AS.ASVisualizer;
import LLVM.LLVMGenerator;
import AST.AST;
import AST.ASTBuilder;
import AST.ASTVisualizer;
import TDS.SymbolTable;
import TDS.SymbolTableBuilder;
import TDS.TDSVisualizer;
import parser.ParserResult;

import java.util.List;

public class CompilerResponse {
    public final String concrete_tree;
    public final String pruned_concrete_tree;
    public final String abstract_tree;
    public final String assembly_code;
    public final List<String> semantic_errors;
    public final String symbol_table;

    public CompilerResponse(ParserResult parserResult) {
        if (!parserResult.isSuccess()) {
            String errorHtml = "<div class=\"error\">" + parserResult.getError() + "</div>";
            this.concrete_tree = errorHtml;
            this.pruned_concrete_tree = errorHtml;
            this.abstract_tree = errorHtml;
            this.assembly_code = errorHtml;
            this.symbol_table = errorHtml;
            this.semantic_errors = null;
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
            //tdsBuilder.semantic_control();
            SymbolTable tds = tdsBuilder.main_table;
            this.symbol_table = TDSVisualizer.generateHtml(tds);

            if (tdsBuilder.semantic_errors.isEmpty()) {
                // LLVM
                LLVMGenerator llvmGenerator = new LLVMGenerator(tdsBuilder);
                String asm = llvmGenerator.generate();
                this.assembly_code = "<pre class=\"code-block\">" + asm + "</pre>";
                this.semantic_errors = null;
            } else {
                // Erreurs sémantiques
                this.semantic_errors = tdsBuilder.semantic_errors;
                this.assembly_code = "";
            }
        }
    }
}
