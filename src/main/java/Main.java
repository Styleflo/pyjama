import AS.AS;
import AS.ASVisualizer;
import parser.Parser;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        Parser parser = new Parser("a = - 2 * 3 + 3");
        AS as = parser.getResult().getAS();
        as.prune();
        ASVisualizer.printMermaidCode(as);
    }
}
