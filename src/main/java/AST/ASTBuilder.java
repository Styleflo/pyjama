package AST;

import AS.AS;
import AS.ASNode;
import AS.TokenType;

import java.util.Set;

import static AST.ASTNodeType.*;

public class ASTBuilder {
    private final AST ast;
    private final AS as;

    public ASTBuilder(AS as) {
        this.ast = new AST();
        this.as = as;
    }

    public AST getAst() {
        return ast;
    }

    public ASTBuilder build() {
        buildAST(as);
        return this;
    }

    private void buildAST(AS currentAS) {
        String rootName = currentAS.getRoot().getName();

        // Handle different root node types
        switch (rootName) {
            case "MoreFunOrStatements":
            case "MoreStatement":
                // Process each child independently
                for (AS child : currentAS.getChildren()) {
                    buildAST(child);
                }
                break;

            case "Fun":
                // Process function declaration
                addFunctionDeclaration(buildFunctionDeclaration(currentAS));
                break;

            case "Statement":
                // Process statements
                AST statementTree = buildStatement(currentAS);
                if (statementTree != null) {
                    addStatement(statementTree);
                }
                break;

            default:
                // Process other node types as needed
                if (currentAS.getChildren() != null && !currentAS.getChildren().isEmpty()) {
                    for (AS child : currentAS.getChildren()) {
                        buildAST(child);
                    }
                }
                break;
        }
    }

    private AST buildFunctionDeclaration(AS functionAS) {
        // Create function declaration node
        AST functionTree = new AST(new ASTNode(FunctionDeclaration));

        // Find the function name (first IDENTIFIER child)
        String functionName = null;
        for (AS child : functionAS.getChildren()) {
            if (child.getRoot().getTokenType() == TokenType.IDENTIFIER) {
                functionName = child.getRoot().getValue();
                break;
            }
        }

        if (functionName != null) {
            // Add function name node
            functionTree.addChild(new AST(new ASTNode(Identifier, functionName)));

            // Create parameters node
            AST parametersTree = new AST(new ASTNode(FunctionsParamaters));
            functionTree.addChild(parametersTree);

            // Find and add parameters
            for (AS child : functionAS.getChildren()) {
                if (child.getRoot().getName().equals("Idents")) {
                    for (AS paramAS : child.getChildren()) {
                        if (paramAS.getRoot().getTokenType() == TokenType.IDENTIFIER) {
                            parametersTree.addChild(new AST(new ASTNode(Identifier, paramAS.getRoot().getValue())));
                        }
                    }
                    break;
                }
            }

            // Create function body node
            AST bodyTree = new AST(new ASTNode(Statements));
            functionTree.addChild(bodyTree);

            // Find and process function body
            for (AS child : functionAS.getChildren()) {
                if (child.getRoot().getName().equals("FunSuite") ||
                        child.getRoot().getName().equals("FunStatement") ||
                        child.getRoot().getName().equals("FunOneliner")) {
                    processStatements(bodyTree, child);
                }
            }
        }

        return functionTree;
    }

    private AST buildStatement(AS statementAS) {
        // Create appropriate AST node based on statement type
        ASNode firstChildRoot = statementAS.getChild(0).getRoot();

        if (firstChildRoot.getTokenType().equals(TokenType.IDENTIFIER)) {
            if (statementAS.getChild(1).getChild(0).getRoot().getTokenType().equals(TokenType.LEFT_PAREN)) {
                return buildFunctionCall(statementAS);
            } else {
                return buildAssignment(statementAS);
            }
        }

        if (firstChildRoot.getTokenType().equals(TokenType.PRINT)) {
            return buildPrint(statementAS);
        }

        if (firstChildRoot.getTokenType().equals(TokenType.RETURN)) {
            return buildReturn(statementAS);
        }

        if (firstChildRoot.getTokenType().equals(TokenType.IF)) {
            return buildIfStatement(statementAS);
        }

        if (firstChildRoot.getTokenType().equals(TokenType.FOR)) {
            return buildForLoop(statementAS);
        }

        return null;
    }

    private AST buildPrint(AS printAS) {
        // Create a function call node representing print
        AST printTree = new AST(new ASTNode(Print));
        AST argsTree = new AST(new ASTNode(FunctionCallArguments));
        argsTree.addChild(buildExpression(printAS.getChild(2)));
        printTree.addChild(argsTree);

        return printTree;
    }

    private AST buildFunctionCall(AS callAS) {
        // Create a function call node
        AST callTree = new AST(new ASTNode(FunctionCall));

        callTree.addChild(new AST(new ASTNode(Identifier, callAS.getChild(0).getRoot().getValue())));

        AST argsTree = new AST(new ASTNode(FunctionCallArguments));

        callTree.addChild(argsTree);

        for (AS child : callAS.getChild(1).getChildren()) {
            TokenType tokenType = child.getRoot().getTokenType();
            if (!tokenType.equals(TokenType.LEFT_PAREN) && !tokenType.equals(TokenType.COMMA) && !tokenType.equals(TokenType.RIGHT_PAREN)) {
                argsTree.addChild(buildExpression(child));
            }
        }

        return callTree;
    }

