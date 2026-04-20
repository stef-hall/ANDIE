/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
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
                    "A macro is already recording. Stop it and start a new one?",
                    "Macro Recording", JOptionPane.YES_NO_OPTION);
                if (option == JOptionPane.YES_OPTION) {
                    macro.stopRecording();
                } else {
                    return;
                }
            }
            
            String macroName = JOptionPane.showInputDialog(target, 
                "Enter macro name:", "Start Macro Recording", 
                JOptionPane.QUESTION_MESSAGE);
            
            if (macroName != null && !macroName.trim().isEmpty()) {
                macro.startRecording(macroName);
                JOptionPane.showMessageDialog(target, 
                    "Recording macro: " + macroName + "\n" +
                    "Apply filters as normal - they will be recorded.\n" +
                    "Use 'Stop Recording' when finished.", 
                    "Macro Recording", JOptionPane.INFORMATION_MESSAGE);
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
                JOptionPane.showMessageDialog(target, 
                    "No macro is currently recording.", 
                    "Macro Recording", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            int count = macro.getRecordedOperationCount();
            macro.stopRecording();
            
            if (count == 0) {
                JOptionPane.showMessageDialog(target, 
                    "No operations were recorded. Macro not saved.", 
                    "Macro Recording", JOptionPane.WARNING_MESSAGE);
                macro.clear();
                return;
            }
            
            // Ask to save the macro
            int option = JOptionPane.showConfirmDialog(target, 
                "Macro recorded with " + count + " operations.\nSave macro?",
                "Save Macro", JOptionPane.YES_NO_OPTION);
            
            if (option == JOptionPane.YES_OPTION) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setFileFilter(new FileNameExtensionFilter("ANDIE Operation Files", "ops"));
                fileChooser.setSelectedFile(new File(macro.getCurrentMacroName() + ".ops"));
                
                if (fileChooser.showSaveDialog(target) == JFileChooser.APPROVE_OPTION) {
                    try {
                        String filepath = fileChooser.getSelectedFile().getAbsolutePath();
                        if (!filepath.endsWith(".ops")) {
                            filepath += ".ops";
                        }
                        macro.saveMacro(filepath);
                        JOptionPane.showMessageDialog(target, 
                            "Macro saved successfully to:\n" + filepath, 
                            "Macro Saved", JOptionPane.INFORMATION_MESSAGE);
                        macro.clear();
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(target, 
                            "Error saving macro: " + ex.getMessage(), 
                            "Error", JOptionPane.ERROR_MESSAGE);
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
            fileChooser.setFileFilter(new FileNameExtensionFilter("ANDIE Operation Files", "ops"));
            fileChooser.setDialogTitle("Load Macro");
            
            if (fileChooser.showOpenDialog(target) == JFileChooser.APPROVE_OPTION) {
                try {
                    String filepath = fileChooser.getSelectedFile().getAbsolutePath();
                    java.util.List<ImageOperation> operations = macro.loadMacro(filepath);
                    
                    if (operations.isEmpty()) {
                        JOptionPane.showMessageDialog(target, 
                            "The macro file contains no operations.", 
                            "Empty Macro", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    // Ask user if they want to apply the macro
                    int option = JOptionPane.showConfirmDialog(target, 
                        "Loaded macro with " + operations.size() + " operations.\n" +
                        "Apply to current image?\n\n" +
                        "Note: This will add to the existing operation history\n" +
                        "and can be undone with Ctrl+Z.",
                        "Apply Macro", JOptionPane.YES_NO_OPTION);
                    
                    if (option == JOptionPane.YES_OPTION) {
                        macro.applyMacro(operations, target.getImage());
                        target.repaint();
                        target.getParent().revalidate();
                        
                        JOptionPane.showMessageDialog(target, 
                            "Macro applied successfully!\n" +
                            "Use Undo (Ctrl+Z) to revert if needed.", 
                            "Macro Applied", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (IOException | ClassNotFoundException ex) {
                    JOptionPane.showMessageDialog(target, 
                        "Error loading macro: " + ex.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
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
                JOptionPane.showMessageDialog(target, 
                    "No macro is currently recording.", 
                    "Macro Recording", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            int option = JOptionPane.showConfirmDialog(target, 
                "Cancel macro recording? All recorded operations will be lost.",
                "Cancel Recording", JOptionPane.YES_NO_OPTION);
            
            if (option == JOptionPane.YES_OPTION) {
                macro.stopRecording();
                macro.clear();
                JOptionPane.showMessageDialog(target, 
                    "Macro recording cancelled.", 
                    "Recording Cancelled", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    /**
     * Create the macro menu
     */
    public JMenu createMenu() {
        JMenu macroMenu = new JMenu("Macro");
        
        // Add recording controls
        macroMenu.add(new JMenuItem(new StartMacroRecordingAction(
            "Start Recording", null, "Start recording a new macro", KeyEvent.VK_R)));
        macroMenu.add(new JMenuItem(new StopMacroRecordingAction(
            "Stop Recording", null, "Stop recording the current macro", KeyEvent.VK_S)));
        macroMenu.add(new JMenuItem(new CancelMacroRecordingAction(
            "Cancel Recording", null, "Cancel macro recording", KeyEvent.VK_C)));
        macroMenu.addSeparator();
        
        // Add macro application
        macroMenu.add(new JMenuItem(new LoadAndApplyMacroAction(
            "Load and Apply Macro", null, "Load a macro file and apply to current image", KeyEvent.VK_L)));
        
        return macroMenu;
    }
}
