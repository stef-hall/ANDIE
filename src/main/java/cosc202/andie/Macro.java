/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 *
 * @author Sam
 */

/**
 * <p>
 * Manages macro recording and playback using ANDIE's existing operation system.
 * </p>
 *
 * <p>
 * Macros are saved as .ops files containing a sequence of ImageOperations that
 * can be applied to any image.
 * </p>
 */
public class Macro {

    private static Macro instance;
    private boolean isRecording;
    private String currentMacroName;
    private List<ImageOperation> recordedOperations;

    private Macro() {
        isRecording = false;
        currentMacroName = null;
        recordedOperations = new ArrayList<>();
    }

    public static Macro getInstance() {
        if (instance == null) {
            instance = new Macro();
        }
        return instance;
    }

    /**
     * Start recording a macro
     *
     * @param macroName Name of the macro
     */
    public void startRecording(String macroName) {
        recordedOperations.clear();
        isRecording = true;
        currentMacroName = macroName;
        System.out.println("Started recording macro: " + macroName);
    }

    /**
     * Stop recording the current macro
     */
    public void stopRecording() {
        isRecording = false;
        System.out.println("Stopped recording. Recorded " + recordedOperations.size() + " operations.");
    }

    /**
     * Record an operation (called by EditableImage when operations are applied)
     *
     * @param operation The operation being applied
     */
    public void recordOperation(ImageOperation operation) {
        if (isRecording && operation != null) {
            recordedOperations.add(operation);
            System.out.println("Recorded operation: " + operation.getClass().getSimpleName());
        }
    }

    /**
     * Check if currently recording
     */
    public boolean isRecording() {
        return isRecording;
    }

    /**
     * Get the number of recorded operations
     */
    public int getRecordedOperationCount() {
        return recordedOperations.size();
    }

    /**
     * Save the recorded macro as an .ops file
     */
    public void saveMacro(String filepath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filepath))) {
            // Save as a Stack to maintain compatibility with EditableImage
            Stack<ImageOperation> macroStack = new Stack<>();
            macroStack.addAll(recordedOperations);
            oos.writeObject(macroStack);
        }
    }

    /**
     * Load a macro from an .ops file
     */
    @SuppressWarnings("unchecked")
    public List<ImageOperation> loadMacro(String filepath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filepath))) {
            Stack<ImageOperation> macroStack = (Stack<ImageOperation>) ois.readObject();
            return new ArrayList<>(macroStack);
        }
    }

    /**
     * Apply a macro to an EditableImage
     *
     * @param operations List of operations to apply
     * @param target     The image to apply to
     */
    public void applyMacro(List<ImageOperation> operations, EditableImage target) {
        if (target == null || operations == null) {
            return;
        }
        target.applyBatch(operations);
    }

    /**
     * Clear recorded operations and reset macro name
     */
    public void clear() {
        recordedOperations.clear();
        currentMacroName = null;
    }

    /**
     * Get the current macro name, or an empty string if none has been set.
     * Guarding against null here prevents "null.ops" appearing in save dialogs.
     */
    public String getCurrentMacroName() {
        return currentMacroName != null ? currentMacroName : "";
    }
}