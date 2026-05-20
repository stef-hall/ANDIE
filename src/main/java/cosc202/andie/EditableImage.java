package cosc202.andie;

import cosc202.andie.util.LanguageUtil;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.*;
import java.io.*;
import java.awt.image.*;
import javax.imageio.*;
import javax.swing.JOptionPane;

/**
 * <p>
 * An image with a set of operations applied to it.
 * </p>
 *
 * <p>
 * The EditableImage represents an image with a series of operations applied to
 * it. It is fairly core to the ANDIE program, being the central data structure.
 * The operations are applied to a copy of the original image so that they can
 * be undone. THis is what is meant by "A Non-Destructive Image Editor" - you
 * can always undo back to the original image.
 * </p>
 *
 * <p>
 * Internally the EditableImage has two {@link BufferedImage}s - the original
 * image and the result of applying the current set of operations to it. The
 * operations themselves are stored on a {@link Stack}, with a second
 * {@link Stack} being used to allow undone operations to be redone.
 * </p>
 *
 * <p>
 * <a href="https://creativecommons.org/licenses/by-nc-sa/4.0/">CC BY-NC-SA
 * 4.0</a>
 * </p>
 *
 * @author Steven Mills
 * @version 1.0
 */
class EditableImage {
    private static final ResourceBundle bundle = LanguageUtil.getBundle();

    /**
     * The original image. This should never be altered by ANDIE.
     */
    private BufferedImage original;

    /**
     * The current image, the result of applying {@link ops} to {@link original}.
     */
    private BufferedImage current;

    /**
     * The sequence of operations currently applied to the image.
     */
    private Stack<ImageOperation> ops;

    /**
     * A memory of 'undone' operations to support 'redo'.
     */
    private Stack<ImageOperation> redoOps;

    /**
     * The file where the original image is stored.
     */
    private String imageFilename;

    /**
     * The file where the operation sequence is stored.
     */
    private String opsFilename;

    // -------------------------------------------------------------------------
    // MacroBatchOperation — internal wrapper
    // -------------------------------------------------------------------------

    /**
     * <p>
     * A wrapper that groups multiple {@link ImageOperation}s into a single
     * entry on the ops/redoOps stacks.
     * </p>
     *
     * <p>
     * This means the entire macro counts as one undo/redo step. Without this,
     * redoing the first operation of a macro would call {@link apply()} which
     * clears redoOps, losing the remaining macro operations.
     * </p>
     */
    /**
     * Thrown when a macro operation fails because the target image is too
     * small to support one or more of the recorded operations.
     */
    static class ImageTooSmallForMacroException extends RuntimeException {
        ImageTooSmallForMacroException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private static class MacroBatchOperation implements ImageOperation {
        private static final long serialVersionUID = 1L;
        private final List<ImageOperation> operations;
        private final int recordedWidth;
        private final int recordedHeight;

        MacroBatchOperation(List<ImageOperation> operations, int recordedWidth, int recordedHeight) {
            this.operations = new ArrayList<>(operations);
            this.recordedWidth = recordedWidth;
            this.recordedHeight = recordedHeight;
        }

        @Override
        public BufferedImage apply(BufferedImage input) {
            // Reject immediately if the target image is smaller than the one
            // the macro was recorded on — operations referencing pixels outside
            // the image bounds will silently fail or produce wrong results.
            if (input.getWidth() < recordedWidth || input.getHeight() < recordedHeight) {
                throw new ImageTooSmallForMacroException(
                    String.format("Macro was recorded on a %dx%d image but the current image is only %dx%d.",
                        recordedWidth, recordedHeight, input.getWidth(), input.getHeight()),
                    null);
            }

            BufferedImage result = input;
            try {
                for (ImageOperation op : operations) {
                    result = op.apply(result);
                }
            } catch (ImageTooSmallForMacroException e) {
                throw e;
            } catch (Exception e) {
                // Any other runtime failure during playback (e.g. array out of
                // bounds on a region-based op) is also reported as a size error.
                throw new ImageTooSmallForMacroException(
                    "A macro operation failed — the image may be too small for this macro.", e);
            }
            return result;
        }
    }

    // -------------------------------------------------------------------------

    /**
     * <p>
     * Create a new EditableImage.
     * </p>
     *
     * <p>
     * A new EditableImage has no image (it is a null reference), and an empty
     * stack of operations.
     * </p>
     */
    public EditableImage() {
        original = null;
        current = null;
        ops = new Stack<>();
        redoOps = new Stack<>();
        imageFilename = null;
        opsFilename = null;
    }

    /**
     * <p>
     * Check if there is an image loaded.
     * </p>
     *
     * @return True if there is an image, false otherwise.
     */
    public boolean hasImage() {
        return current != null;
    }

