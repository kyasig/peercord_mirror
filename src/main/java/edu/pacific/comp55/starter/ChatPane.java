package edu.pacific.comp55.starter;

import java.awt.Color;

import acm.graphics.GLabel;
import acm.graphics.GLine;

public class ChatPane extends GraphicsPane{
	
	private MainApplication program; 
//	GLabel chat = new GLabel("This is the chat screen", 600, 350);
	private GLine chatline = new GLine(300,0,300,700);
	private GLine chatboxline = new GLine(300, 500, 1200, 500);
	private GLine settingline = new GLine(300, 100, 1200, 100);
	private GButton settings = new GButton("SETTINGS", 1100, 25, 75, 50);
	
	
	public ChatPane (MainApplication app) {
		super();
		program = app;
	}
	
	@Override
	public void showContents() {
		// TODO Auto-generated method stub
		settings.setFillColor(Color.DARK_GRAY);
		settings.setFontSizeColor("Futura-12", Color.white);
//		program.add(chat);
		program.add(chatline);
		program.add(chatboxline);
		program.add(settingline);
		program.add(settings);
	}

	@Override
	public void hideContents() {
		// TODO Auto-generated method stub
		
	}

}
