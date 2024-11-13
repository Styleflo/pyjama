package parser;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class Table {
    public String table_directory;
    public ArrayList<ArrayList<String>> table;
    public ArrayList<String> line;
    public ArrayList<String> error_log;

    public Table() {
        table_directory = "src/main/java/parser/table_ll(1)_2 - Feuille 1.tsv";
        table = new ArrayList<ArrayList<String>>();
        line = new ArrayList<String>();
        error_log = new ArrayList<>();
    }

    public ArrayList<ArrayList<String>> read_table() {
        try {
            File table_ll1 = new File(table_directory);
            Scanner Reader = new Scanner(table_ll1);
            while (Reader.hasNextLine()) {
                table.add(getReadLine(Reader.nextLine()));
                //ajoute chacune des lignes du tableau dans la matrice
            }
            Reader.close();

        } catch (FileNotFoundException e) {
            System.out.println("Table LL1 not found");
        }
        return table;
    }
    private ArrayList<String> getReadLine(String line) {
        ArrayList<String> elements = new ArrayList<String>();
        try (Scanner lineReader = new Scanner(line)) {
            lineReader.useDelimiter("\t"); //utilise les tabulation en séparateur
            while (lineReader.hasNext()) {
                elements.add(lineReader.next());
                //construit une ligne du tableau
            }
        }
        return elements;
    }

    public void display_table(ArrayList<ArrayList<String>> table){
        if(this.error_log.size()==0) {
            for (int i = 0; i < table.size(); i++) {
                System.out.println(table.get(i));
            }
        }
        else{
            for (int i = 0; i<error_log.size(); i++){
                System.out.println(error_log.get(i));
            }
        }
    }
}