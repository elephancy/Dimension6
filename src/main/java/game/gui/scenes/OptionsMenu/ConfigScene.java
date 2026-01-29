package game.gui.scenes.OptionsMenu;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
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
// import javafx.stage.Stage;

public class ConfigScene {
    Button returnToOptionsButton;
    Button roundRewardsConfigButton, saveRoundSettingsConfig, importRoundSettingsConfig, redConfigButton, greenConfigButton, blueConfigButton, magentaConfigButton, yellowConfigButton, yellowMultiplierConfigButton;

    Scene configScene;
    
    Properties roundSettingsProperties;

    TextField numberOFRoundsField, numberOfTurnsPerRoundField;


    int numberOfRounds, numberOfTurnsPerRound;

    private static final String ROUND_SETTINGS_PATH = "src/main/resources/config/RoundsSettings.properties";

    public ConfigScene() {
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

        Label configLabel = new Label("Game Configuration"), rewardSettingsLabel = new Label("Reward Settings");
        numberOFRoundsField = new TextField();
        numberOfTurnsPerRoundField = new TextField();
        numberOFRoundsField.getStyleClass().add("config-field");
        numberOfTurnsPerRoundField.getStyleClass().add("config-field");

        saveRoundSettingsConfig = new Button("Save");
        importRoundSettingsConfig = new Button("Import Settings");
        saveRoundSettingsConfig.setOnAction(e -> saveRoundSettings());

        loadRoundSettings();

        importRoundSettingsConfig.setOnAction(e -> importRoundSettings());

        HBox roundSettingsArea = new HBox(configLabel, numberOFRoundsField, numberOfTurnsPerRoundField);
        roundSettingsArea.setSpacing(12);

        roundRewardsConfigButton = new Button("Round Rewards Configuration");

        redConfigButton = new Button("Red Realm Rewards Configuration");
        // redConfigButton.setOnMouseClicked(e -> {
        //     scene.getChildren().clear();
        // });

        greenConfigButton = new Button("Green Realm Rewards Configuration");
        // greenConfigButton.setOnMouseClicked(e -> {
        //     scene.getChildren().clear();
        // });

        blueConfigButton = new Button("Blue Realm Rewards Configuration");
        // blueConfigButton.setOnMouseClicked(e -> {
        //     scene.getChildren().clear();
        // });

        magentaConfigButton = new Button("Magenta Realm Rewards Configuration");
        // magentaConfigButton.setOnMouseClicked(e -> {
        //     scene.getChildren().clear();
        // });

        yellowConfigButton = new Button("Yellow Realm Rewards Configuration");
        // yellowConfigButton.setOnMouseClicked(e -> {
        //     scene.getChildren().clear();
        // });

        yellowMultiplierConfigButton = new Button("Yellow Realm Multipliers Configuration");
        // yellowMultiplierConfigButton.setOnMouseClicked(e -> {
        //     scene.getChildren().clear();
        // });

        returnToOptionsButton = new Button("Return");

        mainArea.getChildren().addAll(configLabel, rewardSettingsLabel, roundSettingsArea, saveRoundSettingsConfig, importRoundSettingsConfig, roundRewardsConfigButton, redConfigButton, greenConfigButton, 
        blueConfigButton, magentaConfigButton, yellowConfigButton, yellowMultiplierConfigButton, returnToOptionsButton);

        root.getChildren().addAll(background, mainArea);
        
        StackPane scaledRoot = SceneScaler.wrap(root, 1920, 1080);
        configScene = new Scene(scaledRoot, 1920, 1080);
    }

    public void updateRoundSettingsConfigFile() {
        saveRoundSettings();
    }

    private void loadRoundSettings() {
        roundSettingsProperties = new Properties();
        int rounds = 6;
        int turns = 3;
        try (FileInputStream in = new FileInputStream(ROUND_SETTINGS_PATH)) {
            roundSettingsProperties.load(in);
            rounds = Integer.parseInt(roundSettingsProperties.getProperty("numberOfRounds", "6"));
            turns = Integer.parseInt(roundSettingsProperties.getProperty("numberOfTurnsPerRound", "3"));
        } catch (IOException | NumberFormatException e) {
            // keep defaults
        }
        numberOfRounds = rounds;
        numberOfTurnsPerRound = turns;
        numberOFRoundsField.setText(String.valueOf(rounds));
        numberOfTurnsPerRoundField.setText(String.valueOf(turns));
    }

    private void saveRoundSettings() {
        roundSettingsProperties = new Properties();
        int rounds;
        int turns;
        try {
            rounds = Integer.parseInt(numberOFRoundsField.getText().trim());
            turns = Integer.parseInt(numberOfTurnsPerRoundField.getText().trim());
            if (rounds <= 0 || turns <= 0) {
                return;
            }
        } catch (NumberFormatException e) {
            return;
        }
        roundSettingsProperties.setProperty("numberOfRounds", String.valueOf(rounds));
        roundSettingsProperties.setProperty("numberOfTurnsPerRound", String.valueOf(turns));
        numberOfRounds = rounds;
        numberOfTurnsPerRound = turns;
        try (FileOutputStream out = new FileOutputStream(ROUND_SETTINGS_PATH)) {
            roundSettingsProperties.store(out, "Round settings");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void importRoundSettings() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import Round Settings");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Properties Files", "*.properties"));
        File selected = fileChooser.showOpenDialog(configScene.getWindow());
        if (selected == null) {
            return;
        }
        Properties imported = new Properties();
        try (FileInputStream in = new FileInputStream(selected)) {
            imported.load(in);
            String rounds = imported.getProperty("numberOfRounds");
            String turns = imported.getProperty("numberOfTurnsPerRound");
            if (rounds != null) {
                numberOFRoundsField.setText(rounds.trim());
            }
            if (turns != null) {
                numberOfTurnsPerRoundField.setText(turns.trim());
            }
            saveRoundSettings();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Button getRoundRewardsConfigButton() {
        return roundRewardsConfigButton;
    }

    public Button getRedConfigButton() {
        return redConfigButton;
    }

    public Button getGreenConfigButton() {
        return greenConfigButton;
    }

    public Button getBlueConfigButton() {
        return blueConfigButton;
    }

    public Button getMagentaConfigButton() {
        return magentaConfigButton;
    }

    public Button getYellowConfigButton() {
        return yellowConfigButton;
    }

    public Button getYellowMultiplierConfigButton() {
        return yellowMultiplierConfigButton;
    }

    public Button getReturnToOptionsButton() {
        return returnToOptionsButton;
    }

    public Scene getConfigScene() {
        return configScene;
    }

    public int getNumberOfRounds() {
        return numberOfRounds;
    }

    public int getNumberOfTurnsPerRound() {
        return numberOfTurnsPerRound;
    }

    public TextField getNumberOFRoundsField() {
        return numberOFRoundsField;
    }

    public TextField getNumberOfTurnsPerRoundField() {
        return numberOfTurnsPerRoundField;
    }

    public Button getSaveRoundSettingsConfig() {
        return saveRoundSettingsConfig;
    }

}
