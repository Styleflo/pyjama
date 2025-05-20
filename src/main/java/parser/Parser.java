package parser;

import AS.AS;
import AS.ASNode;
import AS.TokenType;
import AS.TokenTypeConverter;
import lexer.Lexer;

import java.util.ArrayList;

public class Parser {
    public final Lexer lexer; // importation du lexer
    public final ArrayList<TokenType> token_types; // voir ligne 43
    public final ArrayList<ArrayList<String>> tableLL1; //importation de la table ll(1)
    public final ParserResult result; // resultat du parser
    public final ArrayList<String> error_log;
    public final ArrayList<AS> nodes; // noeuds a traiter, parcours en profondeur donc FIFO  je crois ???
    public AS tree; // arbre de retour
    public ArrayList<String> non_terminal_list; //liste des non terminaux
    public ArrayList<String> terminal_list; // liste des terminaux
    public int ligne;

    public Parser(String program_code) {
        // Initialisations
        this.lexer = new Lexer();
        lexer.read_program(program_code);

        parser.Table t = new Table();
        this.tableLL1 = t.read_table();
        this.ligne = 0;
        this.error_log = new ArrayList<>();
        this.token_types = new ArrayList<>();

        build_non_terminal_list();
        build_terminal_list();

        AS axiome = new AS(new ASNode(tableLL1.get(1).getFirst())); // on va chercher l'axiome
        this.nodes = new ArrayList<>();
        nodes.add(axiome);

        for (ASNode token : lexer.tokens) {
            token_types.add(token.tokenType);
        }

        // Fin initialisations
        this.token_types.add(TokenType.EOF);
        this.lexer.tokens.add(new ASNode("fin"));

        if (this.lexer.error_log.isEmpty()) {
            tree = new AS(new ASNode("File"));
            prod(tree);

            if (this.error_log.isEmpty()) {
                result = new ParserResult(tree);
            } else {
                result = new ParserResult(error_log.toString());
            }
        } else {
            result = new ParserResult(lexer.error_log.toString());
        }
    }

    public void prod(AS node) {
        String instruction = getInstruction(node);
        String[] words = instruction.split(" ");

        if (instruction.length() > 1) {
            if (!words[2].equals("^")) {
                for (int i = 2; i < words.length; i++) {
                    // on ajoute tous les fils à l'arbre
                    AS child;
                    if (this.terminal_list.contains(words[i])) {
                        if (token_types.size() <= 1) return;
                        if (lexer.tokens.size() <= 1) return;
                        // si on a lu un mot de la phrase a lire on actualise la liste de la phrase a lire
                        ASNode first = this.lexer.tokens.getFirst();
                        child = new AS(first);
                        if (words[i].equals("newline")) {
                            this.ligne++;
                        }
                        if (words[i].equals(TokenTypeConverter.toString(first.tokenType))
                                || words[i].equals(TokenTypeConverter.toString(token_types.getFirst()))) {
                            this.lexer.tokens.removeFirst();
                            this.token_types.removeFirst();
                        }
                        node.addChild(child);
                    } else if (this.non_terminal_list.contains(words[i])) {
                        child = new AS(new ASNode(words[i], ligne, 0));
                        prod(child);
                        node.addChild(child);
                    } else {
                        this.error_log.add("Ligne : " + this.ligne + " erreur on connait pas ");
                    }
                }
            }
        } else {
            ASNode first = this.lexer.tokens.getFirst();
            this.error_log.add("Ligne " + this.ligne + " : syntax error");
            this.error_log.add("Erreur avant " + first.toStringWithPosition());
        }
    }

    private String getInstruction(AS node) {
        String name = node.getRoot().getName();

        int ligne = 0; // idée: on va chercher la case précise de l'instruction a faire dans la table ll(1)
        int colonne = 0;

        while (!name.equals(tableLL1.get(ligne).getFirst()) && ligne < tableLL1.size() - 1) {
            ligne++;
        }

        while (!TokenTypeConverter.toString(token_types.getFirst()).equals(tableLL1.getFirst().get(colonne))
                && colonne < tableLL1.getFirst().size() - 1) {
            colonne++;
        }

        if (colonne >= 38) {
            colonne = 1;
        }

        return tableLL1.get(ligne).get(colonne + 1);
    }

    public void build_non_terminal_list() {
        ArrayList<String> non_terminal_list = new ArrayList<>();
        int i = 1;
        while (i < tableLL1.size()) {
            non_terminal_list.add(tableLL1.get(i).getFirst());
            i++;
        }
        this.non_terminal_list = non_terminal_list;
    }

    public void build_terminal_list() {
        ArrayList<String> terminal_list = new ArrayList<>();
        int i = 0;
        while (i < tableLL1.getFirst().size()) {
            terminal_list.add(tableLL1.getFirst().get(i));
            i++;
        }
        this.terminal_list = terminal_list;
    }

    public ParserResult getResult() {
        return result;
    }
}
