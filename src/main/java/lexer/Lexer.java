package lexer;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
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
                this.line_number++;
                this.char_number=0;

            }
            this.lexed_text += "EOF";
            Reader.close();
        } catch (FileNotFoundException e) {
            System.out.println("programme non trouvé");
        }
        return lexed_text;
    }
    public void read_new_line(String ligne){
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
}
