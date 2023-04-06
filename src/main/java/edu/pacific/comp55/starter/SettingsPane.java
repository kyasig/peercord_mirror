package edu.pacific.comp55.starter;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;

import acm.graphics.GCompound;
import acm.graphics.GLabel;
import acm.graphics.GObject;
import acm.program.GraphicsProgram;
import acm.util.*;
import javax.swing.Timer;

public class SettingsPane extends GraphicsPane implements ActionListener {
	private MainApplication program; 
	private GLabel settings = new GLabel("this is settings", 100, 100);
	
	
	//copied
	private static final int PANEL_WIDTH = 200;
    private static final int ANIMATION_DELAY = 20;
    private static final int ANIMATION_STEP = 5;
    private GCompound panel;
    private GButton button = new GButton("Show/Hide Panel", 150, 150, 50, 50);
    private boolean panelVisible = false;
	
	
	
	public SettingsPane (MainApplication app) {
		super();
		program = app;
	}
	
	@Override
	public void showContents() {
		program.add(settings);
		program.add(button);
		program.add(panel, program.getWidth(), 0);
		// TODO Auto-generated method stub
		
	}

	@Override
	public void hideContents() {
		// TODO Auto-generated method stub
		
	}
	
	@Override
	public void mousePressed(MouseEvent e) {
		GObject obj = program.getElementAt(e.getX(), e.getY());
		if (obj == button) {
			if (panelVisible) {
                hidePanel();
            } else {
                showPanel();
            }
		}
	}
	
	
    public void actionPerformed(ActionEvent e) {
        // toggle the panel's visibility
        if (panelVisible) {
            hidePanel();
        } else {
            showPanel();
        }
    }
    
    private GCompound createPanel() {
        // create a new GCompound object to hold the panel contents
        GCompound panel = new GCompound();
        
        // add components to the panel (e.g. buttons, labels, etc.)
        // ...
        
        // return the panel
        return panel;
    }
    
    private void showPanel() {
        // animate the panel sliding in from the right
        animatePanel(panel, program.getWidth() - PANEL_WIDTH);
        panelVisible = true;
    }
    
    private void hidePanel() {
        // animate the panel sliding out to the right
        animatePanel(panel, program.getWidth());
        panelVisible = false;
    }
    
    private void animatePanel(GCompound panel, double targetX) {
        // create a new GTimer object to control the animation
        Timer timer = new Timer(ANIMATION_DELAY, this);
        
        // set the initial position of the panel
//        double x = panel.getX();
//        double y = panel.getY();
        
        // start the timer and animate the panel
        timer.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
            	double x = panel.getX();
                double y = panel.getY();
                if (x > targetX) {
                    // slide the panel to the left
                    x -= ANIMATION_STEP;
                    panel.setLocation(x, y);
                } else {
                    // stop the animation
                    timer.stop();
                }
            }
        });
        timer.start();
    }


	
}
