package edu.pacific.comp55.starter;

import acm.graphics.GLabel;
import acm.program.GraphicsProgram;

public class SettingsPane extends GraphicsPane {
	private MainApplication program; 
	private GLabel settings = new GLabel("this is settings", 100, 100);
	
	
	public SettingsPane (MainApplication app) {
		super();
		program = app;
	}
	
	@Override
	public void showContents() {
		program.add(settings);
		// TODO Auto-generated method stub
		
	}

	@Override
	public void hideContents() {
		// TODO Auto-generated method stub
		
	}


	
}
