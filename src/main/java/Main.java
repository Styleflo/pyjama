import parser.Parser;
import parser.TreeVisualizer;

public class Main {
    public static void main(String[] args) {
        Parser parser = new Parser("test_2.py");
        TreeVisualizer.print_mermaid_code(parser.parsed_text);
        parser.parsed_text.elagate();
        TreeVisualizer.print_mermaid_code(parser.parsed_text);
    }
}
