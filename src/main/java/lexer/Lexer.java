package lexer;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;


public class Lexer {
    public String test_directory;
    public String lexed_text;
    public int char_number; // Caractérise le i eme caractere sur la ligne lue
    public int line_number; // caracterise la i eme ligne lue
    public int n; // nombre d'indentations
    public Lexer(){
        test_directory = "examples/programs/";
        lexed_text = "";
        char_number = 0;
        line_number = 0;
        n = 0;
    }
    public String read_program(String file_name){
        token_list tokens= new token_list();
        try {
            File test_program = new File(test_directory+file_name);
            Scanner Reader = new Scanner(test_program);
            while (Reader.hasNextLine()) {
                String ligne = Reader.nextLine();
                read_new_line(ligne);
                read_line(ligne);
                this.line_number++;
                this.char_number=0;

            }
            end_of_program();
            Reader.close();
        } catch (FileNotFoundException e) {
            System.out.println("programme non trouvé");
        }
        return lexed_text;
    }
    public void read_new_line(String ligne){ // s'execute a chaque nouvelle ligne
        if(!ligne.isEmpty()){// si la ligne est vide, on la passe
            int spaces = 0; // nombre d'espaces
            this.lexed_text += "NEWLINE ";
            while (Character.isWhitespace(ligne.charAt(char_number))) {
                spaces++;
                char_number++;
            }
            int m = spaces / 4;
            if (this.n < m) {
                this.lexed_text += "BEGIN ";
                this.n++;
            }
            if (this.n > m) {
                int difference = this.n - m;
                for (int i = 0; i < difference; i++) {
                    this.lexed_text += "END ";
                    this.n--;
                }
            }
        }
    }
    public void end_of_program(){ // permet d'afficher EOF et les END manquants si necessaire
        while(this.n!=0){
            this.lexed_text += "END ";
            n--;
        }
        this.lexed_text += "EOF ";
    }
    public void read_line(String ligne){
        String word = "";
        while (this.char_number < ligne.length() && ligne.charAt(this.char_number) != '#') { // on s'arrete a la fin de la ligne
            if(!Character.isWhitespace(ligne.charAt(char_number))){
                word +=  ligne.charAt(this.char_number);
            }
            else{
                read_word(word);
                word="";
            }
            this.char_number++;
        }
        if(!word.isEmpty()){
            read_word(word);
        }
    }
    public void read_word(String word){
        token_list tokens= new token_list();
        int pos=0; // position au sein du mot
        String token="";

        if(is_operator(word.charAt(pos))==1){ //
            token+=word.charAt(pos);
            pos++;
            if(is_multiple_operator(token.charAt(0),word.charAt(pos))==1) { // a corriger , ici == est reconnu en = =
                token+=word.charAt(pos);
                pos++;
            }
            this.lexed_text += token;
            this.lexed_text += " "; // pour plus de lisibilité, sinon on s'emmerde
        }
        else {
            if (tokens.tokens.contains(word)) {
                this.lexed_text += word;
                this.lexed_text += " "; // pour plus de lisibilité, sinon on s'emmerde
                pos += word.length();
            } else {
                while (pos < word.length() - 1 && (Character.isLetter(word.charAt(pos)) || Character.isDigit(word.charAt(pos)))) {
                    token += word.charAt(pos);
                    pos++;
                }
                if (token.matches("\\d+")) {
                    this.lexed_text += " <INTEGER , " + token + "> ";
                } else {
                    this.lexed_text += " <IDENT , " + token + "> ";
                }
            }
        }
        if(pos<word.length()-1){
            read_word(word.substring(pos));
        }
    }



    public int is_operator(char c){
        if(c=='<'||c=='>'||c=='='||c=='+'||c=='-'||c=='*'||c=='/'||c=='!'||c==':'||c==';'||c=='%'||c=='('||c==')'||c=='['||c==']'||c==','){
            return 1;
        }
        else{
            return 0;
        }
    }
    public int is_multiple_operator(char c1,char c2){
        String word= String.valueOf(c1+c2);
        if(word=="<="||word==">="||word=="=="||word=="!="){
            return 1;
        }
        else{
            return 0;
        }
    }
}
