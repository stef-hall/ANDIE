/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

import cosc202.andie.util.LanguageUtil;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.ResourceBundle;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.text.DefaultFormatterFactory;
import javax.swing.text.NumberFormatter;

/**
 *
 * @author stefan
 */
public class JSpinnerValid extends JSpinner {
    SpinnerNumberModel model;
    
    private static final ResourceBundle bundle = LanguageUtil.getBundle();
    
    public JSpinnerValid(SpinnerNumberModel model) {
        super(model);
        this.model = model;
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
    
    public void OORerror(double min, double max){
        String range = " " + String.valueOf(min) + " - " + String.valueOf(max) + "";
        JOptionPane.showMessageDialog(null,bundle.getString("OOR.msg") + range,bundle.getString("OOR.error"),JOptionPane.WARNING_MESSAGE);
    }
    
}