    /**
     * <p>
     * Make a 'deep' copy of a BufferedImage.
     * </p>
     *
     * <p>
     * Object instances in Java are accessed via references, which means that
     * assignment does not copy an object, it merely makes another reference to
     * the original. In order to make an independent copy, the {@code clone()}
     * method is generally used. {@link BufferedImage} does not implement
     * {@link Cloneable} interface, and so the {@code clone()} method is not
     * accessible.
     * </p>
     *
     * <p>
     * This method makes a cloned copy of a BufferedImage. This requires
     * knowledge of some details about the internals of the BufferedImage, but
     * essentially comes down to making a new BufferedImage made up of copies of
     * the internal parts of the input.
     * </p>
     *
     * <p>
     * This code is taken from StackOverflow:
     * <a href="https://stackoverflow.com/a/3514297">https://stackoverflow.com/a/3514297</a>
     * in response to
     * <a href="https://stackoverflow.com/questions/3514158/how-do-you-clone-a-bufferedimage">https://stackoverflow.com/questions/3514158/how-do-you-clone-a-bufferedimage</a>.
     * Code by Klark used under the CC BY-SA 2.5 license.
     * </p>
     *
     * <p>
     * Updated by MG 2025 to fix an error that occurs when copying a sub-image.
     * </p>
     *
     * <p>
     * This method (only) is released under
     * <a href="https://creativecommons.org/licenses/by-sa/2.5/">CC BY-SA
     * 2.5</a>
     * </p>
     *
     * @param bi The BufferedImage to copy.
     * @return A deep copy of the input.
     */
    private static BufferedImage deepCopy(BufferedImage bi) {
        ColorModel cm = bi.getColorModel();
        boolean isAlphaPremultiplied = cm.isAlphaPremultiplied();
        WritableRaster raster = bi.copyData(bi.getRaster().createCompatibleWritableRaster());
        return new BufferedImage(cm, raster, isAlphaPremultiplied, null);
    }

    /**
     * <p>
     * Open an image from a file.
     * </p>
     *
     * <p>
     * Opens an image from the specified file. Also tries to open a set of
     * operations from the file with <code>.ops</code> added. So if you open
     * <code>some/path/to/image.png</code>, this method will also try to read
     * the operations from <code>some/path/to/image.png.ops</code>.
     * </p>
     *
     * @param filePath The file to open the image from.
     * @throws Exception If something goes wrong.
     */
    public void open(String filePath) throws Exception {
        imageFilename = filePath;
        opsFilename = imageFilename + ".ops";
        File imageFile = new File(imageFilename);
        original = ImageIO.read(imageFile);
        current = deepCopy(original);

        try (
            FileInputStream fileIn = new FileInputStream(this.opsFilename);
            ObjectInputStream objIn = new ObjectInputStream(fileIn);
        ) {
            @SuppressWarnings("unchecked")
            Stack<ImageOperation> opsFromFile = (Stack<ImageOperation>) objIn.readObject();
            ops = opsFromFile;
            redoOps.clear();
            objIn.close();
            fileIn.close();
        } catch (Exception ex) {
            // Could be no file or something else. Carry on for now.
            ops.clear();
            redoOps.clear();
        }
        this.refresh();
    }

    public void export(String imageFilename) throws Exception {
        String extension = imageFilename.substring(1 + imageFilename.lastIndexOf(".")).toLowerCase();
        ImageIO.write(current, extension, new File(imageFilename));
    }

    public void save() throws Exception {
        if (this.opsFilename == null) {
            this.opsFilename = this.imageFilename + ".ops";
        }
        String extension = imageFilename.substring(1 + imageFilename.lastIndexOf(".")).toLowerCase();
        ImageIO.write(original, extension, new File(imageFilename));

        try (
            FileOutputStream fileOut = new FileOutputStream(this.opsFilename);
            ObjectOutputStream objOut = new ObjectOutputStream(fileOut);
        ) {
            objOut.writeObject(this.ops);
        }
    }

    public boolean checkSaved() {
        if (opsFilename == null) {
            System.out.println("opsFilename is null");
            return false;
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(opsFilename))) {
            Object saved = in.readObject();
            java.util.Stack<?> currentStack = (java.util.Stack<?>) ops;
            java.util.Stack<?> savedStack = (java.util.Stack<?>) saved;
            int SavedSize = savedStack.size();
            int CurrentSize = currentStack.size();

            if (SavedSize == CurrentSize) {
                for (int i = 0; i < CurrentSize; i++) {
                    String SavedOp = savedStack.get(i).getClass().getName();
                    String CurrentOp = currentStack.get(i).getClass().getName();
                    if (!SavedOp.equals(CurrentOp)) { return false; }
                }
                return true;
            } else { return false; }

        } catch (Exception e) {
            java.util.Stack<?> currentStack = (java.util.Stack<?>) ops;
            return currentStack.isEmpty();
        }
    }

