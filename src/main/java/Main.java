import parser.Parser;
import parser.TreeVisualizer;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        Parser parser = new Parser("test_complet.py");
        parser.parsed_text.elagate();
        TreeVisualizer.print_mermaid_code(parser.parsed_text);
    }
}
