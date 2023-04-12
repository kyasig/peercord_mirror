package edu.pacific.comp55.starter;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;

public class SettingSceneController implements Initializable {
    @FXML
	private Button closeSettingsButton;
    
    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private Button saveButton;
    
//    @FXML 
//    private AnchorPane settingAnchor;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    @FXML
    public void saveSettings() {
        // Perform actions on save button click
    }

}
