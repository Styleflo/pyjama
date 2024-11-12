package parser;

import com.sun.source.tree.Tree;
import lexer.Lexer;

import java.util.ArrayList;



public class Parser {
    public Lexer lexer;
    public Table table;
    public Tree parsed_text;
    public Parser(String test_program){
        this.lexer=new Lexer();
        lexer.read_program(test_program);
        this.parsed_text=new Tree();
        this.table=new Table();
        for(int i=0;i<lexer.lexed_text.size();i++){
            String token=lexer.lexed_text.get(i).toString();
            String type_of_token="";
            if(lexer.lexed_text.get(i).charAt(0)=='<'){
                if(lexer.lexed_text.get(i).charAt(2)=='I'){}
            }
        }
    }
}
