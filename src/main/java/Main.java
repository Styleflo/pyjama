import parser.Parser;
import parser.TreeVisualizer;

public class Main {
    public static void main(String[] args) {
        Parser parser = new Parser("test_for.py");
        parser.parsed_text.elagate();
        TreeVisualizer.print_mermaid_code(parser.parsed_text);
    }
}
