package parser;

import java.io.File;
import java.io.FileNotFoundException;
import java.lang.reflect.Array;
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
    public ArrayList<Integer> grammar_index;
    public ArrayList<ArrayList<String>> symboles_directeurs;
    public ArrayList<ArrayList<String>> tableLL1;
    public LL1_Table_builder() {
        grammar_directory = "src/main/java/parser/grammar.txt";
        grammar=new ArrayList();
        read_grammar();

        grammar_size=grammar.size();
        build_terminal_list();
        build_non_terminal_list();
        remove_single_quotes(this.grammar);
        grammar_index=new ArrayList();
        for(int i=0;i<grammar_size;i++){
            this.grammar_index.add(0);
        }
        build_symboles_directeurs();
        Boolean isll1 = isLL1();
        init_LL1_table();
        build_LL1_table();
        display_LL1_table();
        System.out.println(this.symboles_directeurs);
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


    }

    public Boolean is_nullable(String ex){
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
    public ArrayList<String> get_premiers2(String non_terminal){
        ArrayList<String> premiers=new ArrayList();
        if(terminal_list.contains(non_terminal)){
            premiers.add(non_terminal);
        }
        for(int line=0;line<grammar_size;line++){
            if(this.grammar.get(line).getFirst().equals(non_terminal)){
                if(grammar.get(line).size()!=2){
                    String ex=grammar.get(line).get(2);
                    //System.out.println("ex " +ex);
                    if(this.terminal_list.contains(ex)){
                        premiers.add(grammar.get(line).get(2));
                    }
                    else if(is_nullable(ex)&&2<grammar.get(line).size()-1){
                        int a=2;
                        for(int i=2;i<grammar.get(line).size();i++){
                            premiers.addAll(get_premiers2(grammar.get(line).get(i)));
                            if(is_nullable(grammar.get(line).get(i))){
                                a++;
                            }

                        }
                        premiers.addAll(get_premiers2(grammar.get(line).get(a-1)));
                    }
                    else{
                        ArrayList<String> p1=new ArrayList();
                        p1=get_premiers2(grammar.get(line).get(2));
                        premiers.addAll(p1);
                    }
                }
            }
        }
        return premiers;
    }
    public ArrayList<String> get_suivants2(String non_terminal){
        //System.out.println("non_terminal "+non_terminal);
        ArrayList<String> suivants=new ArrayList();
        for(int line=0;line<grammar_size;line++){
            for(int j=1;j<grammar.get(line).size();j++){
                if(grammar.get(line).get(j).equals(non_terminal)&&this.grammar_index.get(line)==0){
                    this.grammar_index.set(line,1);
                    if(j==grammar.get(line).size()-1){
                        suivants.addAll(get_suivants2(grammar.get(line).get(0)));
                    }
                    else if(is_nullable(grammar.get(line).get(j+1))){
                        Boolean is_finished=false;
                        for(int k =j+1;k<grammar.get(line).size();k++){
                            if(is_nullable(grammar.get(line).get(k))&&!is_finished){
                                //System.out.println("b");
                                suivants.addAll(get_premiers2(grammar.get(line).get(k)));
                            }
                            else{
                                is_finished=true;
                            }
                        }
                        if(!is_finished){
                            //System.out.print("c " + grammar.get(line).get(0) );
                            suivants.addAll(get_suivants2(grammar.get(line).get(0)));
                        }
                    }
                    else{
                        suivants.addAll(get_premiers2(grammar.get(line).get(j+1)));
                    }
                }
            }
        }

        return suivants;
    }
    public void build_symboles_directeurs(){
        this.symboles_directeurs=new ArrayList();
        for(int line=0;line<grammar_size;line++){
            ArrayList<String> symbole_directeur=new ArrayList();
            if(is_nullable_multiple(grammar.get(line))) {
                symbole_directeur.addAll(get_suivants2(grammar.get(line).get(0)));
                reset_index();
            }
            Boolean is_finished=false;

            for(int i=2;i<grammar.get(line).size();i++){
                if(is_nullable(grammar.get(line).get(i))&&!is_finished){
                    symbole_directeur.addAll(get_premiers2(grammar.get(line).get(i)));
                    reset_index();
                }
                else{
                    is_finished=true;
                    symbole_directeur.addAll(get_premiers2(grammar.get(line).get(i)));
                    reset_index();
                }
            }
            this.symboles_directeurs.add(symbole_directeur);
        }

    }
    public Boolean is_nullable_multiple(ArrayList<String> ex){
        Boolean is_nullable=true;
        for(int i=2;i<ex.size();i++){
            if(!is_nullable(ex.get(i))){
                is_nullable=false;
            }
        }
        return is_nullable;
    }
    public void reset_index(){
        for(int i=0;i<grammar.size();i++){
            grammar_index.set(i,0);
        }
    }
    public Boolean isLL1(){
        Boolean isLL1=true;
        for(int i=0;i<this.non_terminal_list.size();i++){
            ArrayList<Integer> occurences=nombre_occurences(this.non_terminal_list.get(i));
            for(int j=0;j<this.terminal_list.size();j++){
                String terminal=this.terminal_list.get(j);
                Boolean is_always_there=true;

                for(int k=0;k<occurences.size();k++){
                    if(!symboles_directeurs.get(occurences.get(k)).contains(terminal)){
                        is_always_there=false;
                    }
                }
                if(is_always_there&&occurences.size()!=1){
                    isLL1=false;
                }
            }

        }
        return isLL1;
    }
    public ArrayList<Integer> nombre_occurences(String non_terminal){
        ArrayList<Integer> occurences=new ArrayList();
        for(int line=0;line<grammar_size;line++){
            if(this.grammar.get(line).getFirst().equals(non_terminal)){
                occurences.add(line);
            }
        }
        return occurences;
    }
    public void init_LL1_table() {
        ArrayList<ArrayList<String>> table = new ArrayList();
        ArrayList<String> terminal_list = new ArrayList();
        terminal_list.add("");
        terminal_list.addAll(this.terminal_list);
        table.add(terminal_list);
        for (int i = 0; i < this.non_terminal_list.size(); i++) {
            ArrayList<String> a = new ArrayList();
            a.add(this.non_terminal_list.get(i));

            for(int j=0;j<this.terminal_list.size();j++){
                a.add("");
            }
            table.add(a);
        }
        this.tableLL1=table;
    }
    /*
    public void build_LL1_table(){
        System.out.println(this.symboles_directeurs);
        for(int line=0;line<grammar_size;line++){

        }
    }
    */

    public void build_LL1_table(){
        for(int line=0;line<grammar_size;line++){
            String regle="";
            ArrayList<String> R=grammar.get(line);
            for(int j=0;j<R.size();j++){
                regle+=R.get(j);
                regle+=" ";
            }
            String A=this.grammar.get(line).get(0);
            ArrayList<Integer> occurences=nombre_occurences(A);
            for(int j=0;j<occurences.size();j++){
                ArrayList<String> symboles_directeur = this.symboles_directeurs.get(occurences.get(j));
                for(int k=0;k<symboles_directeur.size();k++){
                    String r=symboles_directeur.get(k);
                    ArrayList<String> bwaah=this.tableLL1.get(get_r_indice(A));
                    bwaah.set(get_A_indice(r),regle);
                    //System.out.println(regle);
                    this.tableLL1.set(get_r_indice(A),bwaah);
                }
            }
        }
    }

    public int get_A_indice(String A){
        int indice=1;
        for(int i=1;i<this.tableLL1.get(0).size();i++){
            if(A.equals(this.tableLL1.get(0).get(i))){
                indice=i;
            }
        }
        return indice;
    }
    public int get_r_indice(String r){
        int indice=1;
        for(int i=1;i<this.tableLL1.size();i++){
            if(r.equals(this.tableLL1.get(i).get(0))){
                indice=i;
            }
        }
        return indice;
    }
    public void display_LL1_table(){
        ArrayList<ArrayList<String>> matrix=this.tableLL1;
        for (int i = 0; i < matrix.size(); i++) {
            for (int j = 0; j < matrix.get(i).size(); j++) {
                System.out.print(matrix.get(i).get(j) + "\t");
            }
            System.out.println();
        }
    }
}
