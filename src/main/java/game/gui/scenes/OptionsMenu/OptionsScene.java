package game.gui.scenes.OptionsMenu;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaPlayer;

import game.gui.SceneScaler;

public class OptionsScene {
    Button returnFromOptionsButton, gameConfigButton;
    
    Scene optionsScene;
    // Stage stage;

    Slider volumeSlider;
    MediaPlayer mediaPlayer;

    private static final String SETTINGS_PATH = "src/main/resources/config/UserSettings.properties";

    public OptionsScene() {
        StackPane root = new StackPane();

        String css = getClass().getResource("/OptionsMenu.css").toExternalForm();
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
        mainArea.setPrefHeight(500);
        mainArea.setPrefWidth(1000);
        mainArea.getStyleClass().add("vbox");
        mainArea.getStyleClass().add("panel");

        Label optionsLabel = new Label("Options"), volumeLabel = new Label("Volume");
        volumeSlider = new Slider(0, 100, 0);
        volumeSlider.setPrefHeight(50);
        loadSettings();

        // Add a listener to the slider's value property to update the media player's volume
        volumeSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(newValue.doubleValue() / 100.0);
            }
            saveSettings(newValue.doubleValue() / 100.0);
        });

        gameConfigButton = new Button("Game Configuration");

        returnFromOptionsButton = new Button("Return");

        mainArea.getChildren().addAll(optionsLabel, volumeLabel, volumeSlider, gameConfigButton, returnFromOptionsButton);

        root.getChildren().addAll(background, mainArea);
        StackPane scaledRoot = SceneScaler.wrap(root, 1920, 1080);
        optionsScene = new Scene(scaledRoot, 1920, 1080);
    }

    public Button getReturnFromOptionsButton() {
        return returnFromOptionsButton;
    }

    public Button getGameConfigButton() {
        return gameConfigButton;
    }

    public Scene getOptionsScene() {
        return optionsScene;
    }

    public void setMediaPlayer(MediaPlayer mp) {
        this.mediaPlayer = mp;

        // Set the media player's initial volume based on the slider's initial value
        mediaPlayer.setVolume(volumeSlider.getValue() / 100.0);
    }

    private void loadSettings() {
        Properties properties = new Properties();
        try (FileInputStream in = new FileInputStream(SETTINGS_PATH)) {
            properties.load(in);
            String volume = properties.getProperty("volume", "0.5");
            double val = Double.parseDouble(volume) * 100.0;
            volumeSlider.setValue(Math.max(0, Math.min(100, val)));
        } catch (IOException | NumberFormatException e) {
            volumeSlider.setValue(50);
        }
    }

    private void saveSettings(double volume) {
        Properties properties = new Properties();
        properties.setProperty("volume", String.valueOf(volume));
        try (FileOutputStream out = new FileOutputStream(SETTINGS_PATH)) {
            properties.store(out, "User settings");
        } catch (IOException e) {
            // ignore
        }
    }
}
