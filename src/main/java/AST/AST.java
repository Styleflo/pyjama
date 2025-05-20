package AST;

import java.util.ArrayList;

import static AST.ASTNodeType.*;

public class AST {
    private ASTNode root;
    private ArrayList<AST> children;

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

    public void prune() {
        // Post-processing
        // Remplacement des multiplications par -1 par des noeuds Minus
        if (root.getType() == Multiply
                && getChildren().size() == 2) {
            AST lhs = getChildren().getFirst();
            AST rhs = getChildren().getLast();

            if (lhs.getRoot().getType() == Minus
                    && lhs.getChildren().size() == 1
                    && lhs.getChildren().getFirst().getRoot().getType() == Integer
                    && lhs.getChildren().getFirst().getRoot().getValue().equals("1")) {
                if (rhs.getChildren().isEmpty()) {
                    root = new ASTNode(Minus);
                    children = new ArrayList<>();
                    children.add(rhs);
                }
            }

            if (rhs.getRoot().getType() == Minus
                    && rhs.getChildren().size() == 1
                    && rhs.getChildren().getFirst().getRoot().getType() == Integer
                    && rhs.getChildren().getFirst().getRoot().getValue().equals("1")) {
                if (lhs.getChildren().isEmpty()) {
                    root = new ASTNode(Minus);
                    children = new ArrayList<>();
                    children.add(lhs);
                }
            }
        }

        // Remplacement des appels à len et range par des noeuds spéciaux
        if (root.getType() == FunctionCall
                && getChildren().getFirst().getRoot().getType() == Identifier
                && getChildren().getFirst().getRoot().getValue().equals("len")) {
            AST argAST = getChildren().getLast();
            root = new ASTNode(Len);
            children = new ArrayList<>();
            children.add(argAST);
        } else if (root.getType() == FunctionCall
                && getChildren().getFirst().getRoot().getType() == Identifier
                && getChildren().getFirst().getRoot().getValue().equals("range")) {
            AST argAST = getChildren().getLast();
            root = new ASTNode(Range);
            children = new ArrayList<>();
            children.add(argAST);
        }

        // todo: remplacement des sommes avec un moins unaire par une soustraction

        pruneChildren();
    }

    private void pruneChildren() {
        for (AST child : getChildren()) {
            child.prune();
        }
    }
}
