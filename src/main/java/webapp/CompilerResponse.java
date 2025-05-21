package webapp;

import AS.AS;
import AS.ASVisualizer;
import AST.AST;
import AST.ASTBuilder;
import AST.ASTVisualizer;
import LLVM.LLVMGenerator;
import TDS.SymbolTable;
import TDS.SymbolTableBuilder;
import TDS.TDSVisualizer;
import parser.ParserResult;

import java.util.List;

public class CompilerResponse {
    public String concrete_tree;
    public String pruned_concrete_tree;
    public String abstract_tree;
    public String assembly_code;
    public List<String> semantic_errors;
    public String symbol_table;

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
            String mermaidCode;
            String mermaidCode2;
            String mermaidCode3;
            SymbolTable tds;
            SymbolTableBuilder tdsBuilder;

            // CST
            try {
                AS as = parserResult.getAS();
                mermaidCode = ASVisualizer.generateMermaidCode(as);
                this.concrete_tree = "<div class=\"mermaid\">" + mermaidCode + "</div>";

                // Pruned CST
                try {
                    as.prune();
                    as.fixIfAndForSubtrees();
                    mermaidCode2 = ASVisualizer.generateMermaidCode(as);
                    this.pruned_concrete_tree = "<div class=\"mermaid\">" + mermaidCode2 + "</div>";

                    // AST
                    try {
                        AST ast = new ASTBuilder(as).build().getAST();
                        mermaidCode3 = ASTVisualizer.generateMermaidCode(ast);
                        this.abstract_tree = "<div class=\"mermaid\">" + mermaidCode3 + "</div>";

                        // TDS
                        try {
                            tdsBuilder = new SymbolTableBuilder(ast);
                            tdsBuilder.BuildSymbolTables();
                            tdsBuilder.semantic_control();
                            tds = tdsBuilder.main_table;
                            this.symbol_table = TDSVisualizer.generateHtml(tds);

                            if (tdsBuilder.semantic_errors.isEmpty()) {
                                // LLVM
                                try {
                                    LLVMGenerator llvmGenerator = new LLVMGenerator(tdsBuilder);
                                    String asm = llvmGenerator.generate();
                                    this.assembly_code = "<pre class=\"code-block\">" + asm + "</pre>";
                                    this.semantic_errors = null;
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    this.assembly_code = "<div class=\"error\">Error at LLVM step</div>";
                                    this.semantic_errors = null;
                                }
                            } else {
                                // Semantic errors
                                this.semantic_errors = tdsBuilder.semantic_errors;
                                this.assembly_code = "";
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            this.symbol_table = "<div class=\"error\">Error at Symbol Table step</div>";
                            this.assembly_code = "<div class=\"error\">Error at LLVM step</div>";
                            this.semantic_errors = null;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        this.abstract_tree = "<div class=\"error\">Error at AST step</div>";
                        this.symbol_table = "<div class=\"error\">Error at Symbol Table step</div>";
                        this.assembly_code = "<div class=\"error\">Error at LLVM step</div>";
                        this.semantic_errors = null;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    this.pruned_concrete_tree = "<div class=\"error\">Error at Pruned CST step</div>";
                    this.abstract_tree = "<div class=\"error\">Error at AST step</div>";
                    this.symbol_table = "<div class=\"error\">Error at Symbol Table step</div>";
                    this.assembly_code = "<div class=\"error\">Error at LLVM step</div>";
                    this.semantic_errors = null;
                }
            } catch (Exception e) {
                e.printStackTrace();
                this.concrete_tree = "<div class=\"error\">Error at CST step</div>";
                this.pruned_concrete_tree = "<div class=\"error\">Error at Pruned CST step</div>";
                this.abstract_tree = "<div class=\"error\">Error at AST step</div>";
                this.symbol_table = "<div class=\"error\">Error at Symbol Table step</div>";
                this.assembly_code = "<div class=\"error\">Error at LLVM step</div>";
                this.semantic_errors = null;
            }
        }
    }
}
