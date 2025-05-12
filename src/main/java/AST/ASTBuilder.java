package AST;

import AS.AS;
import AS.ASNode;
import AS.TokenType;

import java.util.ArrayList;
import java.util.Set;

import static AST.ASTNodeType.*;

public class ASTBuilder {
    private final AST ast;
    private final AS as;

    public ASTBuilder(AS as) {
        this.ast = new AST();
        this.as = as;
    }

    public AST getAST() {
        return ast;
    }

    public ASTBuilder build() {
        buildAST(as);
        ast.prune();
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

    private AST buildStatement(AS statementAS, AST parentTree) {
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
            return buildReturn(statementAS.getChild(0));
        }

        if (firstChildRoot.getTokenType().equals(TokenType.IF)) {
            AST ifAST = buildIfStatement(statementAS);

            if (parentTree == null) {
                return ifAST;
            } else {
                parentTree.addChild(ifAST);
            }

            if (statementAS.getChildren().getLast().getRoot().getName().equals("FunStatementOrNot")) {
                processStatements(parentTree, statementAS.getChildren().getLast());
            }
        }

        if (firstChildRoot.getTokenType().equals(TokenType.FOR)) {
            AST forAST = buildForLoop(statementAS);

            if (parentTree == null) {
                return forAST;
            } else {
                parentTree.addChild(forAST);
            }

            if (statementAS.getChildren().getLast().getRoot().getName().equals("FunStatementOrNot")) {
                processStatements(parentTree, statementAS.getChildren().getLast());
            }
        }

        return null;
    }

    private AST buildStatement(AS statementAS) {
        return buildStatement(statementAS, null);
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
        String lastChildName = ifStatementAS.getChildren().getLast().getRoot().getName();
        if (lastChildName.equals("Else") || lastChildName.equals("FunElse")) {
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
        int colonNodeIndex = 0;
        while (forLoopAS.getChild(colonNodeIndex).getRoot().getTokenType() != TokenType.COLON) {
            colonNodeIndex++;
        }
        processStatements(bodyTree, forLoopAS.getChild(colonNodeIndex + 1));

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
            case EQUAL_EQUAL -> Equals;
            case AND -> And;
            case OR -> Or;
            default -> null;
        };
    }

