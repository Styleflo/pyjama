import lexer.Lexer;
import parser.Parser;
import parser.TreeVisualizer;

public class Main {
    public static void main(String[] args) {
        Lexer lexer=new Lexer();
        lexer.read_program("test_math.py");
        lexer.display_lexed_test(lexer.lexed_text);
        //Parser parser = new Parser("test_math.py");
        //parser.parsed_text.elagate();
        //TreeVisualizer.print_mermaid_code(parser.parsed_text);
    }
}
