package parser;

import lexer.Lexer;

import java.util.ArrayList;



public class Parser {
    public Lexer lexer;
    public Table table;
    public Tree parsed_text;
    public Parser(String test_program){
        this.lexer=new Lexer();
        lexer.read_program(test_program);
    }
}
