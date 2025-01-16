public class Main {
    public static void main(String[] args) {
        AS.Parser parser = new AS.Parser("test_math.py");
        parser.tree.elagate();
        AS.ASVisualizer.print_mermaid_code(parser.tree);
    }
}
