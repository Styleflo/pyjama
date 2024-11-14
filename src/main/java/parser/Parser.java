package parser;

import parser.Tree;
import lexer.Lexer;

import java.util.ArrayList;

public class Parser {
    public Lexer lexer; // importation du lexer
    public ArrayList<String> token_types; // voir ligne 43
    public ArrayList<ArrayList<String>> Table; //importation de la table ll(1)
    public Tree parsed_text; // arbre de retour
    public ArrayList<String> error_log;
    public ArrayList<Tree> nodes; // noeuds a traiter, parcours en profondeur donc FIFO  je crois ???
    public Parser(String test_program){

        //Initialisations
        this.lexer=new Lexer();
        lexer.read_program(test_program);
        Table t =new Table();
        this.Table= t.read_table();
        this.parsed_text=new Tree(Table.get(1).getFirst());
        this.error_log=new ArrayList<>();
        this.token_types=new ArrayList<>();

        Tree axiome=new Tree(Table.get(1).getFirst()); // on va chercher l'axiome
        this.nodes=new ArrayList<>();
        nodes.add(axiome);

        for(int i=0;i<lexer.lexed_text.size();i++){
            String token=lexer.lexed_text.get(i);
            if(lexer.lexed_text.get(i).charAt(0)=='<') { //Je suis très fiere de ce bloc
                if (lexer.lexed_text.get(i).charAt(2) == 'd') {
                    token_types.add("ident");
                } else if (lexer.lexed_text.get(i).charAt(2) == 'n') {
                    token_types.add("integer");
                } else if (lexer.lexed_text.get(i).charAt(2) == 't') {
                    token_types.add("string");
                }
            }
            else{
                token_types.add(token); // Pour Ident , Integer et String on ne peut pas directement match le token avec les non terminaux de la table
            }
        }
        System.out.println(token_types);
        //Fin initialisations

        Tree test=new Tree("File");
        prod(test);
        test.print();
        /*

        while(!nodes.isEmpty()){
            System.out.println("node " + nodes.get(0).getRoot());
            prod(nodes.getFirst());
            this.nodes.removeFirst(); //on enelve le noeud deja visité
        }
        this.parsed_text=axiome;
        axiome.print();

         */
    }
    public void prod(Tree node){
        //System.out.println("node " +node.getRoot());
        //System.out.println("a lire "+this.token_types.get(0));
        int ligne=0; // idée: on va chercher la case précise de l'instruction a faire dans la table ll(1)
        int colonne=0;
        while(!(node.getRoot().equals(this.Table.get(ligne).getFirst()))&&ligne<Table.size()-1){
            ligne++;
        }
        while(!(this.token_types.getFirst().equals(this.Table.getFirst().get(colonne)))&&colonne<Table.getFirst().size()){
            colonne++;
        }
        String instruction=this.Table.get(ligne).get(colonne+1);
        String[] words = instruction.split(" ");
        String a="";
        if(instruction.equals("")){
            //System.out.println("Pas d'instruction !");
            //System.out.println(this.token_types);

        }
        else {
            a = words[2];
        }
        //System.out.println("instruction :"+instruction);
        if(a.length()>1){ //pour pas que ca soit epsilon ou ^ , j'ai pas trouvé mieux mdr
            for (int i = 2; i< words.length; i++) {// on ajoute tout les fils a l'arbre
                Tree child;
                if (words[i].equals(this.token_types.getFirst())) {
                    //System.out.println("Lecture de " + this.lexer.lexed_text.getFirst());//si on a lu un mot de la phrase a lire dans ce cas on actualise la liste de la phrase a lire
                    if(this.lexer.lexed_text.getFirst().equals(this.token_types.getFirst())){
                        child = new Tree(words[i]);
                    }
                    else{
                        child = new Tree(lexer.lexed_text.getFirst());
                    }
                    this.lexer.lexed_text.removeFirst();
                    this.token_types.removeFirst();
                } else {
                    if(is_node(words[i])==1) {
                        //System.out.println("New node " + words[i]);
                        child = new Tree(words[i]);
                        prod(child);
                    }
                    else{
                        child = new Tree("");
                    }
                }
                node.addChild(child);
            }
        }
    }
    public int is_node(String node){
        int a=0;
        for(int i=1;i<this.Table.size()-1;i++) {
            if(this.Table.get(i).getFirst().equals(node)) {
                a=1;
            }
        }
        return a;
    }
}
