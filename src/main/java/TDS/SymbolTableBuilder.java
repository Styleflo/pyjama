package TDS;
import AS.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import AST.*;
import TDS.Symbols.FunctionSymbol;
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

    public void BuildAux(int imbrication_number, AST ast) { //build de la main tds
        ASTNode node = ast.getRoot();
        String node_string = node.toString();
        System.out.println(node_string);
        // Function symbol
        if (ast.getRoot().getType().equals(ASTNodeType.FunctionDeclaration)) {
            imbrication_number++;
            block_number++;
            String fun_name=ast.getChildren().get(0).getRoot().toString();
            AST Function_parameter_node=ast.getChildren().get(1);
            List<AST> parameters_nodes = Function_parameter_node.getChildren();
            //gestion des parametres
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
                Symbol function_symbol = main_table.lookup(fun_name);
                if(function_symbol.getType()==SymbolType.FUNCTION){
                    FunctionSymbol functionSymbol = (FunctionSymbol) function_symbol;
                    FunctionSymbolTable LocalSymbolTable = functionSymbol.getLocalSymbolTable();
                    BuildLocalSymbolTable(LocalSymbolTable,ast);
                }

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
            List<AST> children = ast.getChildren();
            for (AST child : children) {
                BuildAux(imbrication_number, child);
            }
        }


    }

    public void BuildLocalSymbolTable(FunctionSymbolTable LocalSymbolTable, AST ast) {
        ASTNode node = ast.getRoot();
        String node_string = node.toString();
        System.out.println(node_string + "   local");
        if(ast.getRoot().getType().equals(ASTNodeType.Integer)){
            String value=ast.getRoot().getValue();
            LocalSymbolTable.addSymbol(value, SymbolType.INTEGER,0,value);
        }
        else if(ast.getRoot().getType().equals(ASTNodeType.String)){

            String value=ast.getRoot().getValue();

            LocalSymbolTable.addSymbol(value, SymbolType.STRING,0,value);
        }
        List<AST> children = ast.getChildren();
        System.out.println(children.size() + " children size");
        for (AST child : children) {
            System.out.println(child.getRoot().toString() + "   child");
            BuildLocalSymbolTable(LocalSymbolTable, child);
        }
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





