package edu.pacific.comp55.starter;

import acm.graphics.GCanvas;
import acm.graphics.GLabel;

import javax.swing.*;//for text field


public class MainApplication extends GraphicsApplication {
	public static final int WINDOW_WIDTH = 1200;
	public static final int WINDOW_HEIGHT = 700;
	public static final String MUSIC_FOLDER = "sounds";
	private static final String[] SOUND_FILES = { "r2d2.mp3", "somethinlikethis.mp3" };

	//Panels
	private SomePane somePane;
	private MenuPane menu;
	private LoginPane login;
	private ChatPane chat;
	private SettingsPane settings;
	
	//Variables for text field
	private GCanvas canvas;
	private JTextField username;
	private JTextField password;
	private int count;
	
	public void init() {
		setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
	}

	public void run() {
		System.out.println("Hello, world!");
		somePane = new SomePane(this);
		menu = new MenuPane(this);
		login = new LoginPane(this);
		chat = new ChatPane(this);
		settings = new SettingsPane(this);
		setupInteractions();
//		switchToLogin();
		switchToSettings();
	}
	
	public void switchToLogin() {
		playRandomSound();
		count++;
		//username and password
		canvas = getGCanvas();
		username  = new JTextField("Enter username");
		username.setBounds(WINDOW_WIDTH/3, 350, WINDOW_WIDTH/3, WINDOW_HEIGHT/15);
		password  = new JTextField("Enter password");
		password.setBounds(WINDOW_WIDTH/3, 400, WINDOW_WIDTH/3, WINDOW_HEIGHT/15);
		//signup
		switchToScreen(login);
		canvas.add(username);
		canvas.add(password);
		
	}
	
	public void switchToSettings() {
		playRandomSound();
		count++;
		switchToScreen(settings);
	}

	public void switchToMenu() {
		playRandomSound();
		count++;
		switchToScreen(menu);
	}

	public void switchToSome() {
		playRandomSound();
		switchToScreen(somePane);
	}

	public void switchToChat() {
		canvas.remove(password);
		canvas.remove(username);
		switchToScreen(chat);
	}
	
	private void playRandomSound() {
		AudioPlayer audio = AudioPlayer.getInstance();
		audio.playSound(MUSIC_FOLDER, SOUND_FILES[count % SOUND_FILES.length]);
	}
	
	public static void main(String[] args) {
		new MainApplication().start();
	}
}
