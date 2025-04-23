package TDS;
import AS.*;
import java.util.List;

// ======= Parcours de l'AST ========

public class SymbolTableBuilder {
    public AS AST;
    public SymbolTable main_table;
    public int line;
    public int block_number;

    public SymbolTableBuilder(AS AS) {
        AST = AS;
        line = 0;
        SymbolTable main_table = new SymbolTable();
        block_number = 0;
    }

    public void BuildSymbolTables() {
        int imbrication_number = 1;
        int block_number = 1;
        BuildAux(imbrication_number, AST);

    }

    public void BuildAux(int imbrication_number, AS AST) {
        ASNode node = AST.getRoot();
        System.out.println("node " + node.toString());
        String node_string = node.toString();
        if (node_string.equals("Fun")) {
            imbrication_number++;
            block_number++;
            new_block(imbrication_number, AST);
        } else {
        }
        List<AS> children = AST.getChildren();
        for (AS child : children) {
            BuildAux(imbrication_number, child);
        }

    }

    public void new_block(int imbrication_number, AS AST) {
        List<AS> children = AST.getChildren();
        AS fun_name = children.get(1);


        SymbolTable new_table = new SymbolTable();
        new_table.block_number = block_number;
        new_table.imbrication_number = imbrication_number;

    }


    public String[] split_colon(String mot) {
        String[] split = mot.split(" : ");
        return split;
    }

    // ======= Controles sémantiques =========

    public void semantic_control(){
        boolean correct = true;
        correct=args_fun(AST,correct);
    }

    public boolean devided_by_zero(AS AST) {//verifie les divisions par zero
        if(AST.getRoot().equals("Divide")){
            List<AS> children = AST.getChildren();
            return !children.get(1).equals("Integer : 0"); //retourne vrai si division par zéro
        }
        return true;
    }


    public boolean args_fun(AS AST,boolean correct) {//verifie si le nombre d'arguments de la fonction est le nombre d'arguments qu'il y'a dans l'appel
        if(AST.getRoot().equals("call")){
            List<AS> children = AST.getChildren();
            String fun_name = children.get(0).toString();
            
        }
        else{
            List<AS> children = AST.getChildren();
            for (AS child : children) {
                args_fun(child,correct);
            }
        }
        return correct;
    }

}





