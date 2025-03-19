package AST;

import java.util.ArrayList;

import static AST.ASTNodeType.*;

public class AST {
    private final ASTNode root;
    private final ArrayList<AST> children;
    private AST parent;

    public AST(ASTNode root) {
        this.root = root;
        this.children = new ArrayList<>();
    }

    public AST() {
        root = new ASTNode(Root);
        children = new ArrayList<>();
        addChild(new AST(new ASTNode(FunctionsDeclaration)));
        addChild(new AST(new ASTNode(Statements)));
    }

    public ASTNode getRoot() {
        return root;
    }

    public AST getParent() {
        return parent;
    }

    public void setParent(AST parent) {
        this.parent = parent;
    }

    public void addChild(AST child) {
        children.add(child);
        child.setParent(this);
    }

    public ArrayList<AST> getChildren() {
        return children;
    }
}
