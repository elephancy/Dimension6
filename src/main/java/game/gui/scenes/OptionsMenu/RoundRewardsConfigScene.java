package game.gui.scenes.OptionsMenu;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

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

public class RoundRewardsConfigScene {
    Properties roundRewardsProperties;
    Button saveButton, importButton, returnToConfigSceneButton;

    Scene roundRewardsConfigScene;
    int numberOfRounds;

    VBox mainArea;
    private final List<TextField> rewardFields = new ArrayList<>();

    private static final String ROUND_REWARDS_PATH = "src/main/resources/config/RoundsRewards.properties";
    private static final String ROUND_SETTINGS_PATH = "src/main/resources/config/RoundsSettings.properties";

    public RoundRewardsConfigScene() {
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

        mainArea = new VBox();
        mainArea.setPrefWidth(1000);
        mainArea.getStyleClass().add("vbox");
        mainArea.getStyleClass().add("panel");

        Label configLabel = new Label("Round Rewards Configuration");

        loadProperties();

        mainArea.getChildren().add(configLabel);
        buildRewardFields();

        saveButton = new Button("Save Configuration");
        saveButton.setOnAction(e -> saveProperties());

        importButton = new Button("Import Rewards");
        importButton.setOnAction(e -> importRewards());

        returnToConfigSceneButton = new Button("Return to Game Configuration Menu");

        mainArea.getChildren().addAll(saveButton, importButton, returnToConfigSceneButton);

        root.getChildren().addAll(background, mainArea);

        StackPane scaledRoot = SceneScaler.wrap(root, 1920, 1080);
        roundRewardsConfigScene = new Scene(scaledRoot, 1920, 1080);
    }

    private void loadProperties() {
        roundRewardsProperties = new Properties();
        try (FileInputStream in = new FileInputStream(ROUND_REWARDS_PATH)) {
            roundRewardsProperties.load(in);
        } catch (IOException e) {
            e.printStackTrace();
        }
        Properties roundSettingsProperties = new Properties();
        try (FileInputStream in = new FileInputStream(ROUND_SETTINGS_PATH)) {
            roundSettingsProperties.load(in);
            numberOfRounds = Integer.parseInt(roundSettingsProperties.getProperty("numberOfRounds", "6"));
        } catch (IOException | NumberFormatException e) {
            numberOfRounds = numberOfRounds == 0 ? 6 : numberOfRounds;
        }
    }

    public void saveProperties() {
        for (int i = 0; i < rewardFields.size(); i++) {
            String key = "round" + (i + 1) + "Reward";
            roundRewardsProperties.setProperty(key, rewardFields.get(i).getText().trim());
        }
        try (FileOutputStream out = new FileOutputStream(ROUND_REWARDS_PATH)) {
            roundRewardsProperties.store(out, "Updated rewards properties");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void importRewards() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import Round Rewards");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Properties Files", "*.properties"));
        java.io.File selected = fileChooser.showOpenDialog(roundRewardsConfigScene.getWindow());
        if (selected == null) {
            return;
        }
        Properties imported = new Properties();
        try (FileInputStream in = new FileInputStream(selected)) {
            imported.load(in);
            roundRewardsProperties = imported;
            buildRewardFields();
            saveProperties();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void updateNumberOfRounds() {
        Properties roundSettingsProperties = new Properties();
        int rounds = 0;
        try (FileInputStream in = new FileInputStream(ROUND_SETTINGS_PATH)) {
            roundSettingsProperties.load(in);
            rounds = Integer.parseInt(roundSettingsProperties.getProperty("numberOfRounds"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        this.numberOfRounds = rounds == 0? this.numberOfRounds : rounds;

        buildRewardFields();
    }

    private void buildRewardFields() {
        mainArea.getChildren().removeIf(node -> node instanceof HBox);
        rewardFields.clear();
        if (saveButton != null) {
            mainArea.getChildren().remove(saveButton);
        }
        if (importButton != null) {
            mainArea.getChildren().remove(importButton);
        }
        if (returnToConfigSceneButton != null) {
            mainArea.getChildren().remove(returnToConfigSceneButton);
        }
        for (int i = 1; i <= numberOfRounds; i++) {
            String key = "round" + i + "Reward";
            TextField temp = new TextField(roundRewardsProperties.getProperty(key, ""));
            temp.getStyleClass().add("config-field");
            rewardFields.add(temp);
            HBox hbox = new HBox(new Label("Round " + i + " Reward"), temp);
            hbox.setSpacing(12);
            mainArea.getChildren().add(hbox);
        }
        if (saveButton != null && importButton != null && returnToConfigSceneButton != null) {
            mainArea.getChildren().addAll(saveButton, importButton, returnToConfigSceneButton);
        }
    }
    
    public Button getReturnToConfigSceneButton() {
        return returnToConfigSceneButton;
    }

    public Scene getRoundRewardsConfigScene() {
        return roundRewardsConfigScene;
    }
}
