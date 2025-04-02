package AST;

import AS.AS;
import AS.ASNode;
import AS.TokenType;

import java.util.ArrayList;
import java.util.Set;

import static AST.ASTNodeType.*;
import static com.sun.source.tree.Tree.Kind.GREATER_THAN_EQUAL;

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

        AS expressionAS = new AS(new ASNode("Expression"));
        expressionAS.addChild(printAS.getChild(3));

        if (printAS.getChildren().size() > 4) {
            // Expr is math, list access or func call, add rest of the tree
            expressionAS.addChild(printAS.getChild(4));
        }

        argsTree.addChild(buildExpression(expressionAS));
        printTree.addChild(argsTree);

        return printTree;
    }

    private AST buildFunctionCall(AS callAS) {
        // Create a function call node
        AST callTree = new AST(new ASTNode(FunctionCall));

        callTree.addChild(new AST(new ASTNode(Identifier, callAS.getChild(0).getRoot().getValue())));

        AST argsTree = new AST(new ASTNode(FunctionCallArguments));

        callTree.addChild(argsTree);

        argsTree.getChildren().addAll(getFunctionsArgsTrees(callAS.getChild(1)));

        return callTree;
    }

    private ArrayList<AST> getFunctionsArgsTrees(AS argsAS) {
        if (argsAS.getChild(0).getRoot().getTokenType().equals(TokenType.LEFT_PAREN)) {
            argsAS.getChildren().removeFirst();
            argsAS.getChildren().removeFirst();
        }

        if (!argsAS.getChild(0).getRoot().getName().equals("MoreExpr")) {
            // Single argument
            ArrayList<AST> argsTrees = new ArrayList<>();
            argsTrees.add(buildExpression(argsAS));
            return argsTrees;
        } else {
            // Multiple arguments
            ArrayList<AST> argsTrees = new ArrayList<>();

            AS exprAS = new AS(new ASNode("Expression"));
            exprAS.addChild(argsAS.getChild(1));

            if (argsAS.getChildren().size() == 3) {
                // 3 children, argument is a "complex" expression
                exprAS.addChild(argsAS.getChild(2));
            }

            argsTrees.add(buildExpression(exprAS));
            argsTrees.addAll(getFunctionsArgsTrees(argsAS.getChild(0)));

            return argsTrees;
        }
    }

    private AST buildIfStatement(AS ifStatementAS) {
        // Create if statement node
        AST ifTree = new AST(new ASTNode(If));

        // Extract condition
        AST conditionTree = new AST(new ASTNode(IfCondition));
        ifTree.addChild(conditionTree);

        AS expressionAS = new AS(new ASNode("Expression"));
        int i;
        for (i = 1; i < ifStatementAS.getChildren().size() - 1; i++) {
            AS child = ifStatementAS.getChild(i);

            if (child.getRoot().getTokenType().equals(TokenType.COLON)) {
                i++;  // index of "then" AS
                break;
            }

            expressionAS.addChild(child);
        }
        conditionTree.addChild(buildExpression(expressionAS));

        // Extract 'then' block
        AST thenBlockTree = new AST(new ASTNode(ThenStatements));
        ifTree.addChild(thenBlockTree);

        processStatements(thenBlockTree, ifStatementAS.getChild(i));

        // Extract 'else' block if it exists
        if (i - 1 != ifStatementAS.getChildren().size()) {
            AST elseBlockTree = new AST(new ASTNode(ElseStatements));
            ifTree.addChild(elseBlockTree);
            processStatements(elseBlockTree, ifStatementAS.getChild(i + 1).getChildren().getLast());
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
        AS iterableAS = new AS(new ASNode("Expression"));
        for (int i = 4; i < forLoopAS.getChildren().size() - 2; i++) {
            iterableAS.addChild(forLoopAS.getChild(i));
        }
        iterableTree.addChild(buildExpression(iterableAS));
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
        AS valueExpressionAS = new AS(new ASNode("Expression"));
        boolean afterEqSign = false;
        for (int i = 0; i < secondChild.getChildren().size(); i++) {
            if (secondChild.getChild(i).getRoot().getTokenType().equals(TokenType.EQUAL)) {
                afterEqSign = true;
            }

            if (afterEqSign) {
                valueExpressionAS.addChild(secondChild.getChild(i));
            }
        }
        assignmentTree.addChild(buildExpression(valueExpressionAS));

        return assignmentTree;
    }

    private AST buildListAccess(AS listAS) {
        AST listAccessAST = new AST(new ASTNode(ListAccess));

        // Get list identifier
        listAccessAST.addChild(new AST(new ASTNode(Identifier, listAS.getChild(0).getRoot().getValue())));

        // Get and build index expression
        AS secondChild = listAS.getChild(1);
        AS indexExpressionAS = new AS(new ASNode("Expression"));
        for (int i = 1; i < secondChild.getChildren().size(); i++) {
            if (secondChild.getChild(i).getRoot().getTokenType().equals(TokenType.RIGHT_BRACKET)) {
                break;
            }

            indexExpressionAS.addChild(secondChild.getChild(i));
        }

        AST listAccessIndexAST = new AST(new ASTNode(ListAccessIndex));
        listAccessIndexAST.addChild(buildExpression(indexExpressionAS));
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

    private AST buildBinaryOperation(AS operationAS, ASTNodeType operationType) {
        AST operationTree = new AST(new ASTNode(operationType));

        // Find left and right operands
        AST leftOperand = null;
        AST rightOperand = null;

        ArrayList<AST> operands = new ArrayList<>();

        for (AS child : operationAS.getChildren()) {
            if (child.getRoot().getName().equals("Const") ||
                    child.getRoot().tokenType == TokenType.IDENTIFIER ||
                    child.getRoot().getName().equals("MathExpr") ||
                    child.getRoot().getName().equals("ListOrExpr") ||
                    child.getRoot().getName().equals("Sum") ||
                    child.getRoot().getName().equals("Prod") ||
                    child.getRoot().getName().equals("CallOrDefOrList")) {

                AST operandTree = buildExpression(child);
                operands.add(operandTree);
            }
        }

        if (operands.size() >= 2) {
            leftOperand = operands.get(0);
            rightOperand = operands.get(1);
        }

        if (leftOperand != null) {
            operationTree.addChild(leftOperand);
        }

        if (rightOperand != null) {
            operationTree.addChild(rightOperand);
        }

        return operationTree;
    }

    private AST buildConstant(AS constAS) {
        // Handle constants (integers, strings, etc.)
        for (AS child : constAS.getChildren()) {
            if (child.getRoot().getTokenType() == TokenType.INTEGER) {
                return new AST(new ASTNode(Integer, child.getRoot().getValue()));
            } else if (child.getRoot().getTokenType() == TokenType.STRING) {
                return new AST(new ASTNode(String, child.getRoot().getValue()));
            } else if (child.getRoot().getTokenType() == TokenType.TRUE ||
                    child.getRoot().getTokenType() == TokenType.FALSE) {
                return new AST(new ASTNode(Boolean, child.getRoot().getValue()));
            }
        }

        return new AST(new ASTNode(Identifier, "unresolved_constant"));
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

        // Check if this is a list creation
        if (exprAS.getChildren().size() >= 2 &&
                exprAS.getChild(0).getRoot().getTokenType().equals(TokenType.LEFT_BRACKET)) {
            return buildList(exprAS);
        }

        return new AST(new ASTNode(Identifier, "unresolved_expression"));

        // Check for unary operations
//        if (exprAS.getChildren().size() >= 2) {
//            // Handle negation
//            if (exprAS.getChild(0).getRoot().getTokenType() == TokenType.MINUS) {
//                AST negationTree = new AST(new ASTNode(Minus));
//                // Build expression from the rest of the tree
//                AS subExprAS = new AS(new ASNode("Expression"));
//                for (int i = 1; i < exprAS.getChildren().size(); i++) {
//                    subExprAS.addChild(exprAS.getChild(i));
//                }
//                negationTree.addChild(buildExpression(subExprAS));
//                return negationTree;
//            }
//
//            // Handle logical not
//            if (exprAS.getChild(0).getRoot().getTokenType() == TokenType.NOT) {
//                AST notTree = new AST(new ASTNode(Not));
//                // Build expression from the rest of the tree
//                AS subExprAS = new AS(new ASNode("Expression"));
//                for (int i = 1; i < exprAS.getChildren().size(); i++) {
//                    subExprAS.addChild(exprAS.getChild(i));
//                }
//                notTree.addChild(buildExpression(subExprAS));
//                return notTree;
//            }
//        }
//
//        // Check for function calls
//        if (exprAS.getChildren().size() >= 2 &&
//                exprAS.getChild(0).getRoot().getTokenType() == TokenType.IDENTIFIER &&
//                exprAS.getChild(1).getRoot().getName().equals("CallOrNot") &&
//                !exprAS.getChild(1).getChildren().isEmpty() &&
//                exprAS.getChild(1).getChild(0).getRoot().getTokenType() == TokenType.LEFT_PAREN) {
//
//            return buildFunctionCall(exprAS);
//        }
//
//        // Check for identifiers
//        if (!exprAS.getChildren().isEmpty() &&
//                exprAS.getChild(0).getRoot().getTokenType() == TokenType.IDENTIFIER) {
//            // Check if it's list access
//            if (exprAS.getChildren().size() >= 2 &&
//                    exprAS.getChild(1).getRoot().getName().equals("ListOrExpr") &&
//                    !exprAS.getChild(1).getChildren().isEmpty() &&
//                    exprAS.getChild(1).getChild(0).getRoot().getTokenType() == TokenType.LEFT_BRACKET) {
//
//                return buildListAccess(exprAS);
//            }
//
//            // Simple identifier
//            return new AST(new ASTNode(Identifier, exprAS.getChild(0).getRoot().getValue()));
//        }
//
//        // Check for binary operations
//        for (int i = 0; i < exprAS.getChildren().size(); i++) {
//            AS child = exprAS.getChild(i);
//
//            // If we find a ListOrExpr node, it might contain binary operations
//            if (child.getRoot().getName().equals("ListOrExpr") &&
//                    child.getChildren().size() >= 2 &&
//                    child.getChild(0).getRoot().getName().equals("Binop")) {
//
//                TokenType opType = child.getChild(0).getChild(0).getRoot().getTokenType();
//                ASTNodeType nodeType = mapOperatorToNodeType(opType);
//
//                AST operationTree = new AST(new ASTNode(nodeType));
//
//                // Left operand is everything before this node
//                AS leftExprAS = new AS(new ASNode("Expression"));
//                for (int j = 0; j < i; j++) {
//                    leftExprAS.addChild(exprAS.getChild(j));
//                }
//                operationTree.addChild(buildExpression(leftExprAS));
//
//                // Right operand is the expression after the operator
//                operationTree.addChild(buildExpression(child.getChild(1)));
//
//                return operationTree;
//            }
//
//            // Check for math operations
//            if (child.getRoot().getName().equals("MathOrNot") &&
//                    !child.getChildren().isEmpty()) {
//                // Arithmetic operations are in child nodes
//                for (AS mathChild : child.getChildren()) {
//                    if (mathChild.getRoot().getName().equals("Sum") ||
//                            mathChild.getRoot().getName().equals("Prod")) {
//                        // We found math operations - get the left operand
//                        AS leftExprAS = new AS(new ASNode("Expression"));
//                        for (int j = 0; j < i; j++) {
//                            leftExprAS.addChild(exprAS.getChild(j));
//                        }
//
//                        return buildArithmeticExpression(leftExprAS, mathChild);
//                    }
//                }
//            }
//        }
//
//        // If there are no operations, but there's a parenthesized expression
//        for (AS child : exprAS.getChildren()) {
//            if (child.getRoot().getName().equals("MathExpr") ||
//                    (child.getChildren().size() >= 3 &&
//                            child.getChild(0).getRoot().getTokenType() == TokenType.LEFT_PAREN)) {
//
//                // Extract the expression inside parentheses
//                AS innerExprAS = new AS(new ASNode("Expression"));
//
//                // Skip the first parenthesis
//                for (int i = 1; i < child.getChildren().size() - 1; i++) {
//                    innerExprAS.addChild(child.getChild(i));
//                }
//
//                return buildExpression(innerExprAS);
//            }
//        }
//
//        // Fallback for simple expressions that might have been missed
//        if (exprAS.getChildren().size() == 1) {
//            return buildExpression(exprAS.getChild(0));
//        }
//
//        // If we couldn't determine the expression type, return a placeholder
//        return new AST(new ASTNode(Identifier, "unresolved_expression"));
    }

    // Helper method to map token types to AST node types for binary operations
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

    // Helper method to build arithmetic expressions like addition, subtraction, etc.
    private AST buildArithmeticExpression(AS leftOperandAS, AS operationAS) {
        if (operationAS.getChildren().isEmpty()) {
            return buildExpression(leftOperandAS);
        }

        AS firstChild = operationAS.getChild(0);
        TokenType opType = firstChild.getRoot().getTokenType();

        if (opType == null || opType == TokenType.NEWLINE) {
            return buildExpression(leftOperandAS);
        }

        ASTNodeType nodeType = switch (opType) {
            case PLUS -> Plus;
            case MINUS -> Minus;
            case STAR -> Multiply;
            case DOUBLE_SLASH -> Divide;
            case MOD -> Modulo;
            default -> null;
        };

        if (nodeType == null) {
            return buildExpression(leftOperandAS);
        }

        AST operationTree = new AST(new ASTNode(nodeType));

        // Add left operand
        operationTree.addChild(buildExpression(leftOperandAS));

        // Add right operand - the ProdOrBetter or MathExpr node
        AS rightOperandAS = new AS(new ASNode("Expression"));
        rightOperandAS.addChild(operationAS.getChild(1));
        operationTree.addChild(buildExpression(rightOperandAS));

        // Check if there are more operations in the chain
        if (operationAS.getChildren().size() > 2) {
            // Create a new operation tree for the rest of the chain
            AS remainingOpsAS = new AS(new ASNode(operationAS.getRoot().getName()));
            for (int i = 2; i < operationAS.getChildren().size(); i++) {
                remainingOpsAS.addChild(operationAS.getChild(i));
            }

            // Recursively build the right side of the operation tree
            return buildArithmeticExpression(rightOperandAS, remainingOpsAS);
        }

        return operationTree;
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
