/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

import java.text.ParseException;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/**
 *
 * @author stefan
 */
public class JSpinnerValid extends JSpinner {
    String error_message = "Error";
    SpinnerNumberModel model;
    
    public JSpinnerValid(SpinnerNumberModel model) {
        
        super(model);
        this.model = model;
        
        
        
    }
    
    public void setError(String error_msg){
        error_message = error_msg;
    }
    
    
    @Override
    public void commitEdit() throws ParseException {
        //super.commitEdit(); // optional, if you still want the normal commit
        String input = model.getValue().toString();
        System.out.println("User typed: " + input);
    }
}
