package TDS;
import AS.*;
import TDS.Symbols.SymbolType;
import com.fasterxml.jackson.databind.JsonSerializer;
import parser.*;

import java.util.ArrayList;
import java.util.List;

public class SymbolTableBuilder {
    public AS AST;
    public ArrayList<SymbolTable> tables;
    public int line;
    public int block_number;
    public SymbolTableBuilder(AS AS) {
        AST = AS;
        tables = new ArrayList<>();
        line = 0;
        block_number = 0;
    }
    public void BuildSymbolTables(){
        int imbrication_number=1;
        int block_number=1;
        BuildAux(imbrication_number,AST);

    }
    public void BuildAux(int imbrication_number,AS AST){
        ASNode node=AST.getRoot();
        System.out.println("node " + node.toString());
        String node_string = node.toString();
        if(node_string.equals("Fun")){
            imbrication_number++;
            block_number++;
            new_block(imbrication_number);
        }
        else{
            if(node_string.indexOf(":")>0) {
                String[] split = split_colon(node_string);
                String before_colon = split[0]; //type
                String after_colon = split[1]; //valeur
                if ((after_colon).equals("STRING")) {
                    tables.get(block_number).addSymbol(after_colon, SymbolType.STRING, line,0); //il ne devrait pas y avoir de valeur attribuée ici, voir prochaine reu
                }
                if ((after_colon).equals("INTEGER")) {
                    tables.get(block_number).addSymbol(after_colon, SymbolType.INTEGER, line,0);
                }
                if ((after_colon).equals("IDENTIFIER")) {
                    tables.get(block_number).addSymbol(after_colon, SymbolType.IDENTIFIER, line, 0);
                }
            }
        }
        List<AS> children=AST.getChildren();
        for(AS child:children){
            BuildAux(imbrication_number,child);
        }

    }
    public void new_block(int imbrication_number){
        SymbolTable new_table = new SymbolTable();
        new_table.block_number = block_number;
        new_table.imbrication_number = imbrication_number;
        tables.add(new_table);
    }

    public void display_tables(){
        for(int i=0; i<tables.size(); i++){
            System.out.println(i);
            tables.get(i).printSymbolTable();
        }
    }
    public String[] split_colon(String mot){
        String[] split=mot.split(" : ");
        return split;
    }
}