    private AST buildExpression(AS exprASParam) {
        AS exprAS = exprASParam;
        // Refining: Ensure we are working with the actual "Expr" node if wrapped
        if (exprAS.getRoot() != null && !exprAS.getRoot().getName().equals("Expr") && exprAS.getChildren() != null) {
            boolean foundExpr = false;
            for (AS child : exprAS.getChildren()) {
                if (child.getRoot() != null && child.getRoot().getName().equals("Expr")) {
                    exprAS = child;
                    foundExpr = true;
                    break;
                }
            }
            if (!foundExpr && exprAS.getRoot() != null && exprAS.getRoot().getName().equals("MultExpr") && exprAS.getChildren() != null && !exprAS.getChildren().isEmpty()) {
                // Special case if MultExpr directly contains one Expr for list indexing or arguments
                exprAS = exprAS.getChild(0);
            } else if (!foundExpr && exprAS.getRoot() == null) {
                return new AST(new ASTNode(Identifier, "unresolved_expression_null_root"));
            } else if (!foundExpr && exprAS.getRoot().getName().equals("Return") && !exprAS.getChildren().isEmpty()) {
                // Handle expressions within return statements: RETURN Expr
                exprAS = exprAS.getChild(0); // Assuming the expression is the first child after "RETURN" token
                if (exprAS.getRoot() != null && !exprAS.getRoot().getName().equals("Expr")) {
                    // If the child is not Expr, maybe it's a Const, ident, etc. directly
                    // This path might need specific handling based on the "Return" CST structure
                    System.out.println("see todo 1");  // todo 1
                }
            }

        }


        if (exprAS == null || exprAS.getRoot() == null || exprAS.getChildren() == null || exprAS.getChildren().isEmpty()) {
            // Handle cases where exprAS might be empty or invalid after refinement,
            // e.g. for empty CallOrNot or other optional structures.
            // This might signify an epsilon production or an issue.
            // For now, returning a placeholder or handling as per your specific grammar needs.
            if (exprASParam.getRoot().getName().equals("CallOrNot") || exprASParam.getRoot().getName().equals("MathOrNot") || exprASParam.getRoot().getName().equals("ListOrExpr")) {
                // These can be empty by grammar, so not an error in itself if they lead to buildExpression
                return null; // Or a specific "empty" ASTNode if required
            }
            return new AST(new ASTNode(Identifier, "unresolved_empty_or_invalid_expr_node"));
        }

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

        // Ok donc j'ai galéré pour les opérateurs binaires, et j'ai tenté d'impliquer
        // un "copain", qui m'a pondu toute la suite, y a des redondances mais je préfère pas y toucher

        // 1. Handle Unary Operations (highest precedence after primary)
        //    Expr -> '-' Expr .
        //    Expr -> not Expr .
        AS firstTokenNode = exprAS.getChild(0);
        if (!exprAS.getChildren().isEmpty() && firstTokenNode.getRoot().getTokenType() != null) { // Check for null tokenType
            if (firstTokenNode.getRoot().getTokenType().equals(TokenType.MINUS) && exprAS.getChildren().size() >= 2 && exprAS.getChild(1).getRoot().getName().equals("Expr")) {
                AST negationTree = new AST(new ASTNode(Minus));
                negationTree.addChild(buildExpression(exprAS.getChild(1)));
                return negationTree;
            }
            if (firstTokenNode.getRoot().getTokenType().equals(TokenType.NOT) && exprAS.getChildren().size() >= 2 && exprAS.getChild(1).getRoot().getName().equals("Expr")) {
                AST notTree = new AST(new ASTNode(Not));
                notTree.addChild(buildExpression(exprAS.getChild(1)));
                return notTree;
            }
        }


        // 2. Build the "primary" part of the expression
        AST leftOperand;
        // The first child of Expr determines its base structure
        AS primaryPartStartNode = exprAS.getChild(0);
        int childrenConsumedByPrimary = 1; // Default: one child makes the primary (e.g. Const, ident)

        if (primaryPartStartNode.getRoot().getName().equals("Const")) {
            leftOperand = buildConstant(primaryPartStartNode);
        } else if (primaryPartStartNode.getRoot().getTokenType() == TokenType.IDENTIFIER) {
            AS callOrNotNode = null;
            // Check for CallOrNot: Expr -> ident CallOrNot ...
            if (exprAS.getChildren().size() > 1 && exprAS.getChild(1).getRoot().getName().equals("CallOrNot")) {
                callOrNotNode = exprAS.getChild(1);
                childrenConsumedByPrimary = 2; // ident + CallOrNot
            }

            if (callOrNotNode != null && !callOrNotNode.getChildren().isEmpty() &&
                    callOrNotNode.getChild(0).getRoot().getTokenType() == TokenType.LEFT_PAREN) {
                // It's a function call. Pass the original 'Expr' node (exprAS) if buildFunctionCall expects it.
                // Or, pass specific children if buildFunctionCall is designed for that.
                // For `ident ( args )`, CST is Expr(ident, CallOrNot(LPAREN, MultExpr, RPAREN))
                // Your current buildFunctionCall(AS callAS) takes 'callAS' which seems to be the Expr node.
                leftOperand = buildFunctionCall(exprAS);
            } else {
                leftOperand = new AST(new ASTNode(Identifier, primaryPartStartNode.getRoot().getValue()));
                if (callOrNotNode == null) childrenConsumedByPrimary = 1; // Only ident consumed
            }
        } else if (primaryPartStartNode.getRoot().getTokenType() == TokenType.LEFT_BRACKET) {
            // Expr -> '[' MultExpr ']' MathOrNot ListOrExpr (List Literal)
            leftOperand = buildList(exprAS); // buildList should handle consuming children up to ']'
            childrenConsumedByPrimary = 0; // Recalculate based on what buildList consumes
            for (AS child : exprAS.getChildren()) {
                childrenConsumedByPrimary++;
                if (child.getRoot().getTokenType() == TokenType.RIGHT_BRACKET) break;
            }
        } else if (primaryPartStartNode.getRoot().getTokenType() == TokenType.LEFT_PAREN) {
            // Expr -> '(' Expr ')' MathOrNot ListOrExpr
            if (exprAS.getChildren().size() > 1 && exprAS.getChild(1).getRoot().getName().equals("Expr")) {
                leftOperand = buildExpression(exprAS.getChild(1)); // The inner Expr
                childrenConsumedByPrimary = 3; // '(', Expr, ')'
            } else {
                return new AST(new ASTNode(Identifier, "unresolved_parenthesized_expr_malformed"));
            }
        } else {
            return new AST(new ASTNode(Identifier, "unresolved_primary_expression_type: " + primaryPartStartNode.getRoot().getName()));
        }

        // `leftOperand` is the AST for the primary part.
        // Identify MathOrNot and ListOrExpr nodes that follow the primary part.
        AS mathOrNotNode = null;
        AS listOrExprNode = null;

        // Example: Expr -> ident CallOrNot MathOrNot ListOrExpr
        // childrenConsumedByPrimary tells us where MathOrNot/ListOrExpr might start.
        int currentIndex = childrenConsumedByPrimary;
        if (exprAS.getChildren().size() > currentIndex) {
            AS nextNodeAfterPrimary = exprAS.getChild(currentIndex);
            if (nextNodeAfterPrimary.getRoot().getName().equals("MathOrNot")) {
                mathOrNotNode = nextNodeAfterPrimary;
                currentIndex++;
                if (exprAS.getChildren().size() > currentIndex) {
                    AS nodeAfterMathOrNot = exprAS.getChild(currentIndex);
                    if (nodeAfterMathOrNot.getRoot().getName().equals("ListOrExpr")) {
                        listOrExprNode = nodeAfterMathOrNot;
                    }
                }
            } else if (nextNodeAfterPrimary.getRoot().getName().equals("ListOrExpr")) {
                listOrExprNode = nextNodeAfterPrimary;
            }
        }

        // 3. Process arithmetic operations via MathOrNot
        AST currentAst = leftOperand;
        if (mathOrNotNode != null && !mathOrNotNode.getChildren().isEmpty()) {
            currentAst = parseArithmeticOps(currentAst, mathOrNotNode);
        }

        // 4. Process comparisons, logical operations, or list accesses via ListOrExpr
        if (listOrExprNode != null && !listOrExprNode.getChildren().isEmpty()) {
            if (mathOrNotNode != null && !mathOrNotNode.getChildren().isEmpty()) {
                assert currentAst != null;
                AST lhs = currentAst.getChildren().getLast();
                lhs = parseListOrExprChain(lhs, listOrExprNode);
                currentAst.getChildren().removeLast();
                currentAst.getChildren().add(lhs);
            } else {
                currentAst = parseListOrExprChain(currentAst, listOrExprNode);
            }
        }

        return currentAst;
    }

