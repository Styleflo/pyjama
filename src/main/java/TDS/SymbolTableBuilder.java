package TDS;

import AST.AST;
import AST.ASTNode;
import AST.ASTNodeType;
import TDS.Symbols.FunctionSymbol;
import TDS.Symbols.IdentifierSymbol;
import TDS.Symbols.IntegerSymbol;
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
            SymbolType return_symbol = null;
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
                    String parameter_name = (parameters_nodes.get(i).getRoot().getValue());
                    Symbol symbol = new IntegerSymbol(parameter_name, -1, 0);
                    parameters.add(symbol);
                }
                if (return_symbol != null) {
                    main_table.addFunctionSymbol(fun_name, return_symbol, 0, parameters);
                } else {
                    main_table.addFunctionSymbol(fun_name, 0, parameters);
                }
                try {
                    Symbol function_symbol = main_table.lookup(fun_name);
                    if (function_symbol.getType() == SymbolType.FUNCTION) {
                        FunctionSymbol functionSymbol = (FunctionSymbol) function_symbol;
                        FunctionSymbolTable LocalSymbolTable = functionSymbol.getLocalSymbolTable();
                        BuildLocalSymbolTable(LocalSymbolTable, ast);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        } else if (ast.getRoot().getType().equals(ASTNodeType.VariableAssignment)) {
            assign_variable(ast);
        } else if (ast.getRoot().getType().equals(ASTNodeType.ForIterator)) {
            String iterator_name = ast.getChildren().getFirst().getRoot().getValue();
            this.main_table.addSymbol(iterator_name, SymbolType.INTEGER, 0, 0);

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
            assign_variable_local(ast, LocalSymbolTable);
        } else if (ast.getRoot().getType().equals(ASTNodeType.ForIterator)) {
            String iterator_name = ast.getChildren().getFirst().getRoot().getValue();
            LocalSymbolTable.addSymbol(iterator_name, SymbolType.INTEGER, 0, 0);

        }
        List<AST> children = ast.getChildren();
        System.out.println(children.size() + " children size");
        for (AST child : children) {
            System.out.println(child.getRoot().toString() + "   child");
            BuildLocalSymbolTable(LocalSymbolTable, child);
        }
    }

    public void assign_variable(AST ast) {
        String variable_name = ast.getChildren().getFirst().getRoot().getValue();
        AST assigned_to = ast.getChildren().getLast();
        SymbolType symbolType = null;
        if (assigned_to.getChildren().isEmpty()) {

            if (assigned_to.getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = this.main_table.lookup(assigned_to.getRoot().getValue());
                    symbolType = symbol.getType();
                } catch (Exception ignored) {
                }
            } else {
                symbolType = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(assigned_to.getRoot().getType());
            }
        } else {
            symbolType = find_symbol_in_expr(assigned_to);
        }
        if (symbolType != null && symbolType.equals(SymbolType.INTEGER)) {
            this.main_table.addSymbol(variable_name, symbolType, 0, 0);
        } else {
            this.main_table.addSymbol(variable_name, symbolType, 0, assigned_to.getRoot().getValue());
        }
    }

    public SymbolType find_symbol_in_expr(AST ast) {
        List<AST> children = ast.getChildren();
        if (!is_calc_symbol(children.getFirst()) && !is_calc_symbol(children.getLast())) {
            SymbolType symbolType_left = null;
            if (children.getFirst().getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = this.main_table.lookup(children.getFirst().getRoot().getValue());
                    symbolType_left = symbol.getType();
                    if (symbolType_left.equals(SymbolType.FUNCTION)) {
                        FunctionSymbol functionSymbol = (FunctionSymbol) main_table.lookup(children.getFirst().getRoot().getValue());
                        symbolType_left = functionSymbol.getReturnType();
                    }
                } catch (Exception e) {
                }
            } else {
                symbolType_left = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(children.getFirst().getRoot().getType());
                if (symbolType_left.equals(SymbolType.FUNCTION)) {
                    FunctionSymbol functionSymbol = (FunctionSymbol) main_table.lookup(children.getFirst().getRoot().getValue());
                    symbolType_left = functionSymbol.getReturnType();
                }
            }
            SymbolType symbolType_right = null;
            if (children.getLast().getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = this.main_table.lookup(children.getLast().getRoot().getValue());
                    symbolType_right = symbol.getType();
                    if (symbolType_right.equals(SymbolType.FUNCTION)) {
                        FunctionSymbol functionSymbol = (FunctionSymbol) main_table.lookup(children.getFirst().getRoot().getValue());
                        symbolType_right = functionSymbol.getReturnType();
                    }
                } catch (Exception e) {
                }
            } else {
                symbolType_right = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(children.getLast().getRoot().getType());
                if (symbolType_right.equals(SymbolType.FUNCTION)) {
                    FunctionSymbol functionSymbol = (FunctionSymbol) main_table.lookup(children.getFirst().getRoot().getValue());
                    symbolType_right = functionSymbol.getReturnType();
                }
            }
