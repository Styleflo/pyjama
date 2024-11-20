


import lexer.Lexer;
import parser.Table;
import java.util.ArrayList;
import parser.Parser;

public class Main {
    public static void main(String[] args) {
        //Lexer lexer = new Lexer();
        //ArrayList<String> a=lexer.read_program("test_if.py");
        //lexer.display_lexed_test(a);
        //Table table = new Table();
        //ArrayList<ArrayList<String>> b= table.read_table();
        //table.display_table(b);*/
        Parser parser=new Parser("test_string.py");
    }
}