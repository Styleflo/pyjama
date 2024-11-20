import parser.Tree;
import parser.TreeVisualizer;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        Tree t1 = new Tree("1");
        Tree t2 = new Tree("2");
        Tree t3 = new Tree("3", Arrays.asList(t1, t2));
        Tree t4 = new Tree("4");
        Tree t5 = new Tree("5", Arrays.asList(t3, t4));
        TreeVisualizer.visualize_as_tree(t5);
    }
}
