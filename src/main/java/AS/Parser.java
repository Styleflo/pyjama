package AS;

import parser.Table;

import java.util.ArrayList;

public class Parser {
    public Lexer lexer; // importation du lexer
    public ArrayList<String> token_types; // voir ligne 43
    public ArrayList<ArrayList<String>> Table; //importation de la table ll(1)
    public AS tree; // arbre de retour
    public ArrayList<String> error_log;
    public ArrayList<AS> nodes; // noeuds a traiter, parcours en profondeur donc FIFO  je crois ???
    public ArrayList<String> non_terminal_list; //liste des non terminaux
    public ArrayList<String> terminal_list; // liste des terminaux
    public int ligne;

    public Parser(String test_program) {
        // Initialisations
        this.lexer = new Lexer();
        lexer.read_program(test_program);
        parser.Table t = new Table();
        this.Table = t.read_table();
        this.ligne = 0;
        ASNode ax = new ASNode(Table.get(1).getFirst());
        this.tree = new AS(ax);
        this.error_log = new ArrayList<>();
        this.token_types = new ArrayList<>();
        build_non_terminal_list();
        build_terminal_list();

        AS axiome = new AS(ax); // on va chercher l'axiome
        this.nodes = new ArrayList<>();
        nodes.add(axiome);

        for (ASNode token : lexer.tokens) {
           if (token.tokenType.equals(TokenType.IDENTIFIER)) {
                token_types.add("ident");
            } else if (token.tokenType.equals(TokenType.INTEGER)) {
                token_types.add("integer");
            } else if (token.tokenType.equals(TokenType.STRING)) {
                token_types.add("string");
            } else {
                token_types.add(TokenTypeConverter.toString(token.tokenType));
            }
        }

        //Fin initialisations
        this.token_types.add("fin");
        this.lexer.tokens.add(new ASNode("fin"));

        if (this.lexer.error_log.isEmpty()) {
            AS test = new AS(new ASNode("File"));
            prod(test);
            tree = test;

            if (!this.error_log.isEmpty()) {
                for (String s : this.error_log) {
                    System.out.println(s);
                }
            }
        } else {
            lexer.display_lexed_test(lexer.tokens);
        }

    }

    public void prod(AS node) {
        String instruction = getInstruction(node);
        String[] words = instruction.split(" ");
//        System.out.println("instruction :" + instruction);
        if ((instruction.length() > 1)) {
            if (!words[2].equals("^")) {
                for (int i = 2; i < words.length; i++) {// on ajoute tout les fils a l'arbre
                    AS child;
                    // System.out.println("mot " + words[i]);
                    if (this.terminal_list.contains(words[i])) {//System.out.println("Lecture de " + this.lexer.tokens.getFirst());//si on a lu un mot de la phrase a lire dans ce cas on actualise la liste de la phrase a lire
                        if (this.lexer.tokens.getFirst().equals(this.token_types.getFirst())) {
                            child = new AS(new ASNode(words[i], ligne, 0));
                        } else {
                            child = new AS(new ASNode(lexer.tokens.getFirst().toString(), ligne, 0));
                        }
                        if (words[i].equals("newline")) {
                            this.ligne++;
                        }
                        this.lexer.tokens.removeFirst();
                        this.token_types.removeFirst();
                        node.addChild(child);
                    } else if (this.non_terminal_list.contains(words[i])) {
                        //System.out.println("added node " + words[i]);
                        child = new AS(new ASNode(words[i], ligne, 0));
                        prod(child);
                        node.addChild(child);
                    } else {
                        this.error_log.add("Ligne : " + this.ligne + " erreur on connait pas ");
                    }
                }
            }
        } else {
            this.error_log.add("Ligne " + this.ligne + " : syntax error");
            this.error_log.add("Erreur au niveau de " + this.lexer.tokens.getFirst().toStringWithPosition());
        }
    }

    private String getInstruction(AS node) {
        String name = node.getRoot().getName();

        int ligne = 0; // idée: on va chercher la case précise de l'instruction a faire dans la table ll(1)
        int colonne = 0;

        while (!name.equals(this.Table.get(ligne).getFirst()) && ligne < Table.size() - 1) {
            ligne++;
        }

        while (!this.token_types.getFirst().equals(this.Table.getFirst().get(colonne)) && colonne < Table.getFirst().size() - 1) {
            colonne++;
        }

        if (colonne >= 38) {
            colonne = 1;
        }
        return this.Table.get(ligne).get(colonne + 1);
    }

    public int is_node(String node) {
        int a = 0;
        for (int i = 1; i < this.Table.size() - 1; i++) {
            if (this.Table.get(i).getFirst().equals(node)) {
                a = 1;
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
