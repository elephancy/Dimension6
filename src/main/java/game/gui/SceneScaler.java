package game.gui;

import javafx.beans.binding.Bindings;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

public final class SceneScaler {
    private SceneScaler() {
    }

    public static StackPane wrap(Pane content, double baseWidth, double baseHeight) {
        StackPane wrapper = new StackPane(content);
        content.setPrefSize(baseWidth, baseHeight);
        wrapper.setPrefSize(baseWidth, baseHeight);
        content.scaleXProperty().bind(Bindings.min(wrapper.widthProperty().divide(baseWidth), wrapper.heightProperty().divide(baseHeight)));
        content.scaleYProperty().bind(Bindings.min(wrapper.widthProperty().divide(baseWidth), wrapper.heightProperty().divide(baseHeight)));
        return wrapper;
    }
}
