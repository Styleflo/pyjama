


import lexer.Lexer;

import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Lexer lexer = new Lexer();
        ArrayList<String> a=lexer.read_program("test_pas_ascii.py");
        lexer.display_lexed_test(a);
    }
}