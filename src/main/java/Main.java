import AS.AS;
import AST.AST;
import AST.ASTBuilder;
import TDS.SymbolTableBuilder;
import parser.Parser;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        Parser parser = new Parser("def test1(n):\n" +
                "    a=2\n" +
                "    return 0\n" +
                "b=1");

        // parser.parsed_text.elagate();
        AS AS = parser.getResult().getAS();
        //System.out.println(ASVisualizer.generateMermaidCode(AS));
        AS.prune();
        AST ast = new ASTBuilder(AS).build().getAST();
        SymbolTableBuilder tables = new SymbolTableBuilder(ast);
        tables.BuildSymbolTables();
        tables.main_table.printSymbolTable(true);
    }
}
