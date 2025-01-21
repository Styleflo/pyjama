package AS;

import java.util.ArrayList;
import java.util.Iterator;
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

    private ArrayList<AS> getAllChildren() {
        if (children.isEmpty()) {
            return new ArrayList<>();
        } else {
            ArrayList<AS> allChildren = new ArrayList<>();
            for (AS child : children) {
                allChildren.add(child);
                allChildren.addAll(child.getAllChildren());
            }
            return allChildren;
        }
    }

    public void elagate() {
        if (children.isEmpty()) {
            return;
        }

        // Suppression des sous-arbres avec des feuilles non-terminales
        getChildren().removeIf(child -> child.getAllChildren().stream().allMatch(c -> c.getRoot().isNonTerminal()));

        // Suppression des relations unaires
        for (int i = 0; i < getChildren().size(); i++) {
            AS child = getChildren().get(i);

            if (child.getChildren().isEmpty()) {
                continue;
            }

            while (child.getChildren().size() == 1) {
                child = child.getChildren().getFirst();
            }

            children.set(i, child);
            child.elagate();
        }
    }
}
