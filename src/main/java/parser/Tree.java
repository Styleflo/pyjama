package parser;

import java.util.ArrayList;
import java.util.List;

public class Tree {
    private String root;
    private List<Tree> children;
    private Tree parent;
    public Tree(String root, List<Tree> children) {
        this.root = root;
        this.children = children != null ? children : new ArrayList<>();
        if (children != null) {
            for (Tree child : this.children) {
                child.setParent(this);
            }
        }
    }

    public Tree getParent() {
        return parent;
    }

    public void setParent(Tree parent) {
        this.parent = parent;
    }

    public Tree(String root) {
        this(root, null);
    }

    public String getRoot() {
        return root;
    }

    public void setRoot(String root) {
        this.root = root;
    }

    public List<Tree> getChildren() {
        return children;
    }

    public void setChildren(List<Tree> children) {
        this.children = children;
    }

    public void addChild(Tree child) {
        this.children.add(child);
    }

    public void removeChild(Tree child) {
        this.children.remove(child);
    }

    public void elagate() {
        if (children.isEmpty()) {
            return;
        }
        int nb_enfants = getChildren().size() ;
        for (int i = 0; i < nb_enfants; i++) {
            Tree child = getChildren().get(i);

            if (child.getChildren().isEmpty()) {
                continue;
            }

            while (child.getChildren().size() == 1) {
                child = child.getChildren().get(0);
            }
            children.set(i, child);

            child = getChildren().get(i);

            if (child.getRoot().equals(this.getRoot()) && (child.getRoot().equals("Sum") || child.getRoot().equals("Prod"))) {
                for (Tree grandchild : child.children) {
                    this.addChild(grandchild);
                }
                this.removeChild(child);
                child = getChildren().get(i);
            }

            nb_enfants = getChildren().size() ;
            child.elagate();
        }
    }

    public void print() {
        print("", true);
    }

    private void print(String prefix, boolean isTail) {
        System.out.println(prefix + (isTail ? "└── " : "├── ") + root);

        for (int i = 0; i < children.size() - 1; i++) {
            children.get(i).print(prefix + (isTail ? "    " : "│   "), false);
        }

        if (!children.isEmpty()) {
            children.get(children.size() - 1).print(prefix + (isTail ? "    " : "│   "), true);
        }
    }
}
