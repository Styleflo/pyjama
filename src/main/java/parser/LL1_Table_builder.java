package parser;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import lexer.*;


public class LL1_Table_builder {
    public String grammar_directory;
    public ArrayList<ArrayList<String>> grammar;
    public ArrayList<String> non_terminal_list;
    public ArrayList<String> terminal_list;
    public ArrayList<String> premiers;
    public int grammar_size;
    public ArrayList<String> suivants;
    public LL1_Table_builder() {
        grammar_directory = "src/main/java/parser/grammar.txt";
        grammar=new ArrayList();
        read_grammar();
        grammar_size=grammar.size();
        build_terminal_list();
        build_non_terminal_list();
        System.out.println(terminal_list);
        System.out.println(non_terminal_list);
    }

    public void read_grammar() {
        try {
            int ligne_num=0;
            File tokens_list = new File(this.grammar_directory);
            Scanner Reader = new Scanner(tokens_list);
            while (Reader.hasNextLine()) {
                ArrayList<String> row=new ArrayList();
                String ligne = Reader.nextLine();
                String word="";
                for(int pos=0;pos<ligne.length();pos++){
                    if(Character.isWhitespace(ligne.charAt(pos))){
                       row.add(word);
                       word="";
                    }
                    else{
                        word+=ligne.charAt(pos);
                    }

                }
                this.grammar.add(row);
                ligne_num++;
            }
            Reader.close();
        } catch (FileNotFoundException e) {
            System.out.println("grammaire non trouvée");
        }
    }

    public ArrayList<String> get_premiers(String non_terminal){
        ArrayList<String> premiers=new ArrayList();
        for(int line=0;line<grammar_size;line++){
            if(grammar.get(line).size()>2){
                if(non_terminal.equals(grammar.get(line).get(0))){
                    if(this.terminal_list.contains(grammar.get(line).get(2))){
                        premiers.add(grammar.get(line).get(2));
                    }
                    else if(this.non_terminal_list.contains(grammar.get(line).get(2))){
                        ArrayList<String> p =get_premiers(grammar.get(line).get(2));
                        System.out.println(p);
                        for(int i=0;i<p.size();i++){
                            premiers.add(p.get(i));
                        }
                    }
                }
            }
        }
        return premiers;
    }

    public ArrayList<String> get_suivants(String non_terminal){
        this.suivants = new ArrayList<>();
        for(int line=0;line<grammar_size;line++){
            for(int i=2;i<grammar.get(line).size();i++){
                if(grammar.get(line).get(i-1).equals(non_terminal)){
                    System.out.println("COUCOU");
                    System.out.println(grammar.get(line).get(i));
                    if(this.terminal_list.contains(grammar.get(line).get(i))){
                        System.out.println("COUCOUezefz");
                        this.suivants.add(grammar.get(line).get(i));
                    }
                    else if(this.non_terminal_list.contains(grammar.get(line).get(i))){
                        //add premiers
                    }
                }
            }
        }
        return suivants;
    }
    public void build_non_terminal_list(){
        non_terminal_list=new ArrayList();
        for(int line=0;line<grammar_size;line++){
            if(!non_terminal_list.contains(grammar.get(line).get(0))) {
                non_terminal_list.add(grammar.get(line).get(0));
            }
        }
    }
    public void build_terminal_list(){
        token_list tokens=new token_list();
        terminal_list=new ArrayList();
        for(int line=0;line<grammar_size;line++){
            for(int i=2;i<grammar.get(line).size();i++){
                if(grammar.get(line).get(i).charAt(0)=='\''){
                    String a=grammar.get(line).get(i).substring(1,grammar.get(line).get(i).length()-1);
                    if(!terminal_list.contains(a)){
                        terminal_list.add(a);
                    }
                }
                if(tokens.tokens.contains(grammar.get(line).get(i))){
                    if(!terminal_list.contains(grammar.get(line).get(i))){
                        terminal_list.add(grammar.get(line).get(i));
                    }
                }
            }
        }
        terminal_list.add("EOF");
        terminal_list.add("newline");
        terminal_list.add("begin");
        terminal_list.add("end");
    }
}
