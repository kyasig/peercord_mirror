package edu.pacific.comp55.starter;
import java.io.IOException;
import java.net.ConnectException;
import java.time.Instant;
import java.util.Calendar;
import java.util.Optional;
import java.util.Scanner;
import java.util.TimeZone;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.data.PeerCordConfig;
import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import edu.pacific.comp55.peercord.http.api.data.application.Channel;
import edu.pacific.comp55.peercord.http.api.exception.ApiException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Popup;
import javafx.stage.Stage;

import static edu.pacific.comp55.starter.Main.peerCordClient;

public class loginSceneController {
	
	private Stage stage;
	private Scene scene;
	private Parent root;
	
	//username and password
		private String user;
		private String pass;

	
	@FXML
    private Label invalidLabel;

	@FXML
    private Button logInButton;

	@FXML
    private PasswordField password;


    @FXML
    private Button signUpButton;

    @FXML
    private TextField username;

    
    public loginSceneController() {
        // constructor code here
    }


    
    //implementing login
    @FXML


    public void login(ActionEvent event){

        invalidLabel.setVisible(false);
        try {
            System.out.print("login in");
            user = username.getText();
            pass = password.getText();
        } catch (Exception e1) {
            // TODO Auto-generated catch block
            System.out.println("Failed to get input");
            e1.printStackTrace();
        }

        peerCordClient.login(user, pass)
                .doOnSuccess(r -> {
                    System.out.println("Successfully logged in! Account uuid is: " + r.getAccount_uuid());
                    System.out.println(r.getSession_token());

                    Platform.runLater(() -> {
                        //Switching scene
                        try {
                            stage = (Stage)((Node)event.getSource()).getScene().getWindow();
                            switchToMain(event);
                        } catch (IOException e6) {
                            e6.printStackTrace();
                        }
                    });

                })
                .doOnError(t -> {
                    if (t instanceof ApiException e) {
                        System.out.println("Failed to log in: " + e.getMessage());
                        Platform.runLater(() -> {
                            invalidLabel.setText(e.getMessage());
                            invalidLabel.setVisible(true);
                        });
                    } else if (t instanceof ConnectException e) {
                        Platform.runLater(() -> {
                            invalidLabel.setText("Failed to contact the server");
                            invalidLabel.setVisible(true);
                        });
                    } else {
                        Platform.runLater(() -> {
                            invalidLabel.setText("Unexpected failure - " + t.getClass().getSimpleName() + ": " + t.getMessage());
                            invalidLabel.setVisible(true);
                        });
                    }

                })
                .onErrorComplete()
                .subscribe();

    }
    
    //Switching scene
    @FXML
    public void switchToMain(ActionEvent event) throws IOException{
    	
    	System.out.println("loginScene switch to Main");
		Parent root = FXMLLoader.load(getClass().getResource("/mainScene.fxml"));
		stage = (Stage)((Node)event.getSource()).getScene().getWindow();
		scene = new Scene(root);
		stage.setScene(scene);
		stage.show();
	}
    
    @FXML
    public void switchToSignUp(ActionEvent event) throws IOException{
    	FXMLLoader loader = new FXMLLoader(getClass().getResource("/signUp.fxml"));
        Parent signUp = loader.load();
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        Scene scene = new Scene(signUp);
        stage.setScene(scene);
	}

    private int debugTicker = 0;
    public void debug_trigger(MouseEvent mouseEvent) {
        if (debugTicker++ > 5) {
            final Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(stage);
            VBox dialogVbox = new VBox(20);
            ObservableList<Node> children = dialogVbox.getChildren();

            children.add(new Label("Set Server Address"));

            TextField hostTF = new TextField(peerCordClient.getConf().getApiHostname());
            hostTF.setPromptText("server address");
            children.add(hostTF);

            Button submitButton = new Button("Set");
            submitButton.onMouseClickedProperty().set(ignored -> {
                peerCordClient.getConf().setApiHostname(hostTF.getText());
                dialog.close();
            });
            children.add(submitButton);


            Scene dialogScene = new Scene(dialogVbox, 300, 200);
            dialog.setScene(dialogScene);
            dialog.show();
        }

    }
}
