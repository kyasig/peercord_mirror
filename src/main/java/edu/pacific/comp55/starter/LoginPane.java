package edu.pacific.comp55.starter;

import acm.graphics.GLabel;

public class LoginPane extends GraphicsPane {
	private MainApplication program; 
	
	private GLabel login;
	
	public LoginPane (MainApplication app) { //constructor
		super();
		program = app;
		login = new GLabel("Login", 600, 100);
		login.setFont("Futura-100");
		
	}
	
	@Override
	public void showContents() {
		// TODO Auto-generated method stub
		program.add(login);
		
	}

	@Override
	public void hideContents() {
		// TODO Auto-generated method stub
		program.remove(login);
	}

}
