package AS;

import java.util.ArrayList;

public class AS {
    private ASNode root;
    private ArrayList<AS> children;

    public AS(ASNode root, ArrayList<AS> children) {
        this.root = root;
        this.children = children != null ? children : new ArrayList<>();
    }

    public AS(ASNode root) {
        this(root, null);
    }

    public ASNode getRoot() {
        return root;
    }


    public ArrayList<AS> getChildren() {
        return children;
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

    public AS getChild(int n) {
        return getChildren().get(n);
    }

    public void prune() {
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
//            AS child = getChildren().get(i);
//
//            if (child.getChildren().isEmpty()) {
//                continue;
//            }
//
//            while (child.getChildren().size() == 1) {
//                child = child.getChildren().getFirst();
//            }
//
//            children.set(i, child);

            handleAssociativity(i);
            removeRedondance(i);
            nb_enfants = getChildren().size();
        }
    }

    private void removeRedondance(int index) {
        if (index < 0 || index >= getChildren().size()) {
            return;
        }

        AS child = getChildren().get(index);

        if (child.getRoot().getName().equals("MoreFunOrStatement")
                || child.getRoot().getName().equals("MoreIdents")
                || child.getRoot().getName().equals("MoreExpr")
                || child.getRoot().getName().equals("Expr")
                || child.getRoot().getName().equals("MultExpr")
                || child.getRoot().getName().equals("Suite")
                //|| child.getRoot().getName().equals("MoreExpr") //useless
                //|| child.getRoot().getName().equals("MoreStatement")//undefined
                || child.getRoot().getName().equals("Oneliner")

                || child.getRoot().getName().equals("FunMoreStatement")) {

            for (AS grandchild : child.children) {
                addChild(grandchild);
            }

            removeChild(child);
        }
    }

    private void handleAssociativity(int index) {
        AS child = getChildren().get(index);

        if (child.getRoot().getName().equals(getRoot().getName())
                && (child.getRoot().getName().equals("Sum") || child.getRoot().getName().equals("Prod"))) {
            for (AS grandchild : child.children) {
                addChild(grandchild);
            }

            removeChild(child);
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

        if (root.getValue().equals("FunOneliner")) {
            if (getChildren().stream().anyMatch(child -> child.getRoot().tokenType.equals(TokenType.RETURN))) {
                getChildren().removeIf(child -> child.getRoot().tokenType.equals(TokenType.RETURN));
                root.setValue("RETURN");
                root.tokenType = TokenType.RETURN;
                root.nodeType = ASNodeType.TOKEN;
            }
        }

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

    private void insertStatement(AS moreStatementTree, AS statement) {
        if (moreStatementTree.getChildren().size() == 1) {
            // No more MoreStatmement
            moreStatementTree.addChild(statement);
        } else {
            // Second child is MoreStatement
            AS newMoreStatementChild = new AS(new ASNode("MoreStatement"));
            newMoreStatementChild.addChild(statement);
            newMoreStatementChild.addChild(moreStatementTree.getChild(1));
            moreStatementTree.getChildren().removeLast();
            moreStatementTree.getChildren().add(newMoreStatementChild);
        }
    }

    public void fixIfAndForSubtrees() {
        fixIfAndForSubtrees(this);
    }

    private void fixIfAndForSubtrees(AS subtree) {
        for (AS child : subtree.getChildren()) {
            fixIfAndForSubtrees(child);
        }

        if (!subtree.getRoot().getName().equals("MoreStatement")) {
            return;
        }

        AS firstChild = subtree.getChild(0);

        if (firstChild.getRoot().getName().equals("Statement")) {
            AS firstChild2 = firstChild.getChild(0);
            if (firstChild2.getRoot().getTokenType().equals(TokenType.IF)
                    || firstChild2.getRoot().getTokenType().equals(TokenType.FOR)) {
                for (AS child : firstChild.getChildren()) {
                    if (child.getRoot().getName().equals("StatementOrNot")) {
                        AS nextStatement = child.getChild(0);
                        insertStatement(subtree, nextStatement);
                    }
                }

                firstChild.getChildren().removeIf(c -> c.getRoot().getName().equals("StatementOrNot"));
            }
        }
    }
}
