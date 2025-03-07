import AS.ASVisualizer;
import parser.Parser;
import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        Parser parser = new Parser("a = 2 + 2");
        ASVisualizer.printMermaidCode(parser.getResult().getAST());
    }
}
