package parser;

import com.sun.source.tree.Tree;
import lexer.Lexer;

import java.util.ArrayList;



public class Parser {
    public Lexer lexer;
    public Table table;
    public Tree parsed_text;
    public ArrayList<String> error_log;
    public Parser(String test_program){
        this.lexer=new Lexer();
        lexer.read_program(test_program);
        //this.parsed_text=new Tree();
        this.table=new Table();
        this.error_log=new ArrayList<>();
        for(int i=0;i<lexer.lexed_text.size();i++){
            String token=lexer.lexed_text.get(i).toString();
            String type_of_token=token;
            if(lexer.lexed_text.get(i).charAt(0)=='<') {
                if (lexer.lexed_text.get(i).charAt(2) == 'D') {
                    type_of_token = "IDENT";
                } else if (lexer.lexed_text.get(i).charAt(2) == 'N') {
                    type_of_token = "INTEGER";
                } else if (lexer.lexed_text.get(i).charAt(2) == 'T') {
                    type_of_token = "STRING";
                }
            }
            int j=0;
        }
    }
}