    private AST buildIfStatement(AS ifStatementAS) {
        // Create if statement node
        AST ifTree = new AST(new ASTNode(If));

        // Extract condition
        AST conditionTree = new AST(new ASTNode(IfCondition));
        ifTree.addChild(conditionTree);
        conditionTree.addChild(buildExpression(ifStatementAS.getChild(1)));

        // Extract 'then' block
        AST thenBlockTree = new AST(new ASTNode(ThenStatements));
        ifTree.addChild(thenBlockTree);

        processStatements(thenBlockTree, ifStatementAS.getChild(3));

        // Extract 'else' block if it exists
        if (ifStatementAS.getChildren().getLast().getRoot().getName().equals("Else")) {
            AST elseBlockTree = new AST(new ASTNode(ElseStatements));
            ifTree.addChild(elseBlockTree);
            processStatements(elseBlockTree, ifStatementAS.getChildren().getLast().getChildren().getLast());
        }

        return ifTree;
    }

    private AST buildForLoop(AS forLoopAS) {
        // Create for loop node
        AST forLoopTree = new AST(new ASTNode(For));

        // Extract iterator variable
        String iteratorName = forLoopAS.getChild(1).getRoot().getValue();
        AST iteratorTree = new AST(new ASTNode(ForIterator));
        iteratorTree.addChild(new AST(new ASTNode(Identifier, iteratorName)));
        forLoopTree.addChild(iteratorTree);

        // Extract iterable expression
        AST iterableTree = new AST(new ASTNode(ForIterable));
        iterableTree.addChild(buildExpression(forLoopAS.getChild(3)));
        forLoopTree.addChild(iterableTree);

        // Extract body statements
        AST bodyTree = new AST(new ASTNode(Statements));
        forLoopTree.addChild(bodyTree);
        processStatements(bodyTree, forLoopAS.getChildren().getLast());

        return forLoopTree;
    }

    private AST buildReturn(AS returnAS) {
        AST returnTree = new AST(new ASTNode(Return));
        returnTree.addChild(buildExpression(returnAS));
        return returnTree;
    }

    private AST buildAssignment(AS assignmentAS) {
        // Create assignment node
        AST assignmentTree = new AST(new ASTNode(VariableAssignment));

        // Assignee
        AST assigneeAST;
        if (assignmentAS.getChild(1).getChild(0).getRoot().getTokenType().equals(TokenType.LEFT_BRACKET)) {
            // List access
            assigneeAST = buildListAccess(assignmentAS);
        } else {
            // Simple assignement
            assigneeAST = new AST(new ASTNode(Identifier, assignmentAS.getChild(0).getRoot().getValue()));
        }
        assignmentTree.addChild(assigneeAST);

        // Get and build value expression
        AS secondChild = assignmentAS.getChild(1);
        assignmentTree.addChild(buildExpression(secondChild.getChildren().getLast()));

        return assignmentTree;
    }

    private AST buildListAccess(AS listAS) {
        AST listAccessAST = new AST(new ASTNode(ListAccess));

        // Get list identifier
        listAccessAST.addChild(new AST(new ASTNode(Identifier, listAS.getChild(0).getRoot().getValue())));

        // Get and build index expression
        AS secondChild = listAS.getChild(1);
        AST listAccessIndexAST = new AST(new ASTNode(ListAccessIndex));
        listAccessIndexAST.addChild(buildExpression(secondChild.getChild(1)));
        listAccessAST.addChild(listAccessIndexAST);

        return listAccessAST;
    }

    private AST buildList(AS listAS) {
        // Create list node
        AST listTree = new AST(new ASTNode(ListCreation));

        Set<TokenType> tokenTypesToIgnore = Set.of(TokenType.EQUAL, TokenType.LEFT_BRACKET, TokenType.COMMA, TokenType.RIGHT_BRACKET);

        for (AS child : listAS.getChildren()) {
            TokenType tokenType = child.getRoot().getTokenType();

            if (!tokenTypesToIgnore.contains(tokenType)) {
                listTree.addChild(buildExpression(child));
            }
        }

        return listTree;
    }

    private AST buildConstant(AS constAS) {
        // Handle constants (integers, strings, etc.)
        for (AS child : constAS.getChildren()) {
            if (child.getRoot().getTokenType() == TokenType.INTEGER) {
                return new AST(new ASTNode(Integer, child.getRoot().getValue()));
            } else if (child.getRoot().getTokenType() == TokenType.STRING) {
                return new AST(new ASTNode(String, child.getRoot().getValue()));
            } else if (child.getRoot().getTokenType() == TokenType.TRUE) {
                return new AST(new ASTNode(True));
            } else if (child.getRoot().getTokenType() == TokenType.FALSE) {
                return new AST(new ASTNode(False));
            } else if (child.getRoot().getTokenType() == TokenType.NONE) {
                return new AST(new ASTNode(None));
            }
        }

        return new AST(new ASTNode(Identifier, "unresolved_constant"));
    }

