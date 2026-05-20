package cosc202.andie;

import cosc202.andie.util.LanguageUtil;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.*;
import java.io.*;
import java.awt.image.*;
import javax.imageio.*;
import javax.swing.JOptionPane;

class EditableImage {
    private static final ResourceBundle bundle = LanguageUtil.getBundle();

    private BufferedImage original;
    private BufferedImage current;
    private Stack<ImageOperation> ops;
    private Stack<ImageOperation> redoOps;
    private String imageFilename;
    private String opsFilename;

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
            BufferedImage result = input;
            for (ImageOperation op : operations) {
                try {
                    result = op.apply(result);
                } catch (Exception e) {
                    if (op instanceof DrawLine ||
                        op instanceof DrawRectangle ||
                        op instanceof DrawEllipse ||
                        op instanceof CropAction) {
                        throw new ImageTooSmallForMacroException(
                            "A draw or crop operation failed — the image may be too small for this macro.", e);
                    }
                    // For all other operations, skip silently
                }
            }
            return result;
        }
    }

    public EditableImage() {
        original = null;
        current = null;
        ops = new Stack<>();
        redoOps = new Stack<>();
        imageFilename = null;
        opsFilename = null;
    }

    public boolean hasImage() {
        return current != null;
    }

    private static BufferedImage deepCopy(BufferedImage bi) {
        ColorModel cm = bi.getColorModel();
        boolean isAlphaPremultiplied = cm.isAlphaPremultiplied();
        WritableRaster raster = bi.copyData(bi.getRaster().createCompatibleWritableRaster());
        return new BufferedImage(cm, raster, isAlphaPremultiplied, null);
    }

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

    public void saveAs(String imageFilename) throws Exception {
        this.imageFilename = imageFilename;
        this.opsFilename = imageFilename + ".ops";
        save();
    }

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

    public void undo() {
        redoOps.push(ops.pop());
        refresh();
    }

    public void redo() {
        apply(redoOps.pop());
    }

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

    private void refresh() {
        current = deepCopy(original);
        for (ImageOperation op : ops) {
            current = op.apply(current);
        }
    }
}