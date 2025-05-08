import AS.*;
import AST.*;
import parser.*;
import java.io.IOException;
import TDS.*;

public class Main {
    public static void main(String[] args) throws IOException {
        Parser parser = new Parser("a=2\nb=3");
       // parser.parsed_text.elagate();
        AS AS = parser.getResult().getAS();
        //System.out.println(ASVisualizer.generateMermaidCode(AS));

        AST ast = new ASTBuilder(AS).build().getAst();
        SymbolTableBuilder tables=new SymbolTableBuilder(ast);
        tables.BuildSymbolTables();
        tables.main_table.printSymbolTable(true);

    }
}
