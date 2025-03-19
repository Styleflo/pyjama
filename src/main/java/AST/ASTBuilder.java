package AST;

import AS.AS;
import AS.TokenType;

import java.util.ArrayList;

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
                        child.getRoot().getName().equals("FunStatement")) {
                    processStatements(bodyTree, child);
                    break;
                }
            }
        }

        return functionTree;
    }

    private AST buildStatement(AS statementAS) {
        // Create appropriate AST node based on statement type
        for (AS child : statementAS.getChildren()) {
            String childName = child.getRoot().getName();
            TokenType tokenType = child.getRoot().getTokenType();

            // Handle different statement types
            if (childName.equals("if")) {
                return buildIfStatement(statementAS);
            } else if (childName.equals("for")) {
                return buildForLoop(statementAS);
            } else if (tokenType == TokenType.RETURN) {
                return buildReturn(statementAS);
            } else if (tokenType == TokenType.PRINT) {
                return buildPrint(statementAS);
            } else if (childName.equals("CallOrDefOrList") && child.getChildren().size() > 0) {
                // This could be a function call or list access on the left side of an assignment
                if (statementAS.getChildren().stream().anyMatch(c -> c.getRoot().tokenType == TokenType.EQUAL)) {
                    return buildAssignment(statementAS);
                } else {
                    return buildFunctionCall(child);
                }
            } else if (childName.equals("IDENTIFIER")) {
                // Check if this is a variable assignment
                if (statementAS.getChildren().stream().anyMatch(c -> c.getRoot().tokenType == TokenType.EQUAL)) {
                    return buildAssignment(statementAS);
                }
            }
        }

        return null;
    }

    private AST buildIfStatement(AS ifStatementAS) {
        // Create if statement node
        AST ifTree = new AST(new ASTNode(If));

        // Extract condition
        AST conditionTree = new AST(new ASTNode(IfCondition));
        ifTree.addChild(conditionTree);

        // Extract 'then' block
        AST thenBlockTree = new AST(new ASTNode(Statements));
        ifTree.addChild(thenBlockTree);

        // Check for 'else' block
        boolean hasElseBlock = false;

        for (AS child : ifStatementAS.getChildren()) {
            if (child.getRoot().getName().equals("ListOrExpr") ||
                    child.getRoot().getName().equals("Binop")) {
                // This is the condition part
                AST expressionTree = buildExpression(child);
                if (expressionTree != null) {
                    conditionTree.addChild(expressionTree);
                }
            } else if (child.getRoot().getName().equals("MoreStatement") && !hasElseBlock) {
                // This is the 'then' block
                processStatements(thenBlockTree, child);
            } else if (child.getRoot().getName().equals("Else")) {
                hasElseBlock = true;
                // Create 'else' block
                AST elseBlockTree = new AST(new ASTNode(Else));
                ifTree.addChild(elseBlockTree);

                // Find 'else' body
                for (AS elseChild : child.getChildren()) {
                    if (elseChild.getRoot().getName().equals("MoreStatement")) {
                        AST elseStatementsTree = new AST(new ASTNode(Statements));
                        elseBlockTree.addChild(elseStatementsTree);
                        processStatements(elseStatementsTree, elseChild);
                    }
                }
            }
        }

        return ifTree;
    }

    private AST buildForLoop(AS forLoopAS) {
        // Create for loop node
        AST forLoopTree = new AST(new ASTNode(For));

        // Extract iterator variable (usually 'i' in your example)
        String iteratorName = null;
        // Extract iterable expression (usually 'range(5)' in your example)
        AS iterableAS = null;
        // Extract body statements
        AS bodyAS = null;

        for (AS child : forLoopAS.getChildren()) {
            if (child.getRoot().getTokenType() == TokenType.IDENTIFIER && iteratorName == null) {
                iteratorName = child.getRoot().getValue();
            } else if (child.getRoot().getName().equals("CallOrDefOrList") && iterableAS == null) {
                iterableAS = child;
            } else if (child.getRoot().getName().equals("MoreStatement") && bodyAS == null) {
                bodyAS = child;
            }
        }

        // Add iterator variable node
        if (iteratorName != null) {
            AST iteratorTree = new AST(new ASTNode(ForIterator));
            iteratorTree.addChild(new AST(new ASTNode(Identifier, iteratorName)));
            forLoopTree.addChild(iteratorTree);
        }

        // Add iterable expression node
        if (iterableAS != null) {
            AST iterableTree = new AST(new ASTNode(ForIterable));
            AST functionCallTree = buildExpression(iterableAS);
            if (functionCallTree != null) {
                iterableTree.addChild(functionCallTree);
            }
            forLoopTree.addChild(iterableTree);
        }

        // Add body statements
        AST bodyTree = new AST(new ASTNode(Statements));
        forLoopTree.addChild(bodyTree);

        if (bodyAS != null) {
            processStatements(bodyTree, bodyAS);
        }

        return forLoopTree;
    }

    private AST buildReturn(AS returnAS) {
        // Create return node
        AST returnTree = new AST(new ASTNode(Return));

        // Find expression to return
        for (AS child : returnAS.getChildren()) {
            if (child.getRoot().getName().equals("MathOrNot")) {
                AST exprTree = buildExpression(child);
                if (exprTree != null) {
                    returnTree.addChild(exprTree);
                }
                break;
            } else if (child.getRoot().getName().equals("Const")) {
                AST constTree = buildConstant(child);
                if (constTree != null) {
                    returnTree.addChild(constTree);
                }
                break;
            } else if (child.getRoot().getName().equals("ListOrExpr")) {
                AST exprTree = buildExpression(child);
                if (exprTree != null) {
                    returnTree.addChild(exprTree);
                }
                break;
            }
        }

        return returnTree;
    }

    private AST buildPrint(AS printAS) {
        // Create a function call node representing print
        AST printTree = new AST(new ASTNode(FunctionCall, "print"));
        AST argsTree = new AST(new ASTNode(FunctionCallArguments));
        printTree.addChild(argsTree);

        // Process arguments
        for (AS child : printAS.getChildren()) {
            if (child.getRoot().getName().equals("CallOrDefOrList") ||
                    child.getRoot().getName().equals("ListOrExpr")) {
                AST argTree = buildExpression(child);
                if (argTree != null) {
                    argsTree.addChild(argTree);
                }
                break;
            }
        }

        return printTree;
    }

    private AST buildAssignment(AS assignmentAS) {
        // Create assignment node
        AST assignmentTree = new AST(new ASTNode(VariableAssignment));

        // Find left side (target) and right side (value)
        AST targetTree = null;
        AST valueTree = null;
        boolean foundEquals = false;

        for (AS child : assignmentAS.getChildren()) {
            if (child.getRoot().tokenType == TokenType.EQUAL) {
                foundEquals = true;
                continue;
            }

            if (!foundEquals) {
                // Left side (target) - could be variable or list access
                if (child.getRoot().tokenType == TokenType.IDENTIFIER) {
                    targetTree = new AST(new ASTNode(Identifier, child.getRoot().getValue()));
                } else if (child.getRoot().getName().equals("CallOrDefOrList")) {
                    // This could be list access
                    targetTree = buildListAccess(child);
                }
            } else {
                // Right side (value)
                valueTree = buildExpression(child);
            }
        }

        // Add target and value to assignment node
        if (targetTree != null) {
            assignmentTree.addChild(targetTree);
        }

        if (valueTree != null) {
            assignmentTree.addChild(valueTree);
        }

        return assignmentTree;
    }

    private AST buildListAccess(AS listAS) {
        // Check if this is list access (l[index])
        AST listAccessTree = null;
        String listName = null;
        AST indexTree = null;

        for (AS child : listAS.getChildren()) {
            if (child.getRoot().tokenType == TokenType.IDENTIFIER && listName == null) {
                listName = child.getRoot().getValue();
            } else if (child.getRoot().getName().equals("Const")) {
                indexTree = buildConstant(child);
            } else if (child.getRoot().getName().equals("ListOrExpr")) {
                indexTree = buildExpression(child);
            }
        }

        if (listName != null) {
            listAccessTree = new AST(new ASTNode(ListAccess));
            listAccessTree.addChild(new AST(new ASTNode(Identifier, listName)));

            if (indexTree != null) {
                listAccessTree.addChild(indexTree);
            }
        }

        return listAccessTree;
    }

    private AST buildList(AS listAS) {
        // Create list node
        AST listTree = new AST(new ASTNode(List));

        // Add list elements
        for (AS child : listAS.getChildren()) {
            if (child.getRoot().getName().equals("Const") ||
                    child.getRoot().getName().equals("ListOrExpr") ||
                    child.getRoot().getName().equals("CallOrDefOrList")) {
                AST elementTree = buildExpression(child);
                if (elementTree != null) {
                    listTree.addChild(elementTree);
                }
            }
        }

        return listTree;
    }

    private AST buildFunctionCall(AS callAS) {
        // Check if it's a function call
        String functionName = null;
        ArrayList<AS> args = new ArrayList<>();

        for (AS child : callAS.getChildren()) {
            if (child.getRoot().getTokenType() == TokenType.IDENTIFIER && functionName == null) {
                functionName = child.getRoot().getValue();
            } else if (functionName != null) {
                // Add to arguments
                args.add(child);
            }
        }

        if (functionName != null) {
            // Check if this is a list access rather than a function call
            if (args.size() == 1 && args.get(0).getRoot().getName().equals("Const")) {
                return buildListAccess(callAS);
            }

            AST functionCallTree = new AST(new ASTNode(FunctionCall, functionName));
            AST argsTree = new AST(new ASTNode(FunctionCallArguments));
            functionCallTree.addChild(argsTree);

            // Process arguments
            for (AS arg : args) {
                if (arg.getRoot().getTokenType() == TokenType.IDENTIFIER) {
                    argsTree.addChild(new AST(new ASTNode(Identifier, arg.getRoot().getValue())));
                } else if (arg.getRoot().getName().equals("Const")) {
                    AST constTree = buildConstant(arg);
                    if (constTree != null) {
                        argsTree.addChild(constTree);
                    }
                } else if (arg.getRoot().getName().equals("ListOrExpr")) {
                    AST exprTree = buildExpression(arg);
                    if (exprTree != null) {
                        argsTree.addChild(exprTree);
                    }
                }
            }

            return functionCallTree;
        }

        return null;
    }

    private AST buildExpression(AS exprAS) {
        String nodeName = exprAS.getRoot().getName();

        // Handle binary operations
        if (nodeName.equals("Binop")) {
            // Find operator type
            TokenType operatorType = null;
            for (AS child : exprAS.getChildren()) {
                if (child.getRoot().tokenType == TokenType.EQUAL_EQUAL) {
                    operatorType = TokenType.EQUAL_EQUAL;
                    break;
                } else if (child.getRoot().tokenType == TokenType.LESS_EQUAL) {
                    operatorType = TokenType.LESS_EQUAL;
                    break;
                } else if (child.getRoot().tokenType == TokenType.GREATER_EQUAL) {
                    operatorType = TokenType.GREATER_EQUAL;
                    break;
                } else if (child.getRoot().tokenType == TokenType.LESS) {
                    operatorType = TokenType.LESS;
                    break;
                } else if (child.getRoot().tokenType == TokenType.GREATER) {
                    operatorType = TokenType.GREATER;
                    break;
                } else if (child.getRoot().tokenType == TokenType.BANG_EQUAL) {
                    operatorType = TokenType.BANG_EQUAL;
                    break;
                }
            }

            if (operatorType != null) {
                ASTNodeType astNodeType = null;

                switch (operatorType) {
                    case EQUAL_EQUAL:
                        astNodeType = Equals;
                        break;
                    case LESS:
                        astNodeType = LessThan;
                        break;
                    case GREATER:
                        astNodeType = GreaterThan;
                        break;
                    case LESS_EQUAL:
                        astNodeType = LessThanOrEqual;
                        break;
                    case GREATER_EQUAL:
                        astNodeType = GreaterThanOrEqual;
                        break;
                    case BANG_EQUAL:
                        astNodeType = NotEquals;
                        break;
                }

                if (astNodeType != null) {
                    return buildBinaryOperation(exprAS, astNodeType);
                }
            }
        } else if (nodeName.equals("Sum")) {
            return buildBinaryOperation(exprAS, Plus);
        } else if (nodeName.equals("Prod")) {
            return buildBinaryOperation(exprAS, Multiply);
        } else if (nodeName.equals("MathExpr")) {
            if (!exprAS.getChildren().isEmpty()) {
                return buildExpression(exprAS.getChildren().getFirst());
            }
        } else if (nodeName.equals("Const")) {
            return buildConstant(exprAS);
        } else if (nodeName.equals("ListOrExpr")) {
            if (!exprAS.getChildren().isEmpty()) {
                return buildExpression(exprAS.getChildren().getFirst());
            }
        } else if (nodeName.equals("CallOrDefOrList")) {
            // This could be list access, function call, or list definition
            if (exprAS.getChildren().size() >= 2) {
                // Check first child
                AS firstChild = exprAS.getChildren().getFirst();
                if (firstChild.getRoot().tokenType == TokenType.IDENTIFIER) {
                    // Could be function call or list access
                    return buildFunctionCall(exprAS);
                } else if (firstChild.getRoot().tokenType == TokenType.LEFT_BRACKET) {
                    // List definition
                    return buildList(exprAS);
                }
            }
        } else if (exprAS.getRoot().getTokenType() == TokenType.IDENTIFIER) {
            return new AST(new ASTNode(Identifier, exprAS.getRoot().getValue()));
        }

        return null;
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
                if (operandTree != null) {
                    operands.add(operandTree);
                }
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
                // Handle boolean constants if needed
            }
        }

        return null;
    }

    private void processStatements(AST parentTree, AS statementsAS) {
        // Process a block of statements
        if (statementsAS.getRoot().getName().equals("FunStatement")) {
            // Handle function body statements
            for (AS child : statementsAS.getChildren()) {
                if (child.getRoot().getTokenType() == TokenType.RETURN) {
                    AST returnTree = buildReturn(statementsAS);
                    parentTree.addChild(returnTree);
                    break;
                }
            }
        } else if (statementsAS.getRoot().getName().equals("MoreStatement")) {
            // Handle regular statements in blocks (like in for loops or if statements)
            for (AS child : statementsAS.getChildren()) {
                if (child.getRoot().getName().equals("Statement")) {
                    AST statementTree = buildStatement(child);
                    if (statementTree != null) {
                        parentTree.addChild(statementTree);
                    }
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
