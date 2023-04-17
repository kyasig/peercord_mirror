package edu.pacific.comp55.starter;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.ResourceBundle;
import javax.swing.Timer;
import java.util.concurrent.atomic.AtomicReference;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.application.peercordEncryption;
import edu.pacific.comp55.peercord.http.api.data.EncryptionType;
import edu.pacific.comp55.peercord.http.api.data.application.Channel;
import edu.pacific.comp55.peercord.http.api.data.application.Message;
import edu.pacific.comp55.peercord.http.api.data.application.Room;
import edu.pacific.comp55.peercord.http.api.data.application.User;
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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import reactor.core.publisher.Mono;
import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;


public class mainSceneController implements Initializable, ActionListener {
    Channel testChannel = Main.peerCordClient.getRoomByUuid("d003332a-a89c-4d94-a8a1-045113c8b297")
            .flatMap(Room::getChannel)
            .block();
    
	private Stage stage;
	private Scene scene;
	private Parent root;
	@FXML
	private Button settingButton;
	@FXML
	private StackPane parentContainer;
	@FXML
	private TextField chatInputTxt;
	@FXML
	private TextArea chatTextArea;
	@FXML
	private Button sendMessButton;
	
	private LinkedList<Message> cachedMessages; 
	
    peercordEncryption encrypter = new peercordEncryption();
    
	Timer timer = new Timer(700, this);


	@FXML
	public void settingPopUp(ActionEvent e) throws IOException {
		root = FXMLLoader.load(getClass().getResource ("/settingScene.fxml"));
		scene = settingButton.getScene();
		root.translateXProperty().set(scene.getWidth()/2);
		parentContainer.getChildren().add(root);
		Timeline timeline = new Timeline();
		KeyValue kv = new KeyValue (root.translateXProperty(), 350, Interpolator.EASE_IN);
		KeyFrame kf = new KeyFrame (Duration.seconds(0.5), kv);
		timeline.getKeyFrames ().add (kf);
		timeline.play();
		return;
	}
	
	public String decrypt(Message message, peercordEncryption encrypter) {
		String messageContent;
        if (message.getEncryption() == EncryptionType.AES.ordinal()) {
            try {
                messageContent = encrypter.decrypt(message.getContent(), message.getAuthor());
            } catch (Exception e) {
                messageContent = "[[[ Failed to decrypt - " + e.getMessage() + " ]]]";
            }
        } else if (message.getEncryption() == EncryptionType.NO_ENCRYPTION.ordinal()) {
            messageContent = new String(message.getContent(), StandardCharsets.UTF_8);
        } else {
            messageContent = "[[[ Failed to decrypt - message uses unsupported encryption type, you may need to update your client ]]]";
        }
        return messageContent;
	}
	public void getRecentMessagesOnStartup() {
        //AtomicReference<Message> latestMessage = new AtomicReference<>(testChannel.getLatestMessages(1).blockLast());
        testChannel.getLatestMessages(10).collectList().subscribe(list-> {
        	for (Message message : list) {
        		String username = message.getAuthorAsUser().map(User::getUsername).block();
        		String timestamp = message.getTimestamp().toString();
        		chatTextArea.appendText(username + "  "+ timestamp + " : "  + decrypt(message, encrypter) + "\n");
        		cachedMessages = new LinkedList<Message>(list);
        	}
        		
        });
   
	}
	public void getMostRecentMessage() {
		if (cachedMessages.getLast() != null) {
			
			 cachedMessages.getLast().getMessagesAfterThisOne(10).doOnNext(
					 message-> {
						 cachedMessages.add(message);
			        	 String username = message.getAuthorAsUser().map(User::getUsername).block();
			        	 String timestamp = message.getTimestamp().toString();
						 chatTextArea.appendText(username + "  "+ timestamp + " : "  + decrypt(message, encrypter) + "\n");
					 }
			  ).subscribe();
		}else {
			getRecentMessagesOnStartup();
		}
	}
	/*public void showUserMess(String mes) {
		chatTextArea.setEditable(false);
		chatTextArea.appendText(mes + "\n");
		chatInputTxt.setText("");
	}*/
	
	@FXML
	public void sendingMessage(ActionEvent e) throws Exception {
        //peercordEncryption encrypter = new peercordEncryption();
		String message = chatInputTxt.getText();
        testChannel.sendMessage(encrypter.encrypt(message, Main.peerCordClient.getSelfUserUuid()), EncryptionType.AES.ordinal()).subscribe(messsage -> System.out.println("sent " + messsage.getTimestamp()),
                throwable->throwable.printStackTrace());
        chatInputTxt.setText("");
		//.setOnMouseClicked(event -> showUserMess(message));
		
	}
	


	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		// TODO Auto-generated method stub

		getRecentMessagesOnStartup();
		timer.start();
		chatTextArea.setEditable(false);
	}

	@Override
	public void actionPerformed(java.awt.event.ActionEvent e) {
		// TODO Auto-generated method stub
		getMostRecentMessage();
		
	}
}
