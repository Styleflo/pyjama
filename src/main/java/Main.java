import AS.*;
import parser.*;
import java.io.IOException;
import TDS.*;

public class Main {
    public static void main(String[] args) throws IOException {
        Parser parser = new Parser("def test1(n):\n" +
                "    a=2-1\n" +
                "    return 0");
       // parser.parsed_text.elagate();
        AS AST = parser.getResult().getAS();
        System.out.println(ASVisualizer.generateMermaidCode(AST));
        SymbolTableBuilder tables = new SymbolTableBuilder(AST);
        tables.BuildSymbolTables();

    }
}