    private ASTNodeType mapOperatorToNodeType(TokenType tokenType) {
        return switch (tokenType) {
            case PLUS -> Plus;
            case MINUS -> Minus;
            case STAR -> Multiply;
            case DOUBLE_SLASH -> Divide;
            case MOD -> Modulo;
            case GREATER -> GreaterThan;
            case LESS -> LessThan;
            case GREATER_EQUAL -> GreaterThanOrEqual;
            case LESS_EQUAL -> LessThanOrEqual;
            case BANG_EQUAL -> NotEquals;
            case EQUAL -> Equals;
            case AND -> And;
            case OR -> Or;
            default -> null;
        };
    }

    private AST buildExpression(AS exprAS) {
        // Refining
        if (!exprAS.getRoot().getName().equals("Expr")) {
            for (AS child : exprAS.getChildren()) {
                if (child.getRoot().getName().equals("Expr")) {
                    exprAS = child;
                }
            }
        }

        // Check if this is a constant
        if (exprAS.getChildren().size() == 1 && exprAS.getChild(0).getRoot().getName().equals("Const")) {
            return buildConstant(exprAS.getChild(0));
        }

        // Check if this is a single identifier
        if (exprAS.getChildren().size() == 1 && exprAS.getChild(0).getRoot().getTokenType().equals(TokenType.IDENTIFIER)) {
            return new AST(new ASTNode(Identifier, exprAS.getChild(0).getRoot().getValue()));
        }

        // Check if this is a list creation
        if (exprAS.getChildren().size() >= 2 &&
                exprAS.getChild(0).getRoot().getTokenType().equals(TokenType.LEFT_BRACKET)) {
            return buildList(exprAS);
        }


        // Check for unary operations
        if (exprAS.getChildren().size() >= 2) {
            // Handle negation
            if (exprAS.getChild(0).getRoot().getTokenType().equals(TokenType.MINUS)) {
                AST negationTree = new AST(new ASTNode(Minus));
                negationTree.addChild(buildExpression(exprAS.getChild(1)));
                return negationTree;
            }

            // Handle logical not
            if (exprAS.getChild(0).getRoot().getTokenType().equals(TokenType.NOT)) {
                AST notTree = new AST(new ASTNode(Not));
                notTree.addChild(buildExpression(exprAS.getChild(1)));
                return notTree;
            }
        }

        // Check for function calls
        if (exprAS.getChildren().size() >= 2 &&
                exprAS.getChild(0).getRoot().getTokenType() == TokenType.IDENTIFIER &&
                exprAS.getChild(1).getRoot().getName().equals("CallOrNot") &&
                !exprAS.getChild(1).getChildren().isEmpty() &&
                exprAS.getChild(1).getChild(0).getRoot().getTokenType() == TokenType.LEFT_PAREN) {

            return buildFunctionCall(exprAS);
        }

        // Check for list access
        if (exprAS.getChildren().size() >= 2 &&
                exprAS.getChild(0).getRoot().getTokenType() == TokenType.IDENTIFIER &&
                exprAS.getChild(1).getRoot().getName().equals("ListOrExpr") &&
                !exprAS.getChild(1).getChildren().isEmpty() &&
                exprAS.getChild(1).getChild(0).getRoot().getTokenType() == TokenType.LEFT_BRACKET) {

            return buildListAccess(exprAS);
        }

        // Check for binary operations


        // If we couldn't determine the expression type, return a placeholder
        return new AST(new ASTNode(Identifier, "unresolved_expression"));
    }

    private void processStatements(AST parentTree, AS statementsAS) {
        String nodeName = statementsAS.getRoot().getName();

        switch (nodeName) {
            case "RETURN" -> {
                AST returnTree = buildReturn(statementsAS);
                parentTree.addChild(returnTree);
            }
            case "FunOneliner", "Statement" -> {
                AST statementTree = buildStatement(statementsAS);
                if (statementTree != null) {
                    parentTree.addChild(statementTree);
                }
            }
            case "FunStatement", "FunSuite", "MoreStatement" -> {
                // Process all statements in a block
                for (AS child : statementsAS.getChildren()) {
                    processStatements(parentTree, child);
                }
            }
        }
    }

    private void addFunctionDeclaration(AST functionDeclarationTree) {
        ast.getChildren().getFirst().addChild(functionDeclarationTree);
    }

    private void addStatement(AST statementTree) {
        ast.getChildren().get(1).addChild(statementTree);
    }
}
