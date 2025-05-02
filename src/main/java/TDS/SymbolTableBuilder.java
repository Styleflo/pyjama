package TDS;
import AS.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import AST.*;
import TDS.Symbols.SymbolType;

// ======= Parcours de l'AST ========

public class SymbolTableBuilder {
    public AST ast;
    public SymbolTable main_table;
    public int line;
    public int block_number;

    public SymbolTableBuilder(AST as) {
        ast=as;
        line = 0;
        main_table = new SymbolTable();
        block_number = 0;
    }

    public void BuildSymbolTables() {
        this.main_table.imbrication_number = 1;
        this.main_table.block_number = 1;
        BuildAux(this.main_table.imbrication_number, this.ast);

    }

    public void BuildAux(int imbrication_number, AST ast) {
        ASTNode node = ast.getRoot();
        String node_string = node.toString();
        if (ast.getRoot().getType().equals(ASTNodeType.FunctionDeclaration)) {
            imbrication_number++;
            block_number++;
            String fun_name=ast.getChildren().get(0).getRoot().toString();
            AST Function_parameter_node=ast.getChildren().get(1);
            List<AST> parameters_nodes = Function_parameter_node.getChildren();
            if(parameters_nodes.isEmpty()) {
                main_table.addFunctionSymbol(fun_name,0);
            }
            else{
                List<Symbol> parameters = new ArrayList<>();
                for(int i=0; i<parameters_nodes.size(); i++) {
                    String parameter_type =(parameters_nodes.get(i).getRoot().getType().toString());
                    String parameter_name =(parameters_nodes.get(i).getRoot().getValue().toString());
                    Symbol symbol= new Symbol(parameter_name,SymbolType.STRING);
                    parameters.add(symbol);
                }
                main_table.addFunctionSymbol(fun_name,0,parameters);
            }


        } else {
            if(ast.getRoot().getType().equals(ASTNodeType.Integer)){
                String value=ast.getRoot().getValue();
                this.main_table.addSymbol(value, SymbolType.INTEGER,0,value);
            }
            else if(ast.getRoot().getType().equals(ASTNodeType.String)){

                String value=ast.getRoot().getValue();

                this.main_table.addSymbol(value, SymbolType.STRING,0,value);
            }
            else if(ast.getRoot().getType().equals(ASTNodeType.Identifier)){

                String value=ast.getRoot().getValue();
                System.out.println(value);
                this.main_table.addSymbol_identifier(value, SymbolType.IDENTIFIER,0,value);
            }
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

    public void semantic_control(){
        boolean correct = true;
        correct=args_fun(ast);
    }

    public boolean devided_by_zero(AST ast) {//verifie les divisions par zero
        if(ast.getRoot().getType().equals(ASTNodeType.Divide)){
            List<AST> children = ast.getChildren();
            return !children.get(1).equals("Integer : 0"); //retourne faux si division par zéro
        }
        return true;
    }


    public boolean args_fun(AST ast) {//verifie si le nombre d'arguments de la fonction est le nombre d'arguments qu'il y'a dans l'appel
        if(ast.getRoot().getType().equals(ASTNodeType.FunctionCallArguments)){
            List<AST> children = ast.getChildren();
            String fun_name = children.get(0).toString();
            
        }
        else{
            List<AST> children = ast.getChildren();
            for (AST child : children) {
                args_fun(child);
            }
        }
        return true;
    }

}