//            if (!symbolType_left.equals(symbolType_right)) {
//                System.out.println("4 " + symbolType_left + " " + symbolType_right);
//                this.semantic_errors.add("symbol type mismatch 4");
//            }
            return symbolType_left;
        } else if (!is_calc_symbol(children.getFirst()) && is_calc_symbol(children.getLast())) {
            SymbolType symbolType_left = null;
            if (children.getFirst().getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = this.main_table.lookup(children.getFirst().getRoot().getValue());
                    symbolType_left = symbol.getType();
                } catch (Exception e) {
                }
            } else {
                symbolType_left = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(children.getFirst().getRoot().getType());
            }
            SymbolType symbolType_right = find_symbol_in_expr_aux(children.getLast(), symbolType_left);
            if (symbolType_right != null && !symbolType_right.equals(symbolType_left)) {
                System.out.println("3 " + symbolType_left + " " + symbolType_right);
                this.semantic_errors.add("symbol type mismatch 3");
            }
            return symbolType_right;
        } else if (!is_calc_symbol(children.getLast()) && is_calc_symbol(children.getFirst())) {
            SymbolType symbolType_right = null;
            if (children.getLast().getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = this.main_table.lookup(children.getLast().getRoot().getValue());
                    symbolType_right = symbol.getType();
                } catch (Exception e) {
                }

            } else {
                symbolType_right = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(children.getLast().getRoot().getType());
            }
            SymbolType symbolType_left = find_symbol_in_expr_aux(children.getFirst(), symbolType_right);
            if (symbolType_left != null && !symbolType_left.equals(symbolType_right)) {
                System.out.println("2 " + symbolType_left + " " + symbolType_right);
                this.semantic_errors.add("symbol type mismatch 2");
            }
            return symbolType_left;
        } else {
            SymbolType symbolType_left = find_symbol_in_expr(children.getFirst());
            SymbolType symbolType_right = find_symbol_in_expr(children.getLast());
            if (!symbolType_left.equals(symbolType_right)) {
                System.out.println("1 " + symbolType_left + " " + symbolType_right);
                this.semantic_errors.add("symbol type mismatch 1");
            }
            return symbolType_left;
        }

    }

    public SymbolType find_symbol_in_expr_aux(AST ast, SymbolType symbolType) {
        List<AST> children = ast.getChildren();
        SymbolType symbolType_left = null;
        SymbolType symbolType_right = null;
        if (is_calc_symbol(children.getFirst())) {
            symbolType_left = find_symbol_in_expr_aux(children.getFirst(), symbolType);
        } else {
            if (children.getFirst().getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = this.main_table.lookup(children.getFirst().getRoot().getValue());
                    symbolType_left = symbol.getType();
                } catch (Exception e) {
                }
            } else {
                symbolType_left = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(children.getFirst().getRoot().getType());
            }
        }
        if (is_calc_symbol(children.getLast())) {
            symbolType_right = find_symbol_in_expr_aux(children.getLast(), symbolType);
        } else {
            if (children.getLast().getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = this.main_table.lookup(children.getLast().getRoot().getValue());
                    symbolType_right = symbol.getType();
                } catch (Exception e) {
                }
            } else {
                symbolType_right = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(children.getLast().getRoot().getType());
            }
        }
        if (symbolType_left != null && !symbolType_left.equals(symbolType_right)) {
            this.semantic_errors.add("mauvais signe");
        }

        return symbolType_left;
    }

    //==========================================
    public void assign_variable_local(AST ast, FunctionSymbolTable LocalSymbolTable) {
        String variable_name = ast.getChildren().getFirst().getRoot().getValue();
        AST assigned_to = ast.getChildren().getLast();
        SymbolType symbolType = null;
        if (assigned_to.getChildren().isEmpty()) {
            if (assigned_to.getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = LocalSymbolTable.lookup(assigned_to.getRoot().getValue());
                    System.out.println(1);
                    symbolType = symbol.getType();
                } catch (Exception e) {
                }
            } else {
                System.out.println(2);
                symbolType = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(assigned_to.getRoot().getType());
            }
        } else {
            System.out.println(3);
            symbolType = find_symbol_in_expr_local(assigned_to, LocalSymbolTable);
        }
        System.out.println(symbolType);
        System.out.println(variable_name);
        if (symbolType != null && symbolType.equals(SymbolType.INTEGER)) {
            LocalSymbolTable.addSymbol(variable_name, symbolType, 0, 0);
        } else {
            LocalSymbolTable.addSymbol(variable_name, symbolType, 0, assigned_to.getRoot().getValue());
        }
    }

    public SymbolType find_symbol_in_expr_local(AST ast, FunctionSymbolTable LocalSymbolTable) {
        List<AST> children = ast.getChildren();
        if (!is_calc_symbol(children.getFirst()) && !is_calc_symbol(children.getLast())) {
            SymbolType symbolType_left = null;
            if (children.getFirst().getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = LocalSymbolTable.lookup(children.getFirst().getRoot().getValue());
                    if (symbol.getType().equals(SymbolType.FUNCTION)) {
                        symbolType_left = ((FunctionSymbol) symbol).getReturnType();
                    } else {
                        symbolType_left = symbol.getType();
                    }
                } catch (Exception e) {
                }
            } else {
                symbolType_left = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(children.getFirst().getRoot().getType());
            }
            SymbolType symbolType_right = null;
            if (children.getLast().getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = LocalSymbolTable.lookup(children.getLast().getRoot().getValue());
                    if (symbol.getType().equals(SymbolType.FUNCTION)) {
                        symbolType_right = ((FunctionSymbol) symbol).getReturnType();
                    } else {
                        symbolType_right = symbol.getType();
                    }
                } catch (Exception ignored) {
                }
            } else {
                symbolType_right = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(children.getLast().getRoot().getType());
            }
