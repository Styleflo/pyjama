


import lexer.Lexer;

import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Lexer lexer = new Lexer();
        ArrayList<String> a=lexer.read_program("test1.py");
        lexer.display_lexed_test(a);
    }
}