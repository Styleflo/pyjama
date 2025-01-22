package AS;

import parser.Tree;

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
    public void removeChild(AS child) { this.children.remove(child); }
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

    public void elagate() {
        if (children.isEmpty()) {
            return;
        }

        // Suppression des sous-arbres avec des feuilles non-terminales
        getChildren().removeIf(child -> child.getAllChildrenAndSelf().stream().allMatch(c -> c.getRoot().isNonTerminal()));

        // Suppression des relations unaires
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

            //Associativité
            child = getChildren().get(i);

            if ((child.getRoot().getName().equals(this.getRoot().getName())) && (child.getRoot().getName().equals("Sum") || child.getRoot().getName().equals("Prod"))) {
                for (AS grandchild : child.children) {
                    this.addChild(grandchild);
                }
                this.removeChild(child);
                child = getChildren().get(i);
                child.elagate();
            }


            nb_enfants = getChildren().size() ;
        }

        // Elagage des fils
        for (int i = 0; i < getChildren().size(); i++) {
            AS child = getChildren().get(i);
            child.elagate();
        }
    }
}