    private AS findChildByName(AS parentAsNode, String name) {
        if (parentAsNode == null || parentAsNode.getChildren() == null) {
            return null;
        }
        for (AS child : parentAsNode.getChildren()) {
            if (child.getRoot().getName().equals(name)) {
                return child;
            }
        }
        return null;
    }

    // Manages parsing of MathOrNot -> Prod Sum
    private AST parseArithmeticOps(AST leftOperand, AS mathOrNotNode) {
        AST currentAst = leftOperand;

        AS prodNode = findChildByName(mathOrNotNode, "Prod");
        if (prodNode != null && !prodNode.getChildren().isEmpty()) {
            currentAst = parseProductionChain(currentAst, prodNode);
        }

        AS sumNode = findChildByName(mathOrNotNode, "Sum");
        // The left operand for Sum is the result of productions (or the initial leftOperand if no prods)
        if (sumNode != null && !sumNode.getChildren().isEmpty()) {
            currentAst = parseSummationChain(currentAst, sumNode);
        }

        return currentAst;
    }

    // Prod -> '*' MathExpr Prod | '//' MathExpr Prod | '%' MathExpr Prod | .
    // Builds left-associative tree for productions
    private AST parseProductionChain(AST initialLeftOperand, AS prodNodeChain) {
        AST currentLHS = initialLeftOperand;
        AS currentProdNode = prodNodeChain;

        while (currentProdNode != null && !currentProdNode.getChildren().isEmpty()) {
            // Prod has operator, MathExpr, and then optionally the next Prod
            AS operatorNode = currentProdNode.getChild(0); // Should be '*', '//', or '%' token
            AS mathExprNode = currentProdNode.getChild(1); // The MathExpr operand

            TokenType operatorToken = operatorNode.getRoot().getTokenType();
            ASTNodeType nodeType = mapOperatorToNodeType(operatorToken);
            AST rhsAST = buildMathExpr(mathExprNode); // Build the right-hand side

            if (nodeType != null && rhsAST != null) {
                AST binaryOpTree = new AST(new ASTNode(nodeType));
                binaryOpTree.addChild(currentLHS);
                binaryOpTree.addChild(rhsAST);
                currentLHS = binaryOpTree;
            } else {
                // Error in production structure or unknown operator
                break;
            }

            // Check for chained Prod: Prod -> Op MathExpr Prod
            if (currentProdNode.getChildren().size() > 2 && currentProdNode.getChild(2).getRoot().getName().equals("Prod")) {
                currentProdNode = currentProdNode.getChild(2);
            } else {
                break; // End of production chain
            }
        }
        return currentLHS;
    }

