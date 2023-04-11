package edu.pacific.comp55.starter;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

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
	//	@FXML
	//	private Button closeSettingButton;
	@FXML
	private StackPane parentContainer;
	private boolean pop = false;




	//    @FXML
	//    public void switchToLogin(ActionEvent e) throws IOException {
	//    	
	//    	System.out.println("mainScene switch to login");
	//		Parent root = FXMLLoader.load(getClass().getResource("/loginScene.fxml"));
	//		stage = (Stage)((Node)e.getSource()).getScene().getWindow();
	//		
	//		scene = new Scene(root);
	//		stage.setScene(scene);
	//		stage.show();
	//	}

	@FXML
	public void settingPopUp(ActionEvent e) throws IOException {
		if (pop == false) {
			root = FXMLLoader.load(getClass().getResource ("/settingScene.fxml"));
			scene = settingButton.getScene();
			root.translateXProperty().set(scene.getWidth()/2);
			parentContainer.getChildren().add(root);

			Timeline timeline = new Timeline();
			KeyValue kv = new KeyValue (root.translateXProperty(), 350 , Interpolator.EASE_IN);
			KeyFrame kf = new KeyFrame (Duration.seconds(1), kv);
			timeline.getKeyFrames().add (kf);
			timeline.play();
			pop = true;
			return;
		}
		//
		Timeline timeline = new Timeline();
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
