package edu.pacific.comp55.starter;

import acm.graphics.GCanvas;

import javax.swing.*;//for text field


public class MainApplication extends GraphicsApplication {
	public static final int WINDOW_WIDTH = 1200;
	public static final int WINDOW_HEIGHT = 700;
	public static final String MUSIC_FOLDER = "sounds";
	private static final String[] SOUND_FILES = { "r2d2.mp3", "somethinlikethis.mp3" };

	private SomePane somePane;
	private MenuPane menu;
	private LoginPane login;
	private GCanvas canvas;
	private JTextField username;
	private int count;

	public void init() {
		setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
	}

	public void run() {
		System.out.println("Hello, world!");
		somePane = new SomePane(this);
		menu = new MenuPane(this);
		login = new LoginPane(this);
		setupInteractions();
		switchToLogin();
	}
	
	public void switchToLogin() {
		playRandomSound();
		count++;
		canvas = getGCanvas();
		username  = new JTextField("Enter username");
		username.setBounds(WINDOW_WIDTH/3, 350, WINDOW_WIDTH/3, WINDOW_HEIGHT/15);
		switchToScreen(login);
		canvas.add(username);
		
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

	private void playRandomSound() {
		AudioPlayer audio = AudioPlayer.getInstance();
		audio.playSound(MUSIC_FOLDER, SOUND_FILES[count % SOUND_FILES.length]);
	}
	
	public static void main(String[] args) {
		new MainApplication().start();
	}
}
