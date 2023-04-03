package edu.pacific.comp55.starter;


import acm.graphics.*;

import java.awt.event.MouseEvent;

import javax.swing.*;//for text field


public class LoginPane extends GraphicsPane{
	private MainApplication program; 
	private String Font = "Futura";
	private GLabel login;
	private GLabel peercord;
	
	public LoginPane (MainApplication app) { //constructor
		super();
		program = app;
		login = new GLabel("Login", 500, 250);
		login.setFont(Font+"-75");
		peercord = new GLabel("PeerCord", 390, 150);
		peercord.setFont(Font+"-100");
	}
	
	
	@Override
	public void showContents() {
		// TODO Auto-generated method stub
		program.add(login);
		program.add(peercord);
	}

	@Override
	public void hideContents() {
		// TODO Auto-generated method stub
		program.remove(login);
		program.remove(peercord);
	}
	
	@Override
	public void mouseClicked(MouseEvent e) {
		
	}


}
