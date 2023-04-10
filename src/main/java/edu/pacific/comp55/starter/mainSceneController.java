package edu.pacific.comp55.starter;
import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class mainSceneController {
	
	private Stage stage;
	private Scene scene;
	private Parent root;


    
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
