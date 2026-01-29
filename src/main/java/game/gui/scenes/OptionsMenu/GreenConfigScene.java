package game.gui.scenes.OptionsMenu;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import game.gui.SceneScaler;

public class GreenConfigScene {
    Properties greenConfigProperties;
    Button saveButton, importButton, returnToConfigSceneButton;

    Scene greenConfigScene;

    private TextField[] rowFields = new TextField[3];
    private TextField[] columnFields = new TextField[4];

    public GreenConfigScene() {
        StackPane root = new StackPane();

        String css = getClass().getResource("/ConfigMenu.css").toExternalForm();
        if (css != null) {
            root.getStylesheets().add(css);
        } else {
            System.err.println("CSS file not found.");
        }

        root.setPrefSize(1920, 1080);
        
        ImageView background;
        background = new ImageView(new Image(getClass().getResourceAsStream("/images/Options Menu.png")));
        background.setFitWidth(1920);
        background.setFitHeight(1080);

        VBox mainArea = new VBox();
        mainArea.setPrefWidth(1000);
        mainArea.getStyleClass().add("vbox");
        mainArea.getStyleClass().add("panel");

        Label configLabel = new Label("Green Realm Rewards Configuration");

        mainArea.getChildren().add(configLabel);

        loadProperties();
        
        for (int i = 1; i <= 3; i++) {
            TextField temp = new TextField(greenConfigProperties.getProperty("row" + i + "Reward", ""));
            temp.getStyleClass().add("config-field");
            rowFields[i - 1] = temp;

            final int index = i; // Capture the loop variable

            temp.textProperty().addListener(new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                    greenConfigProperties.setProperty("row" + index + "Reward", newValue);
                }
            });

            HBox hbox = new HBox(new Label("Row " + i + " Reward"), temp);
            hbox.setSpacing(12);
            mainArea.getChildren().add(hbox);
        }

        for (int i = 1; i <= 4; i++) {
            TextField temp = new TextField(greenConfigProperties.getProperty("column" + i + "Reward", ""));
            temp.getStyleClass().add("config-field");
            columnFields[i - 1] = temp;

            final int index = i; // Capture the loop variable

            temp.textProperty().addListener(new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                    greenConfigProperties.setProperty("column" + index + "Reward", newValue);
                }
            });

            HBox hbox = new HBox(new Label("Column " + i + " Reward"), temp);
            hbox.setSpacing(12);

            mainArea.getChildren().addAll(hbox);
        }

        saveButton = new Button("Save Configuration");
        saveButton.setOnAction(e -> saveProperties());

        importButton = new Button("Import Configuration");
        importButton.setOnAction(e -> importProperties());

        returnToConfigSceneButton = new Button("Return to Game Configuration Menu");

        mainArea.getChildren().addAll(saveButton, importButton, returnToConfigSceneButton);

        root.getChildren().addAll(background, mainArea);

        StackPane scaledRoot = SceneScaler.wrap(root, 1920, 1080);
        greenConfigScene = new Scene(scaledRoot, 1920, 1080);
    }

    private void loadProperties() {
        greenConfigProperties = new Properties();
        try (FileInputStream in = new FileInputStream("src/main/resources/config/TerrasHeartlandRewards.properties")) {
            greenConfigProperties.load(in);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveProperties() {
        try (FileOutputStream out = new FileOutputStream("src/main/resources/config/TerrasHeartlandRewards.properties")) {
            greenConfigProperties.store(out, "Updated rewards properties");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void importProperties() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import Green Realm Rewards");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Properties Files", "*.properties"));
        java.io.File selected = fileChooser.showOpenDialog(greenConfigScene.getWindow());
        if (selected == null) {
            return;
        }
        Properties imported = new Properties();
        try (FileInputStream in = new FileInputStream(selected)) {
            imported.load(in);
            greenConfigProperties = imported;
            for (int i = 0; i < rowFields.length; i++) {
                rowFields[i].setText(greenConfigProperties.getProperty("row" + (i + 1) + "Reward", ""));
            }
            for (int i = 0; i < columnFields.length; i++) {
                columnFields[i].setText(greenConfigProperties.getProperty("column" + (i + 1) + "Reward", ""));
            }
            saveProperties();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Button getReturnToConfigSceneButton() {
        return returnToConfigSceneButton;
    }

    public Scene getGreenConfigScene() {
        return greenConfigScene;
    }
}
