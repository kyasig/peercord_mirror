package edu.pacific.comp55.starter;

import acm.graphics.GLabel;

public class ChatPane extends GraphicsPane{
	
	private MainApplication program; 
	GLabel chat = new GLabel("This is the chat screen", 600, 350);
	
	
	public ChatPane (MainApplication app) {
		super();
		program = app;
	}
	
	@Override
	public void showContents() {
		// TODO Auto-generated method stub
		program.add(chat);
	}

	@Override
	public void hideContents() {
		// TODO Auto-generated method stub
		
	}

}
