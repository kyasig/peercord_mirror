package edu.pacific.comp55.starter;


import acm.graphics.*;

import java.awt.event.MouseEvent;




public class LoginPane extends GraphicsPane{
	private MainApplication program; 
	private String Font = "Futura";

	
	private GLabel login;
	private GLabel peercord;
//	private GTextField username;
//	private GTextField password;
	
	public LoginPane (MainApplication app) { //constructor
		super();
		program = app;
		login = new GLabel("Login", 500, 250);
		login.setFont(Font+"-75");
		peercord = new GLabel("PeerCord", 390, 150);
		peercord.setFont(Font+"-100");
		
//		JTextField username = new JTextField("Enter username");
//        username.setBounds(50, 50, 200, 30);
        
//        JTextField password = new JTextField("Enter password");
//        username.setBounds(50, 50, 200, 30);
		
	}
	
	
	@Override
	public void showContents() {
		// TODO Auto-generated method stub
		program.add(login);
		program.add(peercord);
//		program.add(username);
		
	}

	@Override
	public void hideContents() {
		// TODO Auto-generated method stub
		program.remove(login);
		program.remove(peercord);
	}
	
	@Override
	public void mouseClicked(MouseEvent e) {
		System.out.print("mouse clicked");
	}


}
