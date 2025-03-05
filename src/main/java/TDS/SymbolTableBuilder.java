package TDS;
import AS.*;
import parser.*;

import java.util.ArrayList;

public class SymbolTableBuilder {
    public AS AST;
    public ArrayList<SymbolTable> tables;
    public SymbolTableBuilder(AS AS) {
        AST = AS;
        tables = new ArrayList<>();
    }
    public void BuildSymbolTables(){
        int imbrication_number=1;
        int block_number=1;
        BuildAux(imbrication_number,block_number);

    }
    public void BuildAux(int imbrication_number, int block_number){

    }

}
