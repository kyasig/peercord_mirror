package edu.pacific.comp55.starter;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SettingSceneController implements Initializable {
	
	Stage stage;
	Scene scene;
	
    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private Button saveButton;
    
    @FXML
    private PasswordField pwField;
    
    @FXML
    private PasswordField repwField;
    
    @FXML
    private Button settingCloseButton;
    
    @FXML
    private Button logoutButton;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    @FXML
    public void saveSettings() {
        // Perform actions on save button click
    }
    
    @FXML
	public void settingClose(ActionEvent e) throws IOException {
//		Parent root = FXMLLoader.load(getClass().getResource ("/settingScene.fxml"));
		Scene scene = settingCloseButton.getScene();
		StackPane parentContainer = (StackPane) scene.getFocusOwner().getParent().getParent();
		parentContainer.translateXProperty().set(scene.getWidth()/2);
//		parentContainer.getChildren().add(parentContainer);
		Timeline timeline = new Timeline();
        KeyValue kv = new KeyValue(parentContainer.translateXProperty(), scene.getWidth(), Interpolator.EASE_OUT);
        KeyFrame kf = new KeyFrame(Duration.seconds(1), kv);
        timeline.getKeyFrames().add(kf);
        timeline.setOnFinished(event -> parentContainer.getChildren().remove(parentContainer));
        timeline.play();
	}
    
    @FXML
    public void logOut(ActionEvent event) throws IOException {
    	PeerCordStoredData data = Main.peerCordClient.getData();
		boolean loggedout = data.logout();
    	if(! loggedout) System.out.println("failed to logout");
    	else {
    		switchToLogin(event);
    		data = data.load();
    	}
    	
    }

    @FXML
    public void switchToLogin(ActionEvent e) throws IOException{
    	
    	System.out.println("mainScene switch to login");
		Parent root = FXMLLoader.load(getClass().getResource("/loginScene.fxml"));
		stage = (Stage)((Node)e.getSource()).getScene().getWindow();
		
		scene = new Scene(root);
		stage.setScene(scene);
		stage.show();
	}

}
