package TDS;

import AS.AS;
import AST.AST;
import AST.ASTBuilder;
import AST.ASTNode;
import AST.ASTNodeType;

import java.util.List;

// ======= Parcours de l'AST ========

public class SymbolTableBuilder {
    public AST ast;
    public SymbolTable main_table;
    public int line;
    public int block_number;

    public SymbolTableBuilder(AS AS) {
        ast = new ASTBuilder(AS).build().getAst();
        line = 0;
        main_table = new SymbolTable();
        block_number = 0;
    }

    public void BuildSymbolTables() {
        int imbrication_number = 1;
        int block_number = 1;
        BuildAux(imbrication_number, ast);

    }

    public void BuildAux(int imbrication_number, AST ast) {
        ASTNode node = ast.getRoot();
        System.out.println("node " + node.toString());
        String node_string = node.toString();
        if (node_string.equals("Fun")) {
            imbrication_number++;
            block_number++;
            new_block(imbrication_number, ast);
        } else {
        }
        List<AST> children = ast.getChildren();
        for (AST child : children) {
            BuildAux(imbrication_number, child);
        }

    }

    public void new_block(int imbrication_number, AST ast) {
        List<AST> children = ast.getChildren();
        AST fun_name = children.get(1);


        SymbolTable new_table = new SymbolTable();
        new_table.block_number = block_number;
        new_table.imbrication_number = imbrication_number;

    }


    public String[] split_colon(String mot) {
        String[] split = mot.split(" : ");
        return split;
    }

    // ======= Controles sémantiques =========

    public void semantic_control() {
        boolean correct = true;
        correct = args_fun(ast);
    }

    public boolean devided_by_zero(AST ast) {//verifie les divisions par zero
        if (ast.getRoot().getType().equals(ASTNodeType.Divide)) {
            List<AST> children = ast.getChildren();
            return !children.get(1).equals("Integer : 0"); //retourne faux si division par zéro
        }
        return true;
    }


    public boolean args_fun(AST ast) {//verifie si le nombre d'arguments de la fonction est le nombre d'arguments qu'il y'a dans l'appel
        if (ast.getRoot().getType().equals(ASTNodeType.FunctionCallArguments)) {
            List<AST> children = ast.getChildren();
            String fun_name = children.get(0).toString();

        } else {
            List<AST> children = ast.getChildren();
            for (AST child : children) {
                args_fun(child);
            }
        }
        return true;
    }

}





