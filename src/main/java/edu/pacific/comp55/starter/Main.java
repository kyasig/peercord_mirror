package edu.pacific.comp55.starter;

import java.util.Calendar;
import java.util.TimeZone;

import edu.pacific.comp55.peercord.http.api.application.PeerCordClient;
import edu.pacific.comp55.peercord.http.api.data.PeerCordConfig;
import edu.pacific.comp55.peercord.http.api.data.PeerCordStoredData;
import javafx.application.Application;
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
			Parent root = FXMLLoader.load(getClass().getResource("/loginScene.fxml"));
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
        PeerCordStoredData defaultData = PeerCordStoredData
                .getDefault()
                .setAccountUuid("15209140-1961-4dcd-8b7f-5b7d7e41c675")
                .setAuthenticationToken("MTUyMDkxNDAtMTk2MS00ZGNkLThiN2YtNWI3ZDdlNDFjNjc1.MTY3Nzg5MTAwNA==.MDhmNDEwZDUtZjc0OS00NmVjLTliZDItODUyMzE0MmZjNjQw");
        peerCordClient = new PeerCordClient(developmentConfig, defaultData);
        Calendar.getInstance(TimeZone.getDefault()).get(Calendar.YEAR);
        System.out.println("checking logged in status");
        
        
		launch(args);
	}
}
