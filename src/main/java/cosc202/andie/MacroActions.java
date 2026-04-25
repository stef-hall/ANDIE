/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

import cosc202.andie.util.LanguageUtil;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.util.ResourceBundle;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author Sam
 */

/**
 * <p>
 * Actions for macro recording and playback.
 * </p>
 */
public class MacroActions {

    private static final ResourceBundle bundle = LanguageUtil.getBundle();
    private Macro macro;

    public MacroActions() {
        macro = Macro.getInstance();
    }

    /**
     * Action to start recording a macro
     */
    public class StartMacroRecordingAction extends ImageAction {

        public StartMacroRecordingAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (macro.isRecording()) {
                int option = JOptionPane.showConfirmDialog(target,
                    bundle.getString("macro.alreadyrecording"),
                    bundle.getString("macro.recording.title"),
                    JOptionPane.YES_NO_OPTION);
                if (option == JOptionPane.YES_OPTION) {
                    macro.stopRecording();
                } else {
                    return;
                }
            }

            String macroName = JOptionPane.showInputDialog(target,
                bundle.getString("macro.entername"),
                bundle.getString("macro.start.title"),
                JOptionPane.QUESTION_MESSAGE);

            if (macroName != null && !macroName.trim().isEmpty()) {
                macro.startRecording(macroName);
            }
        }
    }

    /**
     * Action to stop recording a macro
     */
    public class StopMacroRecordingAction extends ImageAction {

        public StopMacroRecordingAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (!macro.isRecording()) {
                return;
            }

            int count = macro.getRecordedOperationCount();
            macro.stopRecording();

            if (count == 0) {
                macro.clear();
                return;
            }

            // Ask to save the macro
            int option = JOptionPane.showConfirmDialog(target,
                String.format(bundle.getString("macro.saveprompt"), count),
                bundle.getString("macro.save.title"),
                JOptionPane.YES_NO_OPTION);

            if (option == JOptionPane.YES_OPTION) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setFileFilter(new FileNameExtensionFilter(
                    bundle.getString("macro.filefilter"), "ops"));
                fileChooser.setSelectedFile(new File(macro.getCurrentMacroName() + ".ops"));

                if (fileChooser.showSaveDialog(target) == JFileChooser.APPROVE_OPTION) {
                    try {
                        String filepath = fileChooser.getSelectedFile().getAbsolutePath();
                        if (!filepath.endsWith(".ops")) {
                            filepath += ".ops";
                        }
                        macro.saveMacro(filepath);
                        macro.clear();
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(target,
                            bundle.getString("macro.error.save") + ex.getMessage(),
                            bundle.getString("macro.error.title"),
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                macro.clear();
            }
        }
    }

    /**
     * Action to load and apply a macro
     */
    public class LoadAndApplyMacroAction extends ImageAction {

        public LoadAndApplyMacroAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter(
                bundle.getString("macro.filefilter"), "ops"));
            fileChooser.setDialogTitle(bundle.getString("macro.load.title"));

            if (fileChooser.showOpenDialog(target) == JFileChooser.APPROVE_OPTION) {
                try {
                    String filepath = fileChooser.getSelectedFile().getAbsolutePath();
                    java.util.List<ImageOperation> operations = macro.loadMacro(filepath);

                    if (operations.isEmpty()) {
                        return;
                    }

                    // Ask user if they want to apply the macro
                    int option = JOptionPane.showConfirmDialog(target,
                        String.format(bundle.getString("macro.applyprompt"), operations.size()),
                        bundle.getString("macro.apply.title"),
                        JOptionPane.YES_NO_OPTION);

                    if (option == JOptionPane.YES_OPTION) {
                        macro.applyMacro(operations, target.getImage());
                        target.repaint();
                        target.getParent().revalidate();
                    }
                } catch (IOException | ClassNotFoundException ex) {
                    JOptionPane.showMessageDialog(target,
                        bundle.getString("macro.error.load") + ex.getMessage(),
                        bundle.getString("macro.error.title"),
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    /**
     * Action to cancel macro recording
     */
    public class CancelMacroRecordingAction extends ImageAction {

        public CancelMacroRecordingAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (!macro.isRecording()) {
                return;
            }

            int option = JOptionPane.showConfirmDialog(target,
                bundle.getString("macro.cancelprompt"),
                bundle.getString("macro.cancel.title"),
                JOptionPane.YES_NO_OPTION);

            if (option == JOptionPane.YES_OPTION) {
                macro.stopRecording();
                macro.clear();
            }
        }
    }

    /**
     * Create the macro menu
     */
    public JMenu createMenu() {
        JMenu macroMenu = new JMenu(bundle.getString("menu.macro"));

        macroMenu.add(new JMenuItem(new StartMacroRecordingAction(
            bundle.getString("macro.start"), null,
            bundle.getString("macro.start.desc"), KeyEvent.VK_R)));
        macroMenu.add(new JMenuItem(new StopMacroRecordingAction(
            bundle.getString("macro.stop"), null,
            bundle.getString("macro.stop.desc"), KeyEvent.VK_S)));
        macroMenu.add(new JMenuItem(new CancelMacroRecordingAction(
            bundle.getString("macro.cancel"), null,
            bundle.getString("macro.cancel.desc"), KeyEvent.VK_C)));
        macroMenu.addSeparator();
        macroMenu.add(new JMenuItem(new LoadAndApplyMacroAction(
            bundle.getString("macro.load"), null,
            bundle.getString("macro.load.desc"), KeyEvent.VK_L)));

        return macroMenu;
    }
}