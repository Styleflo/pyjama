package TDS;

import AST.AST;
import AST.ASTNode;
import AST.ASTNodeType;
import TDS.Symbols.FunctionSymbol;
import TDS.Symbols.SymbolType;

import java.util.ArrayList;
import java.util.List;

// ======= Parcours de l'AST ========

public class SymbolTableBuilder {
    public AST ast;
    public SymbolTable main_table;
    public int line;
    public int block_number;
    public List<String> semantic_errors;

    public SymbolTableBuilder(AST as) {
        ast = as;
        line = 0;
        main_table = new SymbolTable();
        block_number = 0;
        semantic_errors = new ArrayList<>();
    }

    public void BuildSymbolTables() {
        this.main_table.imbrication_number = 1;
        this.main_table.block_number = 1;
        BuildAux(this.main_table.imbrication_number, this.ast);
    }

    public void BuildAux(int imbrication_number, AST ast) { //build de la main tds
        ASTNode node = ast.getRoot();
        String node_string = node.toString();
        //System.out.println(node_string);
        // Function symbol
        if (ast.getRoot().getType().equals(ASTNodeType.FunctionDeclaration)) {
            imbrication_number++;
            block_number++;
            String fun_name = ast.getChildren().getFirst().getRoot().getValue();
            AST Function_parameter_node = ast.getChildren().get(1);
            List<AST> parameters_nodes = Function_parameter_node.getChildren();
            SymbolType return_symbol = SymbolType.INTEGER;  // todo:changer, pour l'instant défaut à int

            if (ast.getChildren().getLast().getChildren().getLast().getRoot().getType().equals(ASTNodeType.Return)) {
                AST return_node = ast.getChildren().getLast().getChildren().getLast().getChildren().getFirst();
                if (return_node.getRoot().getType().equals(ASTNodeType.Integer)) {
                    return_symbol = SymbolType.INTEGER;
                } else if (return_node.getRoot().getType().equals(ASTNodeType.String)) {
                    return_symbol = SymbolType.STRING;
                } else if (return_node.getRoot().getType().equals(ASTNodeType.Boolean)) {
                    return_symbol = SymbolType.BOOLEAN;
                }
            }
            //gestion des parametres
            if (parameters_nodes.isEmpty()) {
                main_table.addFunctionSymbol(fun_name, 0);
            } else {
                List<Symbol> parameters = new ArrayList<>();
                for (int i = 0; i < parameters_nodes.size(); i++) {
                    String parameter_type = (parameters_nodes.get(i).getRoot().getType().toString());
                    String parameter_name = (parameters_nodes.get(i).getRoot().getValue().toString());
                    Symbol symbol = new Symbol(parameter_name, SymbolType.IDENTIFIER);
                    parameters.add(symbol);
                }
                if (return_symbol != null) {
                    main_table.addFunctionSymbol(fun_name, return_symbol, 0, parameters);
                } else {
                    main_table.addFunctionSymbol(fun_name, 0, parameters);
                }
                Symbol function_symbol = main_table.lookup(fun_name);
                if (function_symbol.getType() == SymbolType.FUNCTION) {
                    FunctionSymbol functionSymbol = (FunctionSymbol) function_symbol;
                    FunctionSymbolTable LocalSymbolTable = functionSymbol.getLocalSymbolTable();
                    BuildLocalSymbolTable(LocalSymbolTable, ast);
                }

            }

        } else if (ast.getRoot().getType().equals(ASTNodeType.VariableAssignment)) {
            AST variable_identifier = ast.getChildren().get(0);
            String variable_name = variable_identifier.getRoot().getValue();
            AST variable = ast.getChildren().get(1);

            String variable_value = variable.getRoot().getValue();
            if (variable.getRoot().getType().equals(ASTNodeType.Integer)) {
                int variable_int = Integer.parseInt(variable_value);
                this.main_table.addSymbol(variable_name, SymbolType.INTEGER, 0, variable_int);
            } else if (variable.getRoot().getType().equals(ASTNodeType.String)) {
                this.main_table.addSymbol(variable_name, SymbolType.STRING, 0, variable_value);
            } else if (variable.getRoot().getType().equals(ASTNodeType.Boolean)) {
                this.main_table.addSymbol(variable_name, SymbolType.BOOLEAN, 0, variable_value);
            } else {
                this.main_table.addSymbol(variable_name, SymbolType.IDENTIFIER, 0);
            }
            List<AST> children = ast.getChildren();
            for (AST child : children) {
                BuildAux(imbrication_number, child);
            }
        } else {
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
        if (ast.getRoot().getType().equals(ASTNodeType.VariableAssignment)) {
            AST variable_identifier = ast.getChildren().get(0);
            String variable_name = variable_identifier.getRoot().getValue();
            AST variable = ast.getChildren().get(1);

            String variable_value = variable.getRoot().getValue();
            if (variable.getRoot().getType().equals(ASTNodeType.Integer)) {
                int variable_int = Integer.parseInt(variable_value);
                System.out.println("added");
                LocalSymbolTable.addSymbol(variable_name, SymbolType.INTEGER, 0, variable_int);

            } else if (variable.getRoot().getType().equals(ASTNodeType.String)) {
                LocalSymbolTable.addSymbol(variable_name, SymbolType.STRING, 0, variable_value);
            } else if (variable.getRoot().getType().equals(ASTNodeType.Boolean)) {
                LocalSymbolTable.addSymbol(variable_name, SymbolType.BOOLEAN, 0, variable_value);
            } else {
            this.main_table.addSymbol(variable_name, SymbolType.IDENTIFIER, 0);
            }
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

    public void semantic_control() {
        exist(this.ast);
        if (this.semantic_errors.isEmpty()) {
            divided_by_zero(this.ast);
            args_fun(this.ast);
            type_operation(this.ast);
            range_int_type(this.ast);
            fun_in_fun(this.ast);
            not_twice_the_same_identifier(this.ast);
            minus_multiply_divide_only_with_int(this.ast);
            list_index(this.ast);
            List_int_type(this.ast);
            Nonexistent_declaration(this.ast);
        }
    }

//    public void exist(AST ast) {
//        switch (ast.getRoot().getType()) {
//            case VariableAssignment:
//                ASTNode node = ast.getChildren().getLast().getRoot();
//                if (main_table.lookup(node.toString()) == null) {
//                    this.semantic_errors.add("Semantic error : call to an indentifier that doesn't exist");
//                }
//                break;
//
//            case FunctionCall:
//                ASTNode node = ast.getChildren().getLast().getRoot();
//                if (main_table.lookup(node.toString()) == null) {
//                    this.semantic_errors.add("Semantic error : call to an indentifier that doesn't exist");
//                }
//                break;
//
//            case Len:
//                break;
//
//            case Print:
//                break;
//
//            case Range:
//                break;
//
//            case ForIterable:
//                break;
//
//            default:
//
//                break;
//
//
//        }
//    }

    public void exist(AST ast) {
        switch (ast.getRoot().getType()) {
            case Identifier:
                try {
                    main_table.lookup(ast.getRoot().getValue(), true);
                    List<AST> children = ast.getChildren();
                    for (AST child : children) {
                        exist(child);
                    }
                } catch (Exception e) {
                    this.semantic_errors.add("Semantic error : call to a indentifier or a function that doesn't exist");
                }
                break;
            default:
                List<AST> children = ast.getChildren();
                for (AST child : children) {
                    exist(child);
                }
                break;
        }
    }


    public void divided_by_zero(AST ast) {
        //verifie les divisions par zero
        if (ast.getRoot().getType().equals(ASTNodeType.Divide)) {
            if (ast.getChildren().get(1).getRoot().getValue().equals("0")) {
                this.semantic_errors.add("Semantic error : division by zero");
            }
        } else {
            List<AST> children = ast.getChildren();
            for (AST child : children) {
                divided_by_zero(child);
            }
        }
    }


    public void args_fun(AST ast) {//verifie si le nombre d'arguments de la fonction est le nombre d'arguments qu'il y'a dans l'appel
        List<AST> children = ast.getChildren();
        if (ast.getRoot().getType().equals(ASTNodeType.FunctionCall)) {
            String fun_name = children.get(0).getRoot().getValue();
            int number_of_args = children.get(1).getChildren().size();
            try {
                Symbol function_symbol = main_table.lookup(fun_name);
                if (function_symbol.getType() == SymbolType.FUNCTION) {
                    FunctionSymbol functionSymbol = (FunctionSymbol) function_symbol;
                    int number_of_args_declared = functionSymbol.getParameters().size();
                    if (number_of_args != number_of_args_declared) {
                        this.semantic_errors.add("Semantic error : argument count mismatch");
                    }
                }
            } catch (IllegalArgumentException ignored) { }
        } else {
            for (AST child : children) {
                args_fun(child);
            }
        }
    }

    public void fun_in_fun(AST ast) { // vérifie qu'une fonction n'est pas donné en argument d'une autre fonction

    }

    public void type_operation(AST ast) { // Vérifie que les opérations sont bien faites avec les memes types a chaque fois
        ASTNodeType type = ast.getRoot().getType();
        if (type.equals(ASTNodeType.Plus) || type.equals(ASTNodeType.Minus) || type.equals(ASTNodeType.Multiply) || type.equals(ASTNodeType.Divide)) {
            ASTNodeType first_type = ast.getChildren().getFirst().getRoot().getType();
            type_operation_aux(ast.getChildren().getLast(), first_type);
        } else {
            List<AST> children = ast.getChildren();
            for (AST child : children) {
                type_operation(child);
            }
        }
    }

    public void type_operation_aux(AST ast, ASTNodeType type) {
        ASTNodeType node_type = ast.getRoot().getType();
        if (type.equals(ASTNodeType.Plus) || type.equals(ASTNodeType.Minus) || type.equals(ASTNodeType.Multiply) || type.equals(ASTNodeType.Divide)) {
            if (!(ast.getChildren().getFirst().getRoot().getType().equals(type)) && !node_type.equals(ASTNodeType.Identifier)) {
                this.semantic_errors.add("Semantic error : type mismatch");
            }
            type_operation_aux(ast.getChildren().getLast(), type);
        } else {
            if (!(node_type.equals(type)) && !node_type.equals(ASTNodeType.Identifier)) {
                this.semantic_errors.add("Semantic error : type mismatch");
            }
        }
    }

    public void range_int_type(AST ast) { // verifie que pour un for i in range i soit bien un int
        if (ast.getRoot().getType().equals(ASTNodeType.FunctionCall)) {
            if (ast.getChildren().getFirst().getRoot().getValue().equals("range")) {
                if (ast.getChildren().getLast().getChildren().size() != 1) {
                    this.semantic_errors.add("Semantic error : incorrect use of range function");
                } else if (!(ast.getChildren().getLast().getChildren().getFirst().getRoot().getType().equals(ASTNodeType.Integer))) {
                    this.semantic_errors.add("Semantic error : incorrect use of range function");
                }
            }

        } else {
            List<AST> children = ast.getChildren();
            for (AST child : children) {
                range_int_type(child);
            }
        }
    }

    public void not_twice_the_same_identifier(AST ast) { // vérifie que pour une déclaration de fonction il n'y a pas deux fois le meme identifier
        if (ast.getRoot().getType().equals(ASTNodeType.FunctionDeclaration)) {
            AST function_parameters = ast.getChildren().get(1);
            ArrayList<String> parameters_names = new ArrayList<>();
            List<AST> children = function_parameters.getChildren();
            for (AST child : children) {
                if (parameters_names.contains(child.getRoot().getValue())) {
                    this.semantic_errors.add("Semantic error : duplicate identifier found");
                } else {
                    parameters_names.add(child.getRoot().getValue());
                }
            }
        } else {
            List<AST> children = ast.getChildren();
            for (AST child : children) {
                not_twice_the_same_identifier(child);
            }
        }
    }

    public void minus_multiply_divide_only_with_int(AST ast) { // le nom de la fonction parle pour lui meme
        ASTNodeType type = ast.getRoot().getType();
        if (type.equals(ASTNodeType.Minus) || type.equals(ASTNodeType.Multiply) || type.equals(ASTNodeType.Divide)) {
            if (!(ast.getChildren().getFirst().getRoot().getType().equals(ASTNodeType.Integer))) {
                this.semantic_errors.add("Semantic error : incorrect use of minus or multiply or divide");
            } else {
                must_be_integer(ast.getChildren().getLast());
            }
        } else {
            List<AST> children = ast.getChildren();
            for (AST child : children) {
                minus_multiply_divide_only_with_int(child);
            }
        }

    }

    public void must_be_integer(AST ast) { // fonction auxilliaire de minus_divide_multiply_only_with_int
        ASTNodeType type = ast.getRoot().getType();
        if (!(type.equals(ASTNodeType.Integer) || type.equals(ASTNodeType.Multiply) || type.equals(ASTNodeType.Divide) || type.equals(ASTNodeType.Minus))) {
            this.semantic_errors.add("Semantic error : incorrect use of minus or multiply or divide");
        }
        List<AST> children = ast.getChildren();
        for (AST child : children) {
            must_be_integer(child);
        }
    }

    public void list_index(AST ast) { // pour L[i] , verifier que 0<=i<len(L)

    }

    public void List_int_type(AST ast) {// meme principe que range int type

    }

    public void Nonexistent_declaration(AST ast) { // verifie qu'un symbole est bien déclaré avant utilisation

    }

}





