import AS.ASVisualizer;
import parser.Parser;
import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        Parser parser = new Parser("test_math.py");
       // parser.parsed_text.elagate();
        ASVisualizer.printMermaidCode(parser.getResult().getAST());
    }
}
