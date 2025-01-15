package parser;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class TreeTest {
    @Test
    public void testTreeCreation() {
        Tree tree = new Tree("root");
        assertEquals("root", tree.getRoot());
        assertTrue(tree.getChildren().isEmpty());
    }

    @Test
    public void testAddChild() {
        Tree tree = new Tree("root");
        Tree child1 = new Tree("child1");
        Tree child2 = new Tree("child2");

        tree.addChild(child1);
        tree.addChild(child2);

        assertEquals(2, tree.getChildren().size());
        assertEquals("child1", tree.getChildren().get(0).getRoot());
        assertEquals("child2", tree.getChildren().get(1).getRoot());
    }

    @Test
    public void testSetRoot() {
        Tree tree = new Tree("root");
        tree.setRoot("newRoot");
        assertEquals("newRoot", tree.getRoot());
    }

    @Test
    public void testSetChildren() {
        Tree tree = new Tree("root");
        Tree child1 = new Tree("child1");
        Tree child2 = new Tree("child2");

        tree.setChildren(Arrays.asList(child1, child2));

        assertEquals(2, tree.getChildren().size());
        assertEquals("child1", tree.getChildren().get(0).getRoot());
        assertEquals("child2", tree.getChildren().get(1).getRoot());
    }
}
