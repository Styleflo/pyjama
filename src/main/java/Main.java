import AS.*;
import parser.*;
import java.io.IOException;
import TDS.*;

public class Main {
    public static void main(String[] args) throws IOException {
        Parser parser = new Parser("def funa(a,b,c,d):\n" +
                "    a=2\n" +
                "    for i in range(c):\n" +
                "        d=d+1\n" +
                "        str=\"coucou!\"\n" +
                "    return 0\n" +
                "\n" +
                "def funb(p):\n" +
                "    if 2==2:\n" +
                "        print\"pasok\"\n" +
                "    else:\n" +
                "        print\"bien\"\n" +
                "    return 0");
       // parser.parsed_text.elagate();
        AS AST=parser.getResult().getAST();
        //System.out.println(ASVisualizer.generateMermaidCode(AST));
        SymbolTableBuilder tables=new SymbolTableBuilder(AST);
        tables.BuildSymbolTables();
        tables.display_tables(); // n'affiche pas ce qu'il y'a dans la table

    }
}
