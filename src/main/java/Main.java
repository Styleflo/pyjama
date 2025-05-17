import AS.AS;
import AS.ASVisualizer;
import AST.ASTBuilder;
import TDS.SymbolTableBuilder;
import parser.Parser;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        Parser parser = new Parser("def test1(n):\n" +
                "    a=2-1\n" +
                "    return 0");
        // parser.parsed_text.elagate();
        AS as = parser.getResult().getAS();
        System.out.println(ASVisualizer.generateMermaidCode(as));
        SymbolTableBuilder tables = new SymbolTableBuilder(new ASTBuilder(as).build().getAST());
        tables.BuildSymbolTables();




    }
}
