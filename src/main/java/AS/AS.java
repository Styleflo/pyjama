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

    public void elagate() {
        if (children.isEmpty()) {
            return;
        }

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

    public void print() {
        print("", true);
    }

    private void print(String prefix, boolean isTail) {
        System.out.println(prefix + (isTail ? "└── " : "├── ") + root);

        for (int i = 0; i < children.size() - 1; i++) {
            children.get(i).print(prefix + (isTail ? "    " : "│   "), false);
        }

        if (!children.isEmpty()) {
            children.getLast().print(prefix + (isTail ? "    " : "│   "), true);
        }
    }
}
