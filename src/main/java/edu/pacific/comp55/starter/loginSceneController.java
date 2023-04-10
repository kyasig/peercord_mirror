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
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class loginSceneController {
	
	private Stage stage;
	private Scene scene;
	private Parent root;

    @FXML
    private TextField username;

    @FXML
    private PasswordField password;

    
    @FXML
    public void switchToMain(ActionEvent e) throws IOException{
    	
    	System.out.println("loginScene switch to Main");
		Parent root = FXMLLoader.load(getClass().getResource("/mainScene.fxml"));
		stage = (Stage)((Node)e.getSource()).getScene().getWindow();
		
		scene = new Scene(root);
		stage.setScene(scene);
		stage.show();
	}
    
    @FXML
    public void switchToSignUp(ActionEvent event) throws IOException{
    	System.out.println("loginScene switch to sign up");
    	FXMLLoader loader = new FXMLLoader(getClass().getResource("/signUp.fxml"));
    	System.out.println("loader loaded");
        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        System.out.println("stage loaded");
        Parent signUp = loader.load();
        System.out.println("parent loaded");
        Scene scene = new Scene(signUp);
        stage.setScene(scene);
	}

}