import parser.Parser;
import parser.TreeVisualizer;
import parser.*;

import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        //Lexer lexer = new Lexer();
        //ArrayList<String> a=lexer.read_program("test_if.py");
        //lexer.display_lexed_test(a);
        //Table table = new Table();
        //ArrayList<ArrayList<String>> b= table.read_table();
        //table.display_table(b);*/<
        //Parser parser = new Parser("test_string.py");
        //Tree t=parser.parsed_text;
        //TreeVisualizer.visualize_as_tree(t);
        LL1_Table_builder builder = new LL1_Table_builder();
        ArrayList<String> a=builder.get_suivants2("Sum");
        System.out.println(a);
        System.out.println(builder.symboles_directeurs);
        //System.out.println(builder.grammar);
        //System.out.println(builder.suivants);
    }
}
