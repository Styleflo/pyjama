package AST;

import java.util.ArrayList;

import static AST.ASTNodeType.*;

public class AST {
    private final ASTNode root;
    private final ArrayList<AST> children;

    public AST(ASTNode root) {
        this.root = root;
        this.children = new ArrayList<>();
    }

    public AST() {
        root = new ASTNode(Root);
        children = new ArrayList<>();
        addChild(new AST(new ASTNode(FunctionsDeclarations)));
        addChild(new AST(new ASTNode(Statements)));
    }

    public ASTNode getRoot() {
        return root;
    }

    public void addChild(AST child) {
        children.add(child);
    }

    public ArrayList<AST> getChildren() {
        return children;
    }
}
