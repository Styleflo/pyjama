package lexer;

import java.util.ArrayList;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;


public class token_list{
    public static ArrayList<String> tokens;
    public token_list(){
        tokens = new ArrayList<>();
        try {
            File tokens_list = new File("src/main/java/lexer/tokens.txt");
            Scanner Reader = new Scanner(tokens_list);
            while (Reader.hasNextLine()) {
                String token = Reader.nextLine();
                tokens.add(token);
            }
            Reader.close();
        } catch (FileNotFoundException e) {
            System.out.println("liste des tokens non trouvée");
        }
    }
    public static void inserer_table(String token){
        
    }
}
