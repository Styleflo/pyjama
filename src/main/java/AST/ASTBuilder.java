package AST;

import AS.AS;

import static AST.ASTNodeType.*;

public class ASTBuilder {
    private final AST ast;
    private final AS as;

    public ASTBuilder(AS as) {
        this.ast = new AST();
        this.as = as;
    }

    public void build() {
        buildAST(as);
    }

    private void buildAST(AS currentAS) {
        String rootName = currentAS.getRoot().getName();
        if (rootName.equals("MoreFunOrStatements")) {
            for (AS child : currentAS.getChildren()) {
                buildAST(child);
            }
        }

        if (rootName.equals("Fun")) {
            addFunctionDeclaration(getFunctionDeclarationTree(currentAS));
        }
    }

    private AST getFunctionDeclarationTree(AS functionDeclarationAS) {
        String functionName = functionDeclarationAS.getChildren().getFirst().getRoot().getValue();
        AST functionDeclarationTree = new AST(new ASTNode(FunctionDeclaration));
        functionDeclarationTree.addChild(new AST(new ASTNode(Identifier, functionName)));
        functionDeclarationTree.addChild(new AST(new ASTNode(FunctionsParamaters)));
        AST functionParameters = functionDeclarationTree.getChildren().get(1);

        AS temp = functionDeclarationAS;
        while (!temp.getChildren().isEmpty()) {
            String paramName = temp.getChildren().getFirst().getRoot().getName();
            AST paramAST = new AST(new ASTNode(Identifier, paramName));
            functionParameters.addChild(paramAST);
            temp = temp.getChildren().getLast();
        }

        functionDeclarationTree.addChild(new AST(new ASTNode(Statements)));
        AST functionStatements = functionDeclarationTree.getChildren().get(2);
        buildFunctionStatements(functionStatements, functionDeclarationAS.getChildren().getLast());

        return functionDeclarationTree;
    }

    private void buildFunctionStatements(AST functionStatements, AS functionStatementsAS) {
        AS temp = functionStatementsAS;
        while (!temp.getRoot().getName().equals("FunStatement")) { temp = temp.getChildren().getFirst(); }

        // todo
    }

    private void addFunctionDeclaration(AST functionDeclarationTree) {
        ast.getChildren().getFirst().addChild(functionDeclarationTree);
    }

    private void addStatement(AST statementTree) {
        ast.getChildren().get(1).addChild(statementTree);
    }
}