    // Sum -> '+' ProdOrBetter Sum | '-' ProdOrBetter Sum | .
    // Builds left-associative tree for summations
    private AST parseSummationChain(AST initialLeftOperand, AS sumNodeChain) {
        AS currentSumNode = sumNodeChain;
        ArrayList<AST> astToChain = new ArrayList<>();
        astToChain.add(initialLeftOperand);
        ArrayList<ASTNodeType> nodeTypesToChain = new ArrayList<>();

        while (currentSumNode != null && !currentSumNode.getChildren().isEmpty()) {
            AS operatorNode = currentSumNode.getChild(0); // Should be '+' or '-' token
            AS prodOrBetterNode = currentSumNode.getChild(1); // The ProdOrBetter operand

            TokenType operatorToken = operatorNode.getRoot().getTokenType();
            ASTNodeType nodeType = mapOperatorToNodeType(operatorToken);
            AST rhsAST = buildProdOrBetter(prodOrBetterNode); // Build the right-hand side

            if (nodeType != null && rhsAST != null) {
                astToChain.add(rhsAST);
                nodeTypesToChain.add(nodeType);
            } else {
                // Error in summation structure or unknown operator
                break;
            }

            // Check for chained Sum: Sum -> Op ProdOrBetter Sum
            if (currentSumNode.getChildren().size() > 2 && currentSumNode.getChild(2).getRoot().getName().equals("Sum")) {
                currentSumNode = currentSumNode.getChild(2);
            } else {
                break; // End of summation chain
            }
        }

        AST summationAST = new AST(new ASTNode(nodeTypesToChain.getFirst()));
        summationAST.addChild(astToChain.getFirst());
        AST temp = summationAST;
        int i;

        for (i = 1; i < nodeTypesToChain.size(); i++) {
            temp.addChild(new AST(new ASTNode(nodeTypesToChain.get(i))));
            temp = temp.getChildren().get(1);
            temp.addChild(astToChain.get(i));
        }

        temp.addChild(astToChain.getLast());

        return summationAST;
    }

    // ListOrExpr -> '[' MultExpr ']' ListOrExpr . (list access, can chain or be followed by Binop)
    // ListOrExpr -> Binop Expr . (comparison/logical)
    // ListOrExpr -> . (empty)
    private AST parseListOrExprChain(AST initialLeftOperand, AS listOrExprNodeChain) {
        AST currentLHS = initialLeftOperand;
        AS currentListNode = listOrExprNodeChain;

        // Loop to handle chained operations like list[idx1][idx2] or list[idx] < value
        while (currentListNode != null && !currentListNode.getChildren().isEmpty()) {
            AS firstChildOfList = currentListNode.getChild(0);

            if (firstChildOfList.getRoot().getTokenType() == TokenType.LEFT_BRACKET) {
                // List Access: ListOrExpr -> '[' MultExpr ']' ListOrExpr
                if (currentListNode.getChildren().size() < 3 ||
                        !(currentListNode.getChild(1).getRoot().getName().equals("MultExpr")
                                || currentListNode.getChild(1).getRoot().getName().equals("Expr")) ||
                        !currentListNode.getChild(2).getRoot().getTokenType().equals(TokenType.RIGHT_BRACKET)) {
                    // Malformed list access structure
                    break;
                }

                AS multExprNode = currentListNode.getChild(1); // Index expression(s)
                AST listAccessTree = new AST(new ASTNode(ListAccess));
                listAccessTree.addChild(currentLHS); // The AST of the list/identifier being accessed

                AST listAccessIndexNode = new AST(new ASTNode(ListAccessIndex));
                // MultExpr typically wraps one or more expressions for index/slice.
                // Assuming MultExpr -> Expr for a simple index for now.
                if (multExprNode.getChildren() != null && !multExprNode.getChildren().isEmpty()) {
                    listAccessIndexNode.addChild(buildExpression(multExprNode)); // buildExpression for MultExpr
                } else {
                    listAccessIndexNode.addChild(new AST(new ASTNode(Identifier, "unresolved_empty_index")));
                }
                listAccessTree.addChild(listAccessIndexNode);
                currentLHS = listAccessTree; // Update currentLHS to be the result of the access

                // Check for further chaining: ... ']' ListOrExpr
                if (currentListNode.getChildren().size() > 3 && currentListNode.getChild(3).getRoot().getName().equals("ListOrExpr")) {
                    currentListNode = currentListNode.getChild(3); // Continue with the next ListOrExpr part
                } else {
                    break; // End of chain
                }

            } else if (firstChildOfList.getRoot().getName().equals("Binop")) {
                // Binary Operation: ListOrExpr -> Binop Expr
                if (currentListNode.getChildren().size() < 2 || !currentListNode.getChild(1).getRoot().getName().equals("Expr")) {
                    // Malformed Binop Expr structure
                    break;
                }
                // The Binop node itself
                AS actualOperatorNode = firstChildOfList.getChild(0); // The token like '<', '==', 'and'
                AS rhsExprNode = currentListNode.getChild(1);   // The Expr on the right side

                TokenType operatorToken = actualOperatorNode.getRoot().getTokenType();
                ASTNodeType nodeType = mapOperatorToNodeType(operatorToken);
                AST rhsAST = buildExpression(rhsExprNode); // Build the AST for the right-hand side

                if (nodeType != null && rhsAST != null) {
                    AST binaryOpTree = new AST(new ASTNode(nodeType));
                    binaryOpTree.addChild(currentLHS); // currentLHS is the result of primary/math/prior list access
                    binaryOpTree.addChild(rhsAST);
                    currentLHS = binaryOpTree;
                } else {
                    // Error or unknown operator
                    break;
                }
                // A Binop Expr should be the end of this specific ListOrExpr rule expansion.
                // The grammar is not ListOrExpr -> Binop Expr ListOrExpr
                break;
            } else {
                // Empty ListOrExpr or unrecognized structure
                break;
            }
        }
        return currentLHS;
    }

