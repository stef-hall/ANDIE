package cosc202.andie;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * @author Sam
 */
public class Macro {

    private static Macro instance;
    private boolean isRecording;
    private String currentMacroName;
    private List<ImageOperation> recordedOperations;

    // Dimensions of the image at the time recording started.
    // Saved alongside the operations so playback can reject images that are too small.
    private int recordedWidth;
    private int recordedHeight;

    private Macro() {
        isRecording = false;
        currentMacroName = null;
        recordedOperations = new ArrayList<>();
        recordedWidth = 0;
        recordedHeight = 0;
    }

    public static Macro getInstance() {
        if (instance == null) {
            instance = new Macro();
        }
        return instance;
    }

    /**
     * Start recording a macro, capturing the image dimensions at record time.
     *
     * @param macroName Name of the macro
     * @param imageWidth  Width of the image being recorded on
     * @param imageHeight Height of the image being recorded on
     */
    public void startRecording(String macroName, int imageWidth, int imageHeight) {
        recordedOperations.clear();
        isRecording = true;
        currentMacroName = macroName;
        recordedWidth = imageWidth;
        recordedHeight = imageHeight;
        System.out.println("Started recording macro: " + macroName + " on " + imageWidth + "x" + imageHeight);
    }

    /** Stop recording the current macro */
    public void stopRecording() {
        isRecording = false;
        System.out.println("Stopped recording. Recorded " + recordedOperations.size() + " operations.");
    }

    /**
     * Record an operation (called by EditableImage when operations are applied)
     */
    public void recordOperation(ImageOperation operation) {
        if (isRecording && operation != null) {
            recordedOperations.add(operation);
            System.out.println("Recorded operation: " + operation.getClass().getSimpleName());
        }
    }

    public boolean isRecording() { return isRecording; }

    public int getRecordedOperationCount() { return recordedOperations.size(); }

    public int getRecordedWidth()  { return recordedWidth; }
    public int getRecordedHeight() { return recordedHeight; }

    /**
     * Save the recorded macro as an .ops file.
     * Saves a MacroData wrapper containing the operations AND the recorded dimensions.
     */
    public void saveMacro(String filepath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filepath))) {
            MacroData data = new MacroData(recordedOperations, recordedWidth, recordedHeight);
            oos.writeObject(data);
        }
    }

    /**
     * Load a macro from an .ops file.
     * Supports both the new MacroData format and the legacy bare Stack format.
     */
    @SuppressWarnings("unchecked")
    public MacroData loadMacro(String filepath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filepath))) {
            Object obj = ois.readObject();
            if (obj instanceof MacroData) {
                return (MacroData) obj;
            } else {
                Stack<ImageOperation> macroStack = (Stack<ImageOperation>) obj;
                return new MacroData(new ArrayList<>(macroStack), 0, 0);
            }
        }
    }

    /**
     * Apply a macro to an EditableImage, passing recorded dimensions for size checking.
     */
    public void applyMacro(MacroData data, EditableImage target) {
        if (target == null || data == null) {
            return;
        }
        target.applyBatch(data.operations(), data.recordedWidth(), data.recordedHeight());
    }

    public void clear() {
        recordedOperations.clear();
        currentMacroName = null;
        recordedWidth = 0;
        recordedHeight = 0;
    }

    public String getCurrentMacroName() {
        return currentMacroName != null ? currentMacroName : "";
    }

    /**
     * Serialisable container that bundles the operation list with the image
     * dimensions at record time, so size checks work correctly on playback.
     */
    public static class MacroData implements Serializable {
        private static final long serialVersionUID = 1L;
        private final List<ImageOperation> operations;
        private final int recordedWidth;
        private final int recordedHeight;

        public MacroData(List<ImageOperation> operations, int recordedWidth, int recordedHeight) {
            this.operations = new ArrayList<>(operations);
            this.recordedWidth = recordedWidth;
            this.recordedHeight = recordedHeight;
        }

        public List<ImageOperation> operations()  { return operations; }
        public int recordedWidth()                { return recordedWidth; }
        public int recordedHeight()               { return recordedHeight; }
    }
}