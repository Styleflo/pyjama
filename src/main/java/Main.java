import parser.Parser;
import parser.TreeVisualizer;

public class Main {
    public static void main(String[] args) {
        String program_path = "test_complet.py";
        Parser parser = new Parser(program_path);
        parser.parsed_text.elagate();
        TreeVisualizer.print_mermaid_code(parser.parsed_text);
//        AS.Parser parser2 = new AS.Parser(program_path);
//        parser2.tree.elagate();
//        AS.ASVisualizer.print_mermaid_code(parser2.tree);
    }
}
