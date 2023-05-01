package edu.pacific.comp55.starter;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.regex.Pattern;

import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import edu.pacific.comp55.peercord.http.api.data.application.User;
import edu.pacific.comp55.peercord.http.api.data.edit.AccountEditSpec;
import edu.pacific.comp55.peercord.http.api.data.edit.UserEditSpec;
import edu.pacific.comp55.peercord.http.api.exception.ApiException;
import edu.pacific.comp55.pwned.PwnedPasswordDetector;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.TextAlignment;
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
    
    @FXML
    private Label userName;

    AccountEditSpec editSpec = new AccountEditSpec();
	UserEditSpec userEditSpec = new UserEditSpec();
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    	Main.peerCordClient.getSelfAsUser().map(User::getUsername).subscribe(
    			s->{
    				Platform.runLater(()->{
    					userName.setAlignment(Pos.CENTER);
    					userName.setText(s);
    					 
    				});
    			}
    			
    			);
    }
    
    @FXML
    public void checkRepw(KeyEvent event) {
    	
    }
    
    boolean validEmail;
    @FXML
    Label invalidEmail;
    
    @FXML 
    public void checkEmail(KeyEvent event) {
    	
    	System.out.println("Check email");
    	String email;
       
        	email = emailField.getText();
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
    Label invalidPassword;
    boolean goodPassword;
    PwnedPasswordDetector pwned = new PwnedPasswordDetector();
    
    @FXML
    public void checkPassword(MouseEvent event) {
    	System.out.println();
    	String password;
        
//            System.out.print("\nEnter a password: ");
//            password = scanner.nextLine();
        		goodPassword = false;
        		password = pwField.getText();

            if (password.length() < 9) {
                System.out.println("You should pick a password longer than 9 characters.");
            	invalidPassword.setText("You should pick a password longer than 9 characters.");
            	invalidPassword.setVisible(true);
                //continue;
            }

            System.out.println("\nSearching data breaches...");

            goodPassword = pwned.checkPassword(password)
                    .doOnSuccess(
                            breaches -> {
                                if (breaches > 0) {
                                    System.out.println("Your password has been pwned in " + breaches + " data breach" + (breaches != 1 ? "es" : "") + "! (this data is provided by haveibeenpwned.com)");
                                    System.out.println("You should pick a different password, and change the password of any accounts you have that use it!");
                                    String error = "Your password has been pwned in " + breaches + " data breach. You should pick a different password!";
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

        //String finalPassword = password;
    }
    
    @FXML
    Label verifyPassword;
    
    @FXML 
    public void checkVerifyPassword(KeyEvent event) {
    	goodPassword = true;
    	System.out.println("Check Repeated Password");
    	String password = pwField.getText();
    	String passwordRepeated = repwField.getText();
    	if (!passwordRepeated.equals(password)) {
    		System.out.println("Passwords do not match");
    		verifyPassword.setVisible(true);
    		goodPassword = false;
    	}else {
    		verifyPassword.setVisible(false);
    	}
    }
    
    @FXML
    Label saveLabel;
    
    @FXML
    public void saveUser(ActionEvent event) {
    	String userName = nameField.getText();
    	System.out.println(userName);
    	if(userName != null) {
    	userEditSpec.editUsername(userName);
    	Main.peerCordClient.editUser(userEditSpec).subscribe(
    			user->{
        			Platform.runLater(() -> {
        				System.out.println("username editted");
            			saveLabel.setText("Username is changed to " + userName);
            			saveLabel.setVisible(true);
                    });
    			}, throwable->{
        			Platform.runLater(() -> {
        				if(throwable instanceof ApiException e) {
            				String error = e.getMessage();
            				saveLabel.setText(error);
            				saveLabel.setVisible(true);
            			} else {
            				throwable.printStackTrace();
            			}
                    });
        		}
    			);
    	} 
    }
    
    @FXML
    public void saveEmail(ActionEvent event) {
    	String email = emailField.getText();
    	System.out.println(email);
    	if(email != null) {
    		editSpec.editEmail(email);
    		Main.peerCordClient.editAccount(editSpec).subscribe(
    				user->{
            			Platform.runLater(() -> {
            				System.out.println("email edited");
                			saveLabel.setText("Email is changed to " + email);
                			saveLabel.setVisible(true);
                        });
    				}, throwable->{
            			Platform.runLater(() -> {
            				if(throwable instanceof ApiException e) {
            					Platform.runLater(() -> {
                				String error = e.getMessage();
                				saveLabel.setText(error);
                				saveLabel.setVisible(true);
            					});
                			} else {
                				throwable.printStackTrace();
                			}
                        });
            		}
    				);
    		
    	}
    }
    
    @FXML
    public void savePassword(ActionEvent event) {
    	if (goodPassword) {
    		String password = pwField.getText();
    		System.out.println(password);
    		editSpec.editPassword(password);
    		Main.peerCordClient.editAccount(editSpec).subscribe(
    				user->{
    				Platform.runLater(()->{	
    					System.out.println("password edited");
            			saveLabel.setText("Password is changed to " + password);
            			saveLabel.setVisible(true);
    				});
    				}, throwable ->{
    					if(throwable instanceof ApiException e) {
        					Platform.runLater(() -> {
            				String error = e.getMessage();
            				saveLabel.setText(error);
            				saveLabel.setVisible(true);
        					});
            			} else {
            				throwable.printStackTrace();
            			}
    				}
    				);
    	}
    }
    /*
    @FXML
    public  void saveSetting(ActionEvent event) {
        // Perform actions on save button click
    	
    	String userName = nameField.getText();
    	String email;
       
        email = emailField.getText();
        System.out.println(email);
        
        String finalPassword = pwField.getText();
    	
        System.out.println("Adding to edit spec");
        String edited = "";
        
        if(userName != null) {
        	userEditSpec.editUsername(userName);
        	edited += "username, ";
        }
        if(email != null) {
        	editSpec.editEmail(email);
        	edited += "email, ";
        }
        if(finalPassword != null) {
        	editSpec.editPassword(finalPassword);
        	edited += "password ";
        }
        
        String editedText = edited + " are edited";

        Main.peerCordClient.editUser(userEditSpec).then(Main.peerCordClient.editAccount(editSpec)).subscribe(
        		user->{
        			Platform.runLater(() -> {
        				System.out.println("Account editted");
            			saveLabel.setText(editedText);
            			saveLabel.setVisible(true);
                    });
        		},
        		throwable->{
        			Platform.runLater(() -> {
        				if(throwable instanceof ApiException e) {
            				String error = e.getMessage();
            				saveLabel.setText(error);
            				saveLabel.setVisible(true);
            			} else {
            				throwable.printStackTrace();
            			}
                    });
        		}
        		);
        
    }
    */
    
    @FXML
	public void settingClose(ActionEvent e) throws IOException {
//		Parent root = FXMLLoader.load(getClass().getResource ("/settingScene.fxml"));
		Scene scene = settingCloseButton.getScene();
		StackPane parentContainer = (StackPane) scene.getFocusOwner().getParent().getParent();
		parentContainer.translateXProperty().set(scene.getWidth()/2);
//		parentContainer.getChildren().add(parentContainer);
		Timeline timeline = new Timeline();
        KeyValue kv = new KeyValue(parentContainer.translateXProperty(), scene.getWidth() + 4206969, Interpolator.EASE_OUT);
        KeyFrame kf = new KeyFrame(Duration.seconds(1), kv);
        timeline.getKeyFrames().add(kf);
        timeline.setOnFinished(event -> parentContainer.getChildren().remove(parentContainer));
        timeline.play();
	}
    
    @FXML
    public void logOut(ActionEvent event) throws IOException {
    	Main.peerCordClient.logOut();
    	switchToLogin(event);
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
