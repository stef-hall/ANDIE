package cosc202.andie;

import cosc202.andie.util.LanguageUtil;
import javax.swing.JOptionPane;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatDarkLaf;

public class StartupPopup {

    public static void chooseOptionsOnStartup() {
           
        String[] languageOptions = {"English", "Māori"};

        String languageChoice = (String) JOptionPane.showInputDialog(
                null,
                "Choose your language:",
                "ANDIE Launcher",
                JOptionPane.QUESTION_MESSAGE,
                null,
                languageOptions,
                languageOptions[0]
        );
        
        
        String[] themeOptions = {"Light", "Dark"};
                
        String themeChoice = (String) JOptionPane.showInputDialog(
                null,
                "Choose your theme:",
                "ANDIE Launcher",
                JOptionPane.QUESTION_MESSAGE,
                null,
                themeOptions,
                themeOptions[0]
        );
        
        if(languageChoice == null) {
            LanguageUtil.setLanguage("NZ", "en");
        } else if(languageChoice.equals("English")) {
            LanguageUtil.setLanguage("NZ", "en");
        } else if(languageChoice.equals("Māori")) {
            LanguageUtil.setLanguage("NZ", "mi");
        }
        
        if(themeChoice == null) {
            FlatLightLaf.setup();
        } else if(themeChoice.equals("Light")) {
            FlatLightLaf.setup();
        } else if(themeChoice.equals("Dark")) {
            FlatDarkLaf.setup();
        }
    }
}
