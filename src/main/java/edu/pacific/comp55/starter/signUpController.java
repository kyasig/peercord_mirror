package edu.pacific.comp55.starter;
import java.io.IOException;
import java.util.Scanner;
import java.util.regex.Pattern;

import edu.pacific.comp55.peercord.http.api.exception.ApiException;
import edu.pacific.comp55.pwned.PwnedPasswordDetector;
import javafx.application.Platform;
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
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class signUpController {
	
	private Stage stage;
	private Scene scene;
	private Parent root;
	
	private boolean validEmail;
	private boolean goodPassword;
	PwnedPasswordDetector pwned = new PwnedPasswordDetector();

	//FXML Variables
	
    @FXML
    private Button alreadyAUser;

    @FXML
    private TextField emailTF;

    @FXML
    private Button logInButton;

    @FXML
    private PasswordField passwordTF;

    @FXML
    private TextField usernameTF;
    
    @FXML
    private PasswordField passwordTF2;

    @FXML
    private Label invalidEmail;
    
    @FXML
    private Label invalidPassword;
    
    @FXML
    private Label verifyPassword;
    
    @FXML
    private Pane login;
    
    @FXML
    private Label registerError;
    
    @FXML
    private Label loginMessage;
    
    @FXML
    public void switchToLogin(ActionEvent e) throws IOException{
    	
    	System.out.println("mainScene switch to login");
		Parent root = FXMLLoader.load(getClass().getResource("/loginScene.fxml"));
		stage = (Stage)((Node)e.getSource()).getScene().getWindow();
		
		scene = new Scene(root);
		stage.setScene(scene);
		stage.show();
	}
    
    public void switchToMain(ActionEvent event) throws IOException{
    	
    	System.out.println("signupScene switch to Main");
		Parent root = FXMLLoader.load(getClass().getResource("/mainScene.fxml"));
		stage = (Stage)((Node)event.getSource()).getScene().getWindow();
		scene = new Scene(root);
		stage.setScene(scene);
		stage.show();
	}
    
    @FXML 
    public void checkEmail(KeyEvent event) {
    	
    	System.out.println("Check email");
    	String email;
       
        	email = emailTF.getText();
            /*
            Email must match "(anything)@(anything).(anything)" and only contain one '@'
            This doesn't match the official spec for emails,
            however emails outside of this spec still work with most email servers (just ask (ツ).{69}.@blaze.it.420.ඞ.wtf)
            */
            validEmail = Pattern.compile("[^@]+@[^@]+\\.[^@]+")
                    .matcher(email)
                    .matches();

            if (!validEmail) {
            	System.out.println("Your email is not a valid email");
            	invalidEmail.setVisible(true);
            } else {
            	invalidEmail.setVisible(false);
            }
    }
    
    @FXML
    public void checkPassword() {
    	System.out.println();
    	String password;
        boolean goodPassword = false;
        		
        		password = passwordTF.getText();

            if (password.length() < 9) {
                System.out.println("You should pick a password longer than 9 characters.");
            	invalidPassword.setText("You should pick a password longer than 9 characters.");
            	invalidPassword.setVisible(true);
   
            }

            System.out.println("\nSearching data breaches...");

            goodPassword = pwned.checkPassword(password)
                    .doOnSuccess(
                            breaches -> {
                                if (breaches > 0) {
                                    System.out.println("Your password has been pwned in " + breaches + " data breach" + (breaches != 1 ? "es" : "") + "! (this data is provided by haveibeenpwned.com)");
                                    System.out.println("You should pick a different password, and change the password of any accounts you have that use it!");
                                    String error = "Your password has been pwned in " + breaches + " data breach" + (breaches != 1 ? "es" : "") + "! (this data is provided by haveibeenpwned.com). You should pick a different password!";
                                    invalidPassword.setText(error);
                                    invalidPassword.setVisible(true);
                                    
                                } else {
                                    System.out.println("Your password is at least somewhat safe!");
                                    invalidPassword.setVisible(false);
                                }
                            })
                    .doOnError(
                            throwable -> System.out.println("Failed to check if password is pwned, continuing anyways"))
                    .map(b -> !(b > 0))
                    .onErrorReturn(true)
                    .blockOptional()
                    .orElse(true);

    }
    
    @FXML 
    public void checkVerifyPassword(KeyEvent event) {
    	goodPassword = true;
    	System.out.println("Check Repeated Password");
    	String password = passwordTF.getText();
    	String passwordRepeated = passwordTF2.getText();
    	if (!passwordRepeated.equals(password)) {
    		System.out.println("Passwords do not match");
    		verifyPassword.setVisible(true);
    		goodPassword = false;
    	}else {
    		verifyPassword.setVisible(false);
    	}
    }
    
    @FXML
    public void checkConditions(MouseEvent event) {
    	checkPassword();
    }
    
    @FXML
    public void signUp(ActionEvent event)  throws IOException{
    	PwnedPasswordDetector pwned = new PwnedPasswordDetector();
        Scanner scanner = new Scanner(System.in);

        //getting username
        String username = usernameTF.getText();
        
        //getting email
        String email;
        if(validEmail) {
        	email = emailTF.getText();
        }else {
        	System.out.println("false email input");
        	return;
        }
        
        //getting password
        String finalPassword;
        if (goodPassword == true) {
        	finalPassword = passwordTF.getText();
        } else {
        	System.out.println("false password input");
        	return;
        }
        
        System.out.println("Registering...");
        Main.peerCordClient.createAccount(username, email, finalPassword).subscribe(
                apiSuccessResponse -> {
                    System.out.println("Account successfully registered!!!!!!!!!!!!!!!!!!!!! logging in...");
                    login.setVisible(true);
                    
                    
                    Main.peerCordClient.login(username, finalPassword)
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
                                Platform.runLater(() -> {
                                    if (t instanceof ApiException e) {
                                        System.out.println("Failed to log in: " + e.getMessage());
                                        loginMessage.setText("Failed to log in: " + e.getMessage());
                                        return;
                                    }
                                    System.out.println("Unexpected failure while logging in (check your Internet connection)");
                                    loginMessage.setText("Unexpected failure while logging in (check your Internet connection)");
                                });
                            })
                            .block();




                },
                throwable -> {
                    Platform.runLater(() -> {
                        if (throwable instanceof ApiException) {
                            System.out.println("Failure registering your account: " + throwable.getMessage());
                            registerError.setText("Failure registering your account: " + throwable.getMessage());
                            registerError.setVisible(true);
                        } else {
                            throwable.printStackTrace();
                        }
                    });
                }
        );
    }
}

