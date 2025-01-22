package parser;

import lexer.Lexer;

import java.util.ArrayList;

public class Parser {
    public final Lexer lexer; // importation du lexer
    public final ArrayList<String> token_types; // voir ligne 43
    public final ArrayList<ArrayList<String>> Table; //importation de la table ll(1)
    public final ArrayList<String> error_log;
    public final ArrayList<Tree> nodes; // noeuds a traiter, parcours en profondeur donc FIFO  je crois ???
    public Tree parsed_text; // arbre de retour
    public ArrayList<String> non_terminal_list; //liste des non terminaux
    public ArrayList<String> terminal_list; // liste des terminaux
    public int ligne;

    public Parser(String test_program) {
        // Initialisations
        this.lexer = new Lexer();
        lexer.read_program(test_program);
        Table t = new Table();
        this.Table = t.read_table();
        this.parsed_text = new Tree(Table.get(1).getFirst());
        this.error_log = new ArrayList<>();
        this.token_types = new ArrayList<>();
        build_non_terminal_list();
        build_terminal_list();
        this.ligne = 0;

        Tree axiome = new Tree(Table.get(1).getFirst()); // on va chercher l'axiome
        this.nodes = new ArrayList<>();
        nodes.add(axiome);

        for (int i = 0; i < lexer.lexed_text.size(); i++) {
            String token = lexer.lexed_text.get(i);
            if (lexer.lexed_text.get(i).charAt(0) == '<') { //Je suis très fiere de ce bloc
                if (lexer.lexed_text.get(i).charAt(2) == 'd') {
                    token_types.add("ident");
                } else if (lexer.lexed_text.get(i).charAt(2) == 'n') {
                    token_types.add("integer");
                } else if (lexer.lexed_text.get(i).charAt(2) == 't') {
                    token_types.add("string");
                }
            } else {
                token_types.add(token); // Pour Ident , Integer et String on ne peut pas directement match le token avec les non terminaux de la table
            }
        }
        System.out.println(lexer.lexed_text);
        System.out.println(this.token_types);
        System.out.println(lexer.lexed_text.size());
        System.out.println(this.token_types.size());
        //Fin initialisations
        this.token_types.add("fin");
        this.lexer.lexed_text.add("fin");
        if (this.lexer.error_log.isEmpty()) {
            Tree test = new Tree("File");
            prod(test);
            parsed_text = test;
            if (!this.error_log.isEmpty()) {
                for (String s : this.error_log) {
                    System.out.println(s);
                }
            }
        } else {
            lexer.display_lexed_test(lexer.lexed_text);
        }

    }
    public void prod(Tree node) {
        System.out.println("node " + node.getRoot());
        System.out.println(this.token_types);
        System.out.println("a lire " + this.token_types.getFirst());

        int ligne = 0; // idée: on va chercher la case précise de l'instruction a faire dans la table ll(1)
        int colonne = 0;
        while (!(node.getRoot().equals(this.Table.get(ligne).getFirst())) && ligne < Table.size() - 1) {
            ligne++;
        }
        while (!(this.token_types.getFirst().equals(this.Table.getFirst().get(colonne))) && colonne < Table.getFirst().size() - 1) {
            colonne++;
        }
        if (colonne >= 39) {
            colonne = 1;
        }
        String instruction = this.Table.get(ligne).get(colonne + 1);
        String[] words = instruction.split(" ");
//        System.out.println("instruction :" + instruction);
        if ((instruction.length() > 1)) {
            if (!words[2].equals("^")) {
                for (int i = 2; i < words.length; i++) {// on ajoute tout les fils a l'arbre
                    Tree child;
                    System.out.println("mot " + words[i]);
                    if (this.terminal_list.contains(words[i])) {//System.out.println("Lecture de " + this.lexer.lexed_text.get(0));//si on a lu un mot de la phrase a lire dans ce cas on actualise la liste de la phrase a lire
                        if (token_types.size() <= 1) return;
                        if (lexer.lexed_text.size() <= 1) return;
                        if (this.lexer.lexed_text.getFirst().equals(this.token_types.getFirst())) {
                            child = new Tree(words[i]);
                        } else {
                            child = new Tree(lexer.lexed_text.getFirst());
                        }
                        if (words[i].equals("newline")) {
                            this.ligne++;
                        }
                        if (words[i].equals(lexer.lexed_text.getFirst())||words[i].equals(token_types.getFirst())) {
                            this.lexer.lexed_text.removeFirst();
                            this.token_types.removeFirst();
                        }
                        node.addChild(child);

                    }
                    else if (this.non_terminal_list.contains(words[i])) {
                        //System.out.println("added node " + words[i]);
                        child = new Tree(words[i]);
                        prod(child);
                        node.addChild(child);
                    } else {
                        this.error_log.add("Ligne : " + this.ligne + " erreur on connait pas ");
                    }
                }
            }
        } else {
            this.error_log.add("Ligne : " + this.ligne + " syntax error");
            this.error_log.add("Détails sur l'erreur au niveau de : " + this.lexer.lexed_text.getFirst());
        }
    }

    public int is_node(String node) {
        int a = 0;
        for (int i = 1; i < this.Table.size() - 1; i++) {
            if (this.Table.get(i).getFirst().equals(node)) {
                a = 1;
                break;
            }
        }
        return a;
    }

    public void build_non_terminal_list() {
        ArrayList<String> non_terminal_list = new ArrayList<>();
        int i = 1;
        while (i < Table.size()) {
            non_terminal_list.add(Table.get(i).getFirst());
            i++;
        }
        this.non_terminal_list = non_terminal_list;
    }

    public void build_terminal_list() {
        ArrayList<String> terminal_list = new ArrayList<>();
        int i = 0;
        while (i < Table.getFirst().size()) {
            terminal_list.add(Table.getFirst().get(i));
            i++;
        }
        this.terminal_list = terminal_list;
    }
}
