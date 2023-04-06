package edu.pacific.comp55.starter;

import acm.graphics.GLabel;
import acm.graphics.GLine;

public class ChatPane extends GraphicsPane{
	
	private MainApplication program; 
//	GLabel chat = new GLabel("This is the chat screen", 600, 350);
	private GLine chatline = new GLine(300,0,300,700);
	private GLine chatboxline = new GLine(300, 500, 1200, 500);
	
	
	public ChatPane (MainApplication app) {
		super();
		program = app;
	}
	
	@Override
	public void showContents() {
		// TODO Auto-generated method stub
//		program.add(chat);
		program.add(chatline);
		program.add(chatboxline);
	}

	@Override
	public void hideContents() {
		// TODO Auto-generated method stub
		
	}

}
