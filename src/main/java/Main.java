import parser.Parser;
import parser.TreeVisualizer;

public class Main {
    public static void main(String[] args) {
        //Lexer lexer = new Lexer();
        //ArrayList<String> a=lexer.read_program("test_if.py");
        //lexer.display_lexed_test(a);
        //Table table = new Table();
        //ArrayList<ArrayList<String>> b= table.read_table();
        //table.display_table(b);*/
        Parser parser = new Parser("test_2.py");
        TreeVisualizer.print_mermaid_code(parser.parsed_text);
    }
}
