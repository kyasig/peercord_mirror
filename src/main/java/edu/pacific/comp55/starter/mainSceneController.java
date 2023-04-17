package edu.pacific.comp55.starter;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.application.peercordEncryption;
import edu.pacific.comp55.peercord.http.api.data.EncryptionType;
import edu.pacific.comp55.peercord.http.api.data.application.Channel;
import edu.pacific.comp55.peercord.http.api.data.application.Room;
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
import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import static edu.pacific.comp55.starter;

public class mainSceneController implements Initializable {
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
	
	public void showMess(String mes) {
		chatTextArea.setEditable(false);
		chatTextArea.appendText(mes + "\n");
		chatInputTxt.setText("");
	}
	
	@FXML
	public void sendingMessage(ActionEvent e) throws Exception {
        peercordEncryption encrypter = new peercordEncryption();
		String message = chatInputTxt.getText();
        testChannel.sendMessage(encrypter.encrypt(message, Main.peerCordClient.getSelfUserUuid()), EncryptionType.AES.ordinal()).subscribe(messsage -> System.out.println("sent " + messsage.getTimestamp()),
                throwable->throwable.printStackTrace());
		sendMessButton.setOnMouseClicked(event -> showMess(message));
		
	}
	




	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		// TODO Auto-generated method stub
		chatTextArea.setEditable(false);
	}
}