    /**
     * <p>
     * Save an image to a specified file.
     * </p>
     *
     * @param imageFilename The file location to save the image to.
     * @throws Exception If something goes wrong.
     */
    public void saveAs(String imageFilename) throws Exception {
        this.imageFilename = imageFilename;
        this.opsFilename = imageFilename + ".ops";
        save();
    }

    /**
     * <p>
     * Apply an {@link ImageOperation} to this image.
     * </p>
     *
     * @param op The operation to apply.
     */
    public void apply(ImageOperation op) {
        try {
            Macro macro = Macro.getInstance();
            if (macro.isRecording()) {
                macro.recordOperation(op);
                System.out.println("Recording operation for macro: " + op.getClass().getSimpleName());
            }

            current = op.apply(current);
            ops.add(op);
            redoOps.clear();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, bundle.getString("no.image.msg"),
                    bundle.getString("no.image.error"), JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * <p>
     * Apply a batch of {@link ImageOperation}s as a single undoable/redoable group.
     * </p>
     *
     * <p>
     * The entire macro is wrapped in a {@link MacroBatchOperation} and pushed
     * onto the ops stack as ONE entry. This means:
     * <ul>
     *   <li>One undo step removes the whole macro at once.</li>
     *   <li>One redo step reapplies the whole macro at once.</li>
     *   <li>Redoing via {@link redo()} calls {@link apply()}, but since the
     *       entire batch is a single operation, redoOps is only cleared once
     *       and all other pending redos are preserved.</li>
     * </ul>
     * </p>
     *
     * @param operations The list of operations to apply in sequence.
     */
    /**
     * Apply a batch of operations as a single undo/redo step, with a size check.
     *
     * @param operations     The operations to apply.
     * @param recordedWidth  Width of the image when the macro was recorded (0 = skip check).
     * @param recordedHeight Height of the image when the macro was recorded (0 = skip check).
     */
    public void applyBatch(List<ImageOperation> operations, int recordedWidth, int recordedHeight) {
        if (operations == null || operations.isEmpty()) {
            return;
        }
        try {
            MacroBatchOperation batch = new MacroBatchOperation(operations, recordedWidth, recordedHeight);
            current = batch.apply(current);
            ops.add(batch);
            redoOps.clear();
        } catch (ImageTooSmallForMacroException ex) {
            JOptionPane.showMessageDialog(null,
                bundle.getString("macro.error.imagetosmall"),
                bundle.getString("macro.error.title"),
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                bundle.getString("no.image.msg"),
                bundle.getString("no.image.error"),
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * <p>
     * Undo the last {@link ImageOperation} applied to the image.
     * </p>
     */
    public void undo() {
        redoOps.push(ops.pop());
        refresh();
    }

    /**
     * <p>
     * Reapply the most recently {@link undo}ne {@link ImageOperation} to the
     * image.
     * </p>
     */
    public void redo() {
        apply(redoOps.pop());
    }

    /**
     * <p>
     * Get the current image after the operations have been applied.
     * </p>
     *
     * @return The result of applying all of the current operations to the
     * {@link original} image.
     */
    public BufferedImage getCurrentImage() {
        return current;
    }
    
    public String getCurrentFileType() {
        int lastDot = imageFilename.lastIndexOf('.');
        String result = (lastDot == -1) ? "" : imageFilename.substring(lastDot + 1);
        return result;
    }
    
    public String getCurrentFileDir() {
        return imageFilename;
    }

    public EditableImage Flatten() {
        EditableImage result = new EditableImage();
        BufferedImage src = current;
        BufferedImage rgb = new BufferedImage(
            src.getWidth(),
            src.getHeight(),
            BufferedImage.TYPE_INT_RGB
        );
        Graphics2D g = rgb.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, rgb.getWidth(), rgb.getHeight());
        g.drawImage(src, 0, 0, null);
        g.dispose();

        result.update(rgb);
        return result;
    }

    public void update(BufferedImage up) {
        current = up;
    }

    /**
     * <p>
     * Reapply the current list of operations to the original.
     * </p>
     *
     * <p>
     * While the latest version of the image is stored in {@link current}, this
     * method makes a fresh copy of the original and applies the operations to
     * it in sequence. This is useful when undoing changes to the image, or in
     * any other case where {@link current} cannot be easily incrementally
     * updated.
     * </p>
     */
    private void refresh() {
        current = deepCopy(original);
        for (ImageOperation op : ops) {
            current = op.apply(current);
        }
    }
}