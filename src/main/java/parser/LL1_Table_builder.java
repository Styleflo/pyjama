package parser;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import lexer.*;

import javax.swing.plaf.synth.SynthTextAreaUI;


public class LL1_Table_builder {
    public String grammar_directory;
    public ArrayList<ArrayList<String>> grammar;
    public ArrayList<String> non_terminal_list;
    public ArrayList<String> terminal_list;
    public int grammar_size;
    public LL1_Table_builder() {
        grammar_directory = "src/main/java/parser/grammar.txt";
        grammar=new ArrayList();
        read_grammar();

        grammar_size=grammar.size();
        build_terminal_list();
        build_non_terminal_list();
        remove_single_quotes(this.grammar);
        System.out.println(terminal_list);
        System.out.println(non_terminal_list);
        System.out.println(grammar);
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
        ArrayList<String> premiers = new ArrayList();
        if(this.non_terminal_list.contains(non_terminal)) {
            System.out.println("entrant premier " + non_terminal);
            for (int line = 0; line < grammar_size; line++) {
                if (grammar.get(line).size() > 2) {
                    if (non_terminal.equals(grammar.get(line).get(0))) {
                        int can_be_firstable = 2;
                        for (int i = 2; i < grammar.get(line).size(); i++) {
                            if (i == can_be_firstable) {
                                String ex = grammar.get(line).get(i);
                                System.out.println("examiné premier " + ex);
                                if (this.terminal_list.contains(ex)) {
                                    if (!premiers.contains(grammar.get(line).get(i))) {
                                        System.out.println("ajout "+grammar.get(line).get(i));
                                        premiers.add(grammar.get(line).get(i));
                                    }
                                } else if (this.non_terminal_list.contains(ex)) {
                                    ArrayList<String> p = get_premiers(grammar.get(line).get(2));
                                    for (int b = 0; b < p.size(); b++) {
                                        if (!premiers.contains(p.get(b))) {
                                            premiers.add(p.get(b));
                                            System.out.println("ajout "+p.get(b));
                                        }
                                    }
                                    can_be_firstable = is_epsilon_able(ex, can_be_firstable);
                                }
                            }
                        }
                    }
                }
            }
        }
        else{
            premiers.add(non_terminal);
            System.out.println("ajout " + non_terminal);
        }

        return premiers;
    }

    public ArrayList<String> get_suivants(String non_terminal){
        ArrayList<String> suivants = new ArrayList<>();
        System.out.println("entrant suivant " + non_terminal);
        for(int line=0;line<grammar_size;line++){
            ArrayList<String> ex=grammar.get(line);
            int index=get_index(ex,non_terminal);

            if(index!=-1&&ex.get(index).equals(ex.getLast())){
                if(!ex.getFirst().equals(non_terminal)) {
                    System.out.println("examfginé suivant " + ex.get(index));
                    ArrayList<String> p = get_suivants(ex.getFirst());
                    //System.out.println("examiné suivant " + ex.get(index));
                    for (int b = 0; b < p.size(); b++) {
                        if (!suivants.contains(p.get(b))) {
                            suivants.add(p.get(b));
                        }
                    }
                }
            }
            else if(index!=-1){
                ArrayList<String> p = get_premiers(ex.get((index+1)));
                if(is_epsilon_able(ex.get(index+1))){
                    System.out.println("ajzrrt " +ex.get(index+1));
                    ArrayList<String> p1 = get_suivants(ex.get((index+1)));
                    p.addAll(p1);
                }
                for (int b = 0; b < p.size(); b++) {
                    if (!suivants.contains(p.get(b))) {
                        suivants.add(p.get(b));
                    }
                }
            }
        }
        if(non_terminal.equals("File")) { //changer si on change d'axiome
            suivants.add("$");
        }
        return suivants;
    }
    public void build_non_terminal_list(){
        non_terminal_list=new ArrayList();
        for(int line=0;line<grammar_size;line++){
            if(!non_terminal_list.contains(grammar.get(line).getFirst())) {
                non_terminal_list.add(grammar.get(line).getFirst());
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
        terminal_list.add("ident");
        terminal_list.add("string");
        terminal_list.add("integer");

        terminal_list.add("c");
        terminal_list.add("b");
        terminal_list.add("d");
        terminal_list.add("e");
        terminal_list.add("f");

    }
    public int is_epsilon_able(String ex,int can_be_firstable){
        for(int line=0;line<grammar_size;line++){
            if(grammar.get(line).getFirst().equals(ex)){
                if(grammar.get(line).size()==2){
                    System.out.println("bwaaah "  +can_be_firstable);
                    can_be_firstable++;
                }
            }
        }
        return can_be_firstable;
    }
    public Boolean is_epsilon_able(String ex){
        Boolean b=false;
        for(int line=0;line<grammar_size;line++){
            if(grammar.get(line).getFirst().equals(ex)){
                if(grammar.get(line).size()==2){
                    b=true;
                }
            }
        }
        return b;
    }
    public int get_index(ArrayList<String> ex,String non_terminal){
        int index=-1;
        for(int i=2;i<ex.size();i++){
            if(ex.get(i).equals(non_terminal)){
                index=i;
            }
        }
        return index;
    }
    public void remove_single_quotes(ArrayList<ArrayList<String>> grammar){

        for(int line=0;line<grammar_size;line++){
            for(int j=0;j<grammar.get(line).size();j++){

                for(int k=0; k<grammar.get(line).get(j).length();k++){
                    String a=grammar.get(line).get(j);
                    if(a.charAt(0)=='\''){
                        String b=grammar.get(line).get(j).substring(1,a.length()-1);
                        grammar.get(line).set(j,b);
                    }

                }
            }
        }
    }
}
