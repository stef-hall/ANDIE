package cosc202.andie;

import cosc202.andie.util.LanguageUtil;
import javax.swing.JOptionPane;

public class StartupPopup {

    public static void chooseLanguageOnStartup() {
        String[] options = {"English", "Māori"};

        String choice = (String) JOptionPane.showInputDialog(
                null,
                "Choose your language:",
                "ANDIE Launcher",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );
        
        if (choice == null) {
            LanguageUtil.setLanguage("NZ", "en");
        } else if (choice.equals("English")) {
            LanguageUtil.setLanguage("NZ", "eg");
        } else if (choice.equals("Māori")) {
            LanguageUtil.setLanguage("NZ", "mi");
        }
    }
}
