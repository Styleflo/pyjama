package AS;

import java.util.ArrayList;
import java.util.List;

public class AS {
    private ASNode root;
    private List<AS> children;

    public AS(ASNode root, List<AS> children) {
        this.root = root;
        this.children = children != null ? children : new ArrayList<>();
    }

    public AS(ASNode root) {
        this(root, null);
    }

    public ASNode getRoot() {
        return root;
    }

    public void setRoot(ASNode root) {
        this.root = root;
    }

    public List<AS> getChildren() {
        return children;
    }

    public void setChildren(List<AS> children) {
        this.children = children;
    }

    public void addChild(AS child) {
        this.children.add(child);
    }

    public void removeChild(AS child) {
        this.children.remove(child);
    }

    private ArrayList<AS> getAllChildrenAndSelf() {
        ArrayList<AS> res = new ArrayList<>();
        res.add(this);

        if (children.isEmpty()) {
            return res;
        } else {
            for (AS child : children) {
                res.add(child);
                res.addAll(child.getAllChildrenAndSelf());
            }
            return res;
        }
    }

    private void prune() {
        if (children.isEmpty()) {
            return;
        }

        removeUnaryRelations();
        removeNonTerminalLeafSubtrees();
        removeDeadLeaves();
        pruneChildren();
    }

    private void removeNonTerminalLeafSubtrees() {
        getChildren().removeIf(child -> child.getAllChildrenAndSelf().stream().allMatch(c -> c.getRoot().isNonTerminal()));
    }

    private void removeUnaryRelations() {
        int nb_enfants = getChildren().size();
        for (int i = 0; i < nb_enfants; i++) {
            AS child = getChildren().get(i);

            if (child.getChildren().isEmpty()) {
                continue;
            }

            while (child.getChildren().size() == 1) {
                child = child.getChildren().getFirst();
            }

            children.set(i, child);

            handleAssociativity(i);
            removeRedondance(i);
            nb_enfants = getChildren().size();
        }
    }

    private void removeRedondance(int index) {
        AS child = getChildren().get(index);

        if ((child.getRoot().getName().equals("MoreFunOrStatement")
                || child.getRoot().getName().equals("MoreIdents")
                || child.getRoot().getName().equals("MoreExpr")
                || child.getRoot().getName().equals("Expr")
                || child.getRoot().getName().equals("MultExpr")
                //|| child.getRoot().getName().equals("Suite")
                //|| child.getRoot().getName().equals("MoreExpr") //useless
                //|| child.getRoot().getName().equals("MoreStatement")//undefined
                || child.getRoot().getName().equals("Oneliner")

                || child.getRoot().getName().equals("FunMoreStatement"))) {

            for (AS grandchild : child.children) {
                addChild(grandchild);
            }

            removeChild(child);
            child = getChildren().get(index);
            child.prune();
        }
    }

    private void handleAssociativity(int index) {
        AS child = getChildren().get(index);

        if ((child.getRoot().getName().equals(this.getRoot().getName())) && (child.getRoot().getName().equals("Sum") || child.getRoot().getName().equals("Prod"))) {
            for (AS grandchild : child.children) {
                addChild(grandchild);
            }

            removeChild(child);
            child = getChildren().get(index);
            child.prune();
        }
    }

    private void pruneChildren() {
        for (int i = 0; i < getChildren().size(); i++) {
            AS child = getChildren().get(i);
            child.prune();
        }
    }

    private void removeDeadLeaves() {
        if (root.getValue().equals("Fun")) {
            getChildren().removeIf(child -> child.getRoot().tokenType.equals(TokenType.DEF)
                    || child.getRoot().tokenType.equals(TokenType.RIGHT_PAREN)
                    || child.getRoot().tokenType.equals(TokenType.LEFT_PAREN)
                    || child.getRoot().tokenType.equals(TokenType.COLON));
        }

        if (root.getValue().equals("Idents")) {
            getChildren().removeIf(child -> child.getRoot().tokenType.equals(TokenType.COMMA));
        }


//        if (root.getValue().equals("FunOneliner")) {
//            if (getChildren().stream().anyMatch(child -> child.getRoot().tokenType.equals(TokenType.RETURN))) {
//                getChildren().removeIf(child -> child.getRoot().tokenType.equals(TokenType.RETURN));
//                root.setValue("RETURN");
//            }
//        }  // todo adapter pour relations unaires

        getChildren().removeIf(child -> child.getRoot().tokenType.equals(TokenType.EOF)
                || child.getRoot().tokenType.equals(TokenType.SEMICOLON)
                || child.getRoot().tokenType.equals(TokenType.COMMA)
                || child.getRoot().tokenType.equals(TokenType.LEFT_BRACKET)
                || child.getRoot().tokenType.equals(TokenType.RIGHT_BRACKET)
                || child.getRoot().tokenType.equals(TokenType.NEWLINE)
                || child.getRoot().tokenType.equals(TokenType.BEGIN)
                || child.getRoot().tokenType.equals(TokenType.END)
                || child.getRoot().tokenType.equals(TokenType.DEF));
    }

    private void renameNodes() {
        for (AS child : children) {
            if (child.getRoot().getName().equals("Idents")) {
            child.getRoot().setValue("PARAMS");
            }

            if (child.getRoot().getName().equals("Fun")) {
                child.getRoot().setValue("FUN");
            }

            child.renameNodes();
        }
    }

    public void toAbstractSyntaxTree() {
        prune();
        renameNodes();
    }
}
