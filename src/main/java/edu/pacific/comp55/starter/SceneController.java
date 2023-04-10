package edu.pacific.comp55.starter;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;

public class SceneController {
	private Stage stage;
	private Scene scene;
	private Parent root;
	
	public void switchToMain(ActionEvent e) throws IOException{
		
		System.out.println("SceneController switch to Main");
		
		Parent root = FXMLLoader.load(getClass().getResource("/mainScene.fxml"));
		stage = (Stage)((Node)e.getSource()).getScene().getWindow();
		
		scene = new Scene(root);
		stage.setScene(scene);
		stage.show();
	}

}
