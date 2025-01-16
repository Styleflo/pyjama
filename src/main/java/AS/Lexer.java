package AS;

import lexer.token_list;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import static AS.TokenType.*;


public class Lexer {
    public String test_directory;
    public ArrayList<ASNode> tokens;
    public int char_number; // Caractérise le i eme caractere sur la ligne lue
    public int line_number; // caracterise la i eme ligne lue
    public int n; // nombre d'indentations
    public ArrayList<String> error_log;

    public Lexer() {
        test_directory = "examples/programs/";
        tokens = new ArrayList<>();
        char_number = 0;
        line_number = 0;
        n = 0;
        error_log = new ArrayList<>();
    }

    public ArrayList<ASNode> read_program(String file_name) {
        try {
            File test_program = new File(test_directory + file_name);
            Scanner Reader = new Scanner(test_program);
            while (Reader.hasNextLine()) {
                String ligne = Reader.nextLine();
                if (is_ASCII(ligne, line_number) == 1) {
                    read_new_line(ligne);
                    read_line(ligne);
                    this.line_number++;
                    this.char_number = 0;
                }
            }
            end_of_program();
            Reader.close();
        } catch (FileNotFoundException e) {
            System.out.println("programme non trouvé");
        }
        return this.tokens;
    }

    public void read_new_line(String ligne) { // s'execute a chaque nouvelle ligne
        if (!ligne.isEmpty()) {// si la ligne est vide, on la passe
            //System.out.println("ligne "+ligne);
            int spaces = 0; // nombre d'espaces
            this.tokens.add(new ASNode(NEWLINE, line_number, char_number));
            while (Character.isWhitespace(ligne.charAt(char_number))) {
                spaces++;
                char_number++;
            }
            int m = spaces / 4;
            if (this.n < m) {
                this.tokens.add(new ASNode(BEGIN, line_number, char_number));
                this.n++;
            }
            if (this.n > m) {
                int difference = this.n - m;
                for (int i = 0; i < difference; i++) {
                    this.tokens.add(new ASNode(END, line_number, char_number));
                    this.n--;
                }
            }
        }
    }

    public void end_of_program() { // permet d'afficher EOF et les END manquants si necessaire
        while (this.n != 0) {
            this.tokens.add(new ASNode(NEWLINE, line_number, char_number));
            this.tokens.add(new ASNode(END, line_number, char_number));
            n--;
        }
        this.tokens.add(new ASNode(NEWLINE, line_number, char_number));
        this.tokens.add(new ASNode(EOF, line_number, char_number));
    }

    public void read_line(String ligne) {
        String word = "";
        while (this.char_number < ligne.length() && ligne.charAt(this.char_number) != '#') { // on s'arrete a la fin de la ligne
            if (ligne.charAt(this.char_number) == '"') {
                word = skip_to_end_string(ligne, word);
                //System.out.println("word " +word);

            }
            if (this.char_number == ligne.length()) {
                break;
            }
            if (!Character.isWhitespace(ligne.charAt(char_number))) {
                word += ligne.charAt(this.char_number);
            } else {
                read_word(word);
                word = "";
            }
            this.char_number++;

        }
        if (!word.isEmpty()) {
            read_word(word);
        }
    }

    public void read_word(String word) {
        //System.out.println("word " + word);
        token_list tokens = new token_list();
        int pos = 0; // position au sein du mot
        StringBuilder token = new StringBuilder();
        if (tokens.tokens.contains(word)) {
            this.tokens.add(new ASNode(TokenTypeConverter.convert(word), line_number, char_number));
            pos += word.length();
        } else {
            if (is_operator(word.charAt(pos)) == 1) {
                token.append(word.charAt(pos));
                pos++;
                if (pos < word.length() && tokens.tokens.contains(token.toString() + word.charAt(pos))) {
                    token.append(word.charAt(pos));
                    pos++;
                }
                this.tokens.add(new ASNode(TokenTypeConverter.convert(token.toString()), line_number, char_number));
            } else if (word.charAt(pos) == '"') {
                pos++;
                while (pos < word.length() && word.charAt(pos) != '"') {
                    if (word.charAt(pos) == '\\') {
                        if (pos < word.length() - 1 && word.charAt(pos + 1) == '"') {
                            pos++;
                        }
                    }
                    token.append(word.charAt(pos));
                    pos++;
                }
                pos++;
                this.tokens.add(new ASNode(STRING, token.toString(), line_number, char_number));
            } else {
                while (pos < word.length() && (Character.isLetter(word.charAt(pos)) || Character.isDigit(word.charAt(pos)) || word.charAt(pos) == '_' || Character.isWhitespace(word.charAt(pos)))) {
                    token.append(word.charAt(pos));
                    pos++;
                }
                if (token.toString().matches("\\d+")) {
                    this.tokens.add(new ASNode(INTEGER, token.toString(), line_number, char_number));
                } else {
                    if (tokens.tokens.contains(token.toString())) {
                        this.tokens.add(new ASNode(TokenTypeConverter.convert(token.toString()), line_number, char_number));
                    } else {
                        this.tokens.add(new ASNode(IDENTIFIER, token.toString(), line_number, char_number));
                    }
                }
            }
        }
        if (pos < word.length()) {
            //System.out.println(word.substring(pos));
            read_word(word.substring(pos));
        }
    }

