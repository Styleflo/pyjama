package parser;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;


public class TreeVisualizer extends Application {
    private static Tree tree;

    @Override
    public void start(Stage primaryStage) {
        Parameters params = getParameters();
        String method = params.getNamed().get("method");

        if ("graph".equals(method)) {
            Pane pane = new Pane();
            Canvas canvas = new Canvas(800, 600);
            pane.getChildren().add(canvas);
            GraphicsContext gc = canvas.getGraphicsContext2D();
            drawGraph(gc, tree, 400, 50, 200, 50);
            Scene scene = new Scene(pane, 800, 600);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Tree Visualizer - as graph");
            primaryStage.show();
        }

        if ("tree".equals(method)) {
            TreeItem<String> rootItem = createTreeItem(tree);
            TreeView<String> treeView = new TreeView<>(rootItem);

            Scene scene = new Scene(treeView, 800, 600);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Tree Visualizer - as tree");
            primaryStage.show();
        }
    }

    private TreeItem<String> createTreeItem(Tree tree) {
        TreeItem<String> item = new TreeItem<>(tree.getRoot());

        for (Tree child : tree.getChildren()) {
            item.getChildren().add(createTreeItem(child));
        }

        return item;
    }

    private void drawGraph(GraphicsContext gc, Tree tree, double x, double y, double hGap, double vGap) {
        gc.strokeText(tree.getRoot(), x, y);

        double childX = x - (tree.getChildren().size() - 1) * hGap / 2;
        for (Tree child : tree.getChildren()) {
            gc.strokeLine(x, y, childX, y + vGap);
            drawGraph(gc, child, childX, y + vGap, hGap / 2, vGap);
            childX += hGap;
        }
    }

    public static void visualize_as_tree(Tree tree) {
        TreeVisualizer.tree = tree;
        launch("--method=tree");
    }

    public static void visualize_as_graph(Tree tree) {
        TreeVisualizer.tree = tree;
        launch("--method=graph");
    }
}
