package edu.pacific.comp55.starter;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class mainSceneController implements Initializable {

	private Stage stage;
	private Scene scene;
	private Parent root;
	@FXML
	private Button settingButton;
	@FXML
	private StackPane parentContainer;
	private boolean pop = false;



	@FXML
	public void settingPopUp(ActionEvent e) throws IOException {
		if (pop == false) {
			root = FXMLLoader.load(getClass().getResource ("/settingScene.fxml"));
			scene = settingButton.getScene();
			root.translateXProperty().set(scene.getWidth()/2);
			parentContainer.getChildren().add(root);
			Timeline timeline = new Timeline();
			KeyValue kv = new KeyValue (root.translateXProperty(), 350, Interpolator.EASE_IN);
			KeyFrame kf = new KeyFrame (Duration.seconds(0.5), kv);
			timeline.getKeyFrames ().add (kf);
			timeline.play();
			pop = true;
			settingButton.setOnMouseClicked(event -> settingButton.setLayoutX(520));
			return;
		} 
		
		Timeline timeline = new Timeline();
		settingButton.setOnMouseClicked(event -> settingButton.setLayoutX(783));
        KeyValue kv = new KeyValue(root.translateXProperty(), scene.getWidth(), Interpolator.EASE_OUT);
        KeyFrame kf = new KeyFrame(Duration.seconds(1), kv);
        timeline.getKeyFrames().add(kf);
        timeline.setOnFinished(event -> parentContainer.getChildren().remove(root));
        timeline.play();
        pop = false;
	}




	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		// TODO Auto-generated method stub
	}
}