    // MathExpr -> '(' Expr ')' | ident | Const
    private AST buildMathExpr(AS mathExprNode) {
        if (mathExprNode == null || mathExprNode.getChildren().isEmpty())
            return new AST(new ASTNode(Identifier, "unresolved_empty_math_expr"));

        AS child = mathExprNode.getChild(0); // First significant part of MathExpr
        if (child.getRoot().getTokenType() == TokenType.LEFT_PAREN) {
            // MathExpr -> ( Expr )
            if (mathExprNode.getChildren().size() > 1 && mathExprNode.getChild(1).getRoot().getName().equals("Expr")) {
                return buildExpression(mathExprNode.getChild(1)); // Build the inner Expr
            } else {
                return new AST(new ASTNode(Identifier, "unresolved_malformed_parenthesized_math_expr"));
            }
        } else if (child.getRoot().getTokenType() == TokenType.IDENTIFIER) {
            return new AST(new ASTNode(Identifier, child.getRoot().getValue()));
        } else if (child.getRoot().getName().equals("Const")) {
            return buildConstant(child);
        }
        return new AST(new ASTNode(Identifier, "unresolved_math_expr_type: " + child.getRoot().getName()));
    }

    // ProdOrBetter -> MathExpr Prod .
    // This means a term that can be an operand for + or -, potentially with its own multiplications
    private AST buildProdOrBetter(AS prodOrBetterNode) {
        if (prodOrBetterNode == null || prodOrBetterNode.getChildren().isEmpty())
            return new AST(new ASTNode(Identifier, "unresolved_empty_prod_or_better"));

        AS mathExprNode = prodOrBetterNode.getChild(0); // MathExpr part
        AST baseRHS = buildMathExpr(mathExprNode); // Build the base of this term

        // Check if there's a trailing Prod: MathExpr Prod
        if (prodOrBetterNode.getChildren().size() > 1) {
            AS prodNode = prodOrBetterNode.getChild(1);
            if (prodNode.getRoot().getName().equals("Prod") && !prodNode.getChildren().isEmpty()) {
                // The term itself has productions, e.g., B * C as an operand for A + (B*C)
                return parseProductionChain(baseRHS, prodNode);
            }
        }
        return baseRHS; // Just the MathExpr
    }

    private void processStatements(AST parentTree, AS statementsAS) {
        String nodeName = statementsAS.getRoot().getName();

        switch (nodeName) {
            case "RETURN" -> {
                AST returnTree = buildReturn(statementsAS);
                parentTree.addChild(returnTree);
            }
            case "FunStatement" -> {
                if (statementsAS.getChildren().size() == 1 && statementsAS.getChild(0).getRoot().getName().equals("FunOneliner")) {
                    processStatements(parentTree, statementsAS.getChild(0));
                } else {
                    AST statementTree = buildStatement(statementsAS, parentTree);
                    if (statementTree != null) {
                        parentTree.addChild(statementTree);
                    }
                }
            }
            case "FunOneliner", "Statement" -> {
                AST statementTree = buildStatement(statementsAS, parentTree);
                if (statementTree != null) {
                    parentTree.addChild(statementTree);
                }
            }
            case "FunSuite", "MoreStatement", "FunStatementOrNot" -> {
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
