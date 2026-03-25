/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import javax.swing.JFormattedTextField;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.text.DefaultFormatterFactory;
import javax.swing.text.NumberFormatter;

/**
 *
 * @author stefan
 */
public class JSpinnerValid extends JSpinner {
    
    public JSpinnerValid(SpinnerNumberModel model) {
        super(model);
        AddValidation();
    }
    
    private void AddValidation() {
        JFormattedTextField tf = ((DefaultEditor) getEditor()).getTextField();
        NumberFormat format = DecimalFormat.getInstance();
        NumberFormatter formatter = new NumberFormatter(format);
        formatter.setValueClass(Double.class);     // Allows only Doubles
        formatter.setAllowsInvalid(false);         // Doesnt allow text
        formatter.setCommitsOnValidEdit(true); 
        tf.setFormatterFactory(new DefaultFormatterFactory(formatter));
    }
    
}
