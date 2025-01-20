import parser.Parser;
import parser.TreeVisualizer;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
//        String program_path = "examples/programs/test_complet.py";
//        String program_code = new String(Files.readAllBytes(Paths.get(program_path)));
//        AS.Parser parser = new AS.Parser(program_code);
//        parser.tree.elagate();
//        AS.ASVisualizer.printMermaidCode(parser.tree);
        Parser parser = new Parser("test_complet.py");
        parser.parsed_text.elagate();
        TreeVisualizer.print_mermaid_code(parser.parsed_text);
    }
}
