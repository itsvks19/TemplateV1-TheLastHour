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
public class WTExample extends Component { 

    /// This scripts is a example of how to use
    public PFile world = new PFile();

    /// Run only once
    public void start() {
        
    }

    /// Repeat every frame
    public void repeat() {
        if(Input.getKey("Play").isDown()){
        	  WTransition.goOut(new TransitionListener(){
        	       public void onFinish(){
        	       	    WorldController.loadWorld(world);
        	       }
        	  });
        }
    }

    /// Repeat every frame when component or object is disabled
    public void disabledRepeat() {
        
    }
}