//            if (symbolType_left != null && !symbolType_left.equals(symbolType_right)) {
//                this.semantic_errors.add("symbol type mismatch 5");
//            }
            return symbolType_left;
        } else if (!is_calc_symbol(children.getFirst()) && is_calc_symbol(children.getLast())) {
            SymbolType symbolType_left = null;
            if (children.getFirst().getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = LocalSymbolTable.lookup(children.getFirst().getRoot().getValue());
                    symbolType_left = symbol.getType();
                } catch (Exception e) {
                }
            } else {
                symbolType_left = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(children.getFirst().getRoot().getType());
            }
            SymbolType symbolType_right = find_symbol_in_expr_aux_local(children.getLast(), symbolType_left, LocalSymbolTable);
            if (symbolType_right != null && !symbolType_right.equals(symbolType_left)) {
                this.semantic_errors.add("symbol type mismatch 6");
            }
            return symbolType_right;
        } else if (!is_calc_symbol(children.getLast()) && is_calc_symbol(children.getFirst())) {
            SymbolType symbolType_right = null;
            if (children.getLast().getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = LocalSymbolTable.lookup(children.getLast().getRoot().getValue());
                    symbolType_right = symbol.getType();
                } catch (Exception e) {
                }
            } else {
                symbolType_right = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(children.getLast().getRoot().getType());
            }
            SymbolType symbolType_left = find_symbol_in_expr_aux_local(children.getFirst(), symbolType_right, LocalSymbolTable);
            if (symbolType_left != null && !symbolType_left.equals(symbolType_right)) {
                this.semantic_errors.add("symbol type mismatch 7");
            }
            return symbolType_left;
        } else {
            SymbolType symbolType_left = find_symbol_in_expr_local(children.getFirst(), LocalSymbolTable);
            SymbolType symbolType_right = find_symbol_in_expr_local(children.getLast(), LocalSymbolTable);
            if (!symbolType_left.equals(symbolType_right)) {
                this.semantic_errors.add("symbol type mismatch 8");
            }
            return symbolType_left;
        }

    }

    public SymbolType find_symbol_in_expr_aux_local(AST ast, SymbolType symbolType, FunctionSymbolTable LocalSymbolTable) {
        List<AST> children = ast.getChildren();
        SymbolType symbolType_left = null;
        SymbolType symbolType_right = null;
        if (is_calc_symbol(children.getFirst())) {
            symbolType_left = find_symbol_in_expr_aux_local(children.getFirst(), symbolType, LocalSymbolTable);
        } else {
            if (children.getFirst().getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = LocalSymbolTable.lookup(children.getFirst().getRoot().getValue());
                    symbolType_left = symbol.getType();
                } catch (Exception e) {
                }
            } else {
                symbolType_left = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(children.getFirst().getRoot().getType());
            }
        }
        if (is_calc_symbol(children.getLast())) {
            symbolType_right = find_symbol_in_expr_aux_local(children.getLast(), symbolType, LocalSymbolTable);
        } else {
            if (children.getLast().getRoot().getType().equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = LocalSymbolTable.lookup(children.getLast().getRoot().getValue());
                    symbolType_right = symbol.getType();
                } catch (Exception e) {
                }
            } else {
                symbolType_right = from_AST_NODE_TYPE_TO_SYMBOL_TYPE(children.getLast().getRoot().getType());
            }
        }
        if (symbolType_left != null && !symbolType_left.equals(symbolType_right)) {
            this.semantic_errors.add("mauvais signe");
        }

        return symbolType_left;
    }

    //=========================================
    public Boolean is_calc_symbol(AST ast) {
        if (ast.getRoot().getType().equals(ASTNodeType.Plus) || ast.getRoot().getType().equals(ASTNodeType.Minus) || ast.getRoot().getType().equals(ASTNodeType.Multiply) || ast.getRoot().getType().equals(ASTNodeType.Divide)) {
            return true;
        } else {
            return false;
        }
    }

    public SymbolType from_AST_NODE_TYPE_TO_SYMBOL_TYPE(ASTNodeType astNodeType) {
        if (astNodeType.equals(ASTNodeType.String)) {
            return SymbolType.STRING;
        } else if (astNodeType.equals(ASTNodeType.Integer)) {
            return SymbolType.INTEGER;
        } else if (astNodeType.equals(ASTNodeType.Boolean)) {
            return SymbolType.BOOLEAN;
        } else {
            return SymbolType.IDENTIFIER; //au cas ou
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
            range_int_type(this.ast);
            fun_in_fun(this.ast);
            not_twice_the_same_identifier(this.ast);
            // minus_multiply_divide_only_with_int(this.ast);
            list_index(this.ast);
            List_int_type(this.ast);
            Nonexistent_declaration(this.ast);
        }
    }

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
            ASTNode rightRoot = ast.getChildren().get(1).getRoot();
            if (rightRoot.getType().equals(ASTNodeType.Integer) && rightRoot.getValue().equals("0")) {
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
            } catch (IllegalArgumentException ignored) {
            }
        } else {
            for (AST child : children) {
                args_fun(child);
            }
        }
    }

    public void fun_in_fun(AST ast) { // vérifie qu'une fonction n'est pas donné en argument d'une autre fonction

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
            ASTNodeType type_child = ast.getChildren().getFirst().getRoot().getType();
            SymbolType symbolType_left = null;
            if (type_child.equals(ASTNodeType.Identifier)) {
                try {
                    Symbol symbol = this.main_table.lookup(ast.getChildren().getFirst().getRoot().getValue());
                    symbolType_left = symbol.getType();
                } catch (Exception e) {
                }
            }
            if (!ast.getChildren().getFirst().getRoot().getType().equals(ASTNodeType.Integer) && symbolType_left != SymbolType.INTEGER) {
                System.out.println(symbolType_left);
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
        SymbolType symbolType_left = null;
        if (type.equals(ASTNodeType.Identifier)) {
            try {
                Symbol symbol = this.main_table.lookup(ast.getRoot().getValue());
                symbolType_left = symbol.getType();
            } catch (Exception e) {
            }
        }
        if (!(type.equals(ASTNodeType.Integer) || type.equals(ASTNodeType.Multiply) || type.equals(ASTNodeType.Divide) || type.equals(ASTNodeType.Minus)) && symbolType_left != SymbolType.INTEGER) {
            System.out.println("souci ici ");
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





