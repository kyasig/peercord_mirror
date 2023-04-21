package edu.pacific.comp55.starter;

import java.util.Calendar;
import java.util.TimeZone;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.data.PeerCordConfig;
import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;


public class Main extends Application {
	public static PeerCordClient peerCordClient;

	@Override
	public void start(Stage primaryStage) {
		try {
			System.out.println("checking logged in status");
			boolean loggedIn = peerCordClient.isLoggedIn()
					.blockOptional()
					.orElseThrow()
					.orElseGet(() -> {
						Platform.runLater(() -> {
							System.out.println("Failed to contact server");
							// todo: show relevant error screen
						});
						return false;
					});

			Parent root;
			if (loggedIn) {
				root = FXMLLoader.load(getClass().getResource("/mainScene.fxml"));
			} else {
				root = FXMLLoader.load(getClass().getResource("/loginScene.fxml"));
			}
			Scene scene = new Scene(root);
			primaryStage.setTitle("PeerCord");
			primaryStage.setScene(scene);
			primaryStage.show();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}


	public static void main(String[] args) {
		PeerCordConfig developmentConfig = PeerCordConfig.getDefault()
                .setApiHostname("http://localhost:8081");

		// todo: storedData must be stored
        PeerCordStoredData defaultData = PeerCordStoredData
                .getDefault()
                .setAccountUuid("da540213-d835-437b-9a6b-2f1de3eed568")
                .setAuthenticationToken("asdf");
		// for now, replace the above AuthenticationToken "asdf" with ZGE1NDAyMTMtZDgzNS00MzdiLTlhNmItMmYxZGUzZWVkNTY4.MTY4MjAzMzQxNg==.NGM4NGE4MDEtMDMyMS00ZDA2LWFkMDktZjE5ZmQ0MmRjZTUy
		// to test session storage (it should log in automatically)

        peerCordClient = new PeerCordClient(developmentConfig, defaultData);
        Calendar.getInstance(TimeZone.getDefault()).get(Calendar.YEAR);

		launch(args);
	}
}
