

import lexer.token_list;
import lexer.Lexer;

public class Main {
    public static void main(String[] args) {
        Lexer lexer = new Lexer();
        String a=lexer.read_program("test1.py");
        System.out.println(a);
    }
}