    public int is_operator(char c) {
        if (c == '<' || c == '>' || c == '=' || c == '+' || c == '-' || c == '*' || c == '/' || c == '!' || c == ':' || c == ';' || c == '%' || c == '(' || c == ')' || c == '[' || c == ']' || c == ',') {
            return 1;
        } else {
            return 0;
        }
    }

    public void display_lexed_test(ArrayList<ASNode> lexed_text) {
        if (this.error_log.isEmpty()) {
            for (ASNode s : lexed_text) {
                System.out.println(s.toString());
            }
        } else {
            for (String s : error_log) {
                System.out.println(s);
            }
        }
    }

    public int is_ASCII(String ligne, int num_ligne) {
        int a = 1;
        for (int i = 0; i < ligne.length(); i++) {
            if ((int) ligne.charAt(i) > 128) {
                a = 0;
                break;
            }
        }
        if (a == 0) {
            this.error_log.add("error line " + num_ligne + " Non ASCII character detected");
            return 0;
        } else {
            return 1;
        }
    }

    public String skip_to_end_string(String line, String word) {

        word += line.charAt(this.char_number);
        System.out.println(word);
        this.char_number++;
        StringBuilder wordBuilder = new StringBuilder(word);
        while (this.char_number < line.length() - 1 && line.charAt(this.char_number) != '"') {
            if (line.charAt(this.char_number) == '\\') {
                if (line.charAt(this.char_number + 1) == '"') {
                    wordBuilder.append(line.charAt(this.char_number));
                    this.char_number++;
                    wordBuilder.append(line.charAt(this.char_number));
                    this.char_number++;
                } else {
                    wordBuilder.append(line.charAt(this.char_number));
                    this.char_number++;
                }
            } else {
                wordBuilder.append(line.charAt(this.char_number));
                this.char_number++;
            }
        }
        word = wordBuilder.toString();
        if (word.length() != 1) {
            word += line.charAt(this.char_number);
            this.char_number++;
        } else if (char_number == line.length() - 1) {
            if (line.charAt(char_number) == '"') {
                word += line.charAt(char_number);
                this.char_number++;
            }
        } else {
            System.out.println("mot defectueux : " + word);
            System.out.println(line.length());
            System.out.println(char_number);
            error_log.add("Lexical error, isolated \"");
        }
        return word;
    }

    private static final Map<String, TokenType> symbolMap = new HashMap<>();

    static {
        symbolMap.put("(", TokenType.LEFT_PAREN);
        symbolMap.put(")", TokenType.RIGHT_PAREN);
        symbolMap.put("{", TokenType.LEFT_BRACE);
        symbolMap.put("}", TokenType.RIGHT_BRACE);
        symbolMap.put("+", TokenType.PLUS);
        symbolMap.put("-", TokenType.MINUS);
        symbolMap.put("*", TokenType.STAR);
        symbolMap.put("//", TokenType.DOUBLE_SLASH);
        symbolMap.put("%", TokenType.MOD);
        // Add other symbols as needed
    }

    public static TokenType convertToTokenType(String value) {
        TokenType tokenType = symbolMap.get(value);
        if (tokenType != null) {
            return tokenType;
        }
        for (TokenType type : TokenType.values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        return null; // or throw an exception if preferred
    }
}
