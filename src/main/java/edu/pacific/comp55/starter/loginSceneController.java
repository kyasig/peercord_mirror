package edu.pacific.comp55.starter;
import java.io.IOException;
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
import javafx.scene.layout.Pane;
import javafx.stage.Popup;
import javafx.stage.Stage;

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
		PeerCordConfig developmentConfig = PeerCordConfig.getDefault()
                .setApiHostname("http://localhost:8081");
        PeerCordStoredData defaultData = PeerCordStoredData
                .getDefault()
                .setAccountUuid("15209140-1961-4dcd-8b7f-5b7d7e41c675")
                .setAuthenticationToken("MTUyMDkxNDAtMTk2MS00ZGNkLThiN2YtNWI3ZDdlNDFjNjc1.MTY3Nzg5MTAwNA==.MDhmNDEwZDUtZjc0OS00NmVjLTliZDItODUyMzE0MmZjNjQw");
        PeerCordClient peerCordClient = new PeerCordClient(developmentConfig, defaultData);
        Calendar.getInstance(TimeZone.getDefault()).get(Calendar.YEAR);
        System.out.println("checking logged in status");
        boolean loggedIn = peerCordClient.isLoggedIn()
                .blockOptional()
                .orElseThrow()
                .orElse(false);
        if (!loggedIn) {
            Scanner scanner = new Scanner(System.in);
            System.out.println("You are not logged in\n\n");
            System.out.println("<===== Login =====>");
            
            /*System.out.print("username/email: ");
            String user = scanner.nextLine();
            System.out.print("password: ");
            String pass = scanner.nextLine();*/
            
            try {
            	System.out.print("login in");
            	user = username.getText();
                pass = password.getText();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				System.out.println("Failed to get input");
				e1.printStackTrace();
			}
            
            
            System.out.println(user + " " + pass);
            Optional<?> success = Main.peerCordClient.login(user, pass)
                    .doOnSuccess(r -> {
                        System.out.println("Successfully logged in! Account uuid is: " + r.getAccount_uuid());
                        System.out.println(r.getSession_token());
                        
                        //Switching scene
                        try {
                        	stage = (Stage)((Node)event.getSource()).getScene().getWindow();
							switchToMain(event);
						} catch (IOException e6) {
							// TODO Auto-generated catch block
							e6.printStackTrace();
						}
                        
                    })
                    .doOnError(t -> {
                        if (t instanceof ApiException e) {
                        	//Wrong password or username
                            System.out.println("Failed to log in: " + e.getMessage());
                            invalidLabel.setVisible(true);
                        }
                        System.out.println("Unexpected failure while logging in (check your Internet connection)");
                    })
                    .blockOptional();
       
//        			System.out.println("Pop up");
//            		if (success.isEmpty()) {
//            			
//            		}
            		//success.isPresent();
        }
       


//        peerCordClient.getUserByUsername("testuser")
//                .doOnSuccess(r -> System.out.println("Successfully got user: " + r.getUsername() + " (" + r.getUuid() + ") " + r.getAbout()))
//                .doOnError(t -> System.out.println("Failed to get the user"))
//                .subscribe();
//        peerCordClient.getUserByUsername("billy")
//                .doOnSuccess(r -> System.out.println("Successfully got user: " + r.getUsername() + " (" + r.getUuid() + ") " + r.getAbout()))
//                .doOnError(t -> System.out.println("Failed to get the user"))
//                .subscribe();
//        peerCordClient.getUserByUsername("bob")
//                .doOnSuccess(r -> System.out.println("Successfully got user: " + r.getUsername() + " (" + r.getUuid() + ") " + r.getAbout()))
//                .doOnError(t -> System.out.println("Failed to get the user"))
//                .subscribe();
//        peerCordClient.getUserByUsername("joe")
//                .doOnSuccess(r -> System.out.println("Successfully got user: " + r.getUsername() + " (" + r.getUuid() + ") " + r.getAbout()))
//                .doOnError(t -> System.out.println("Failed to get the user"))
//                .subscribe();



        // note: initialization of a channel this way is not correct
        Channel dummyChannel = new Channel(Main.peerCordClient, "f6e28dff-207f-476c-89cf-25a5429eff71", "f6e28dff-207f-476c-89cf-25a5429eff71", Instant.now());
		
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

}
