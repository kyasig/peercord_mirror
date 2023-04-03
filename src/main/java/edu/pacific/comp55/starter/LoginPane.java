package edu.pacific.comp55.starter;


import acm.graphics.*;

import java.awt.Color;
import java.awt.event.MouseEvent;

import javax.swing.*;//for text field


public class LoginPane extends GraphicsPane{
	private MainApplication program; 
	private String Font = "Futura";
	private GLabel login;
	private GLabel peercord;
	private GButton loginButton;
	private GButton signupButton;
	
	public LoginPane (MainApplication app) { //constructor
		super();
		program = app;
		login = new GLabel("Login", 500, 250);
		login.setFont(Font+"-75");
		peercord = new GLabel("PeerCord", 390, 150);
		peercord.setFont(Font+"-100");
		peercord.setColor(Color.DARK_GRAY);
		loginButton = new GButton("LOGIN", 700, 460, 100, 50);
		loginButton.setFillColor(Color.gray);
		signupButton = new GButton("Sign Up", 400, 460, 100, 50);
		signupButton.setFillColor(Color.LIGHT_GRAY);
	}
	
	
	@Override
	public void showContents() {
		// TODO Auto-generated method stub
		program.add(login);
		program.add(peercord);
		program.add(loginButton);
		program.add(signupButton);
	}

	@Override
	public void hideContents() {
		// TODO Auto-generated method stub
		program.remove(login);
		program.remove(peercord);
		program.remove(loginButton);
		program.remove(signupButton);
	}
	
	@Override
	public void mouseClicked(MouseEvent e) {
		GObject obj = program.getElementAt(e.getX(), e.getY());
		if (obj == loginButton) {
			program.switchToChat();
		}
	}
	


}
