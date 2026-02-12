package JAVARuntime;

// Useful imports
import java.util.*;
import java.text.*;
import java.net.*;
import java.math.*;
import java.io.*;
import java.nio.*;

/**
 * @Author 
*/
public class WTransition extends Component { 

    /// Script Properties Configurations (Optional)
    public String getComponentMenu(){ return "WorldTransition"; }
    public Color getComponentColor(){ return new Color(231, 76, 60); }

    public float timer = 2.0f;
    private static float currentTime;
    private UIImage image;
    private static boolean running = false;
    private static boolean inOut = false;
    private static TransitionListener tl;

    /// Run only once
    public void start() {
        image = (UIImage) myObject.findComponent("uiimage");
        tl = null;
        running = true;
        inOut = false;
        currentTime = 0;
        image.getColor().setFloatAlpha(1.0f);
    }

    /// Repeat every frame
    public void repeat() {
        if(running){
        	 currentTime += Math.bySecond(1);
        	 float percent = currentTime/timer;
        	  
        	 if(inOut){
        	  	 /// Out
        	     image.getColor().setFloatAlpha(percent);
        	 } else {
        	  	 /// In
        	     image.getColor().setFloatAlpha(1.0f - percent);  
        	 }
        	 
        	 if(currentTime >= timer){
        	 	  running = false;
        	    currentTime = 0;
        	    
        	    if(inOut){
        	  	   /// Out
        	       image.getColor().setFloatAlpha(1);
        	    } else {
        	  	   /// In
        	       image.getColor().setFloatAlpha(0);  
        	    }
        	    
         	    if(tl != null){
     	    	  	 tl.onFinish();
        	    }
        	 }	
       }
    }

    public static void goOut(TransitionListener l){
    	 tl = l;
    	 currentTime = 0;
    	 inOut = true;
    	 running = true;
    }
    
    public static void goIn(TransitionListener l){
    	 tl = l;
    	 currentTime = 0;
    	 inOut = false;
    	 running = true;
    }

}
