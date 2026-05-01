/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosc202.andie;

import cosc202.andie.util.LanguageUtil;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.prefs.Preferences;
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
    private static final int MAX_RECENT_MACROS = 5;
    private static final String RECENT_MACRO_PREF_KEY = "recentMacro_";
    private static final Preferences prefs = Preferences.userNodeForPackage(MacroActions.class);

    private Macro macro;

    public MacroActions() {
        macro = Macro.getInstance();
    }

    /**
     * Load the list of recently used macro file paths from persistent preferences.
     */
    private List<String> loadRecentMacros() {
        List<String> recent = new ArrayList<>();
        for (int i = 0; i < MAX_RECENT_MACROS; i++) {
            String path = prefs.get(RECENT_MACRO_PREF_KEY + i, null);
            if (path != null && new File(path).exists()) {
                recent.add(path);
            }
        }
        return recent;
    }

    /**
     * Persist the list of recently used macro file paths.
     */
    private void saveRecentMacros(List<String> recent) {
        // Clear old entries first
        for (int i = 0; i < MAX_RECENT_MACROS; i++) {
            prefs.remove(RECENT_MACRO_PREF_KEY + i);
        }
        for (int i = 0; i < Math.min(recent.size(), MAX_RECENT_MACROS); i++) {
            prefs.put(RECENT_MACRO_PREF_KEY + i, recent.get(i));
        }
    }

    /**
     * Add a file path to the top of the recent macros list, removing duplicates
     * and capping the list at {@code MAX_RECENT_MACROS} entries.
     */
    private void addToRecentMacros(String filepath) {
        List<String> recent = loadRecentMacros();
        recent.remove(filepath);         
        recent.add(0, filepath);        
        if (recent.size() > MAX_RECENT_MACROS) {
            recent = recent.subList(0, MAX_RECENT_MACROS);
        }
        saveRecentMacros(recent);
    }

    /**
     * Load a macro from {@code filepath}, ask the user whether to apply it, and
     * (if confirmed) apply it to the current image.  Also updates the recent list.
     *
     * @param filepath absolute path to the {@code .ops} file
     * @param parent   component to use as the dialog parent
     */
    private void loadAndApply(String filepath, Component parent) {
        try {
            Macro.MacroData data = macro.loadMacro(filepath);

            if (data.operations().isEmpty()) {
                return;
            }

            int option = JOptionPane.showConfirmDialog(parent,
                String.format(bundle.getString("macro.applyprompt"), data.operations().size()),
                bundle.getString("macro.apply.title"),
                JOptionPane.YES_NO_OPTION);

            if (option == JOptionPane.YES_OPTION) {
                macro.applyMacro(data, target().getImage());
                target().repaint();
                target().getParent().revalidate();
                addToRecentMacros(filepath);
            }
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(parent,
                bundle.getString("macro.error.load") + ex.getMessage(),
                bundle.getString("macro.error.title"),
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Convenience accessor — returns the shared {@link ImagePanel} target that
     * all inner {@link ImageAction}s also use.  We need it in non-inner-class
     * helper code above, so we delegate through a temporary action instance.
     */
    private ImagePanel target() {
        // ImageAction.target is a static field shared across all instances.
        return ImageAction.target;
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
                java.awt.image.BufferedImage img = target.getImage().getCurrentImage();
                int w = (img != null) ? img.getWidth() : 0;
                int h = (img != null) ? img.getHeight() : 0;
                macro.startRecording(macroName, w, h);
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
                        addToRecentMacros(filepath); 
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
     * Action to load and apply a macro — shows a picker dialog that lists
     * recently used macros AND provides a Browse button for finding new ones.
     */
    public class LoadAndApplyMacroAction extends ImageAction {

        public LoadAndApplyMacroAction(String name, ImageIcon icon, String desc, Integer mnemonic) {
            super(name, icon, desc, mnemonic);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            List<String> recentMacros = loadRecentMacros();

            if (recentMacros.isEmpty()) {                browseAndApply();
                return;
            }
            JDialog dialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(target),
                bundle.getString("macro.load.title"),
                true);
            dialog.setLayout(new BorderLayout(8, 8));

            //Header label
            JLabel header = new JLabel(bundle.getString("macro.recent.header"));
            header.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));
            dialog.add(header, BorderLayout.NORTH);

            //Recent macros list
            DefaultListModel<String> listModel = new DefaultListModel<>();
            for (String path : recentMacros) {
                listModel.addElement(path);
            }

            JList<String> recentList = new JList<>(listModel);
            recentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            recentList.setSelectedIndex(0);

            // Show only the file name in the cell but keep the full path for use
            recentList.setCellRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    String full = (String) value;
                    setText(new File(full).getName());
                    setToolTipText(full);
                    return this;
                }
            });

            JScrollPane scrollPane = new JScrollPane(recentList);
            scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            scrollPane.setPreferredSize(new Dimension(380, 130));
            dialog.add(scrollPane, BorderLayout.CENTER);

            // --- Button row ---
            JButton applyBtn  = new JButton(bundle.getString("macro.recent.apply"));
            JButton browseBtn = new JButton(bundle.getString("macro.recent.browse"));
            JButton cancelBtn = new JButton(bundle.getString("macro.recent.cancel"));

            // Apply selected recent macro
            applyBtn.addActionListener(ae -> {
                String selected = recentList.getSelectedValue();
                if (selected != null) {
                    dialog.dispose();
                    loadAndApply(selected, target);
                }
            });

            // Open system file chooser for a new macro
            browseBtn.addActionListener(ae -> {
                dialog.dispose();
                browseAndApply();
            });

            cancelBtn.addActionListener(ae -> dialog.dispose());

            // Double-click on list item applies immediately
            recentList.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent me) {
                    if (me.getClickCount() == 2) {
                        applyBtn.doClick();
                    }
                }
            });

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            btnPanel.setBorder(BorderFactory.createEmptyBorder(4, 10, 10, 10));
            btnPanel.add(browseBtn);
            btnPanel.add(applyBtn);
            btnPanel.add(cancelBtn);
            dialog.add(btnPanel, BorderLayout.SOUTH);

            dialog.getRootPane().setDefaultButton(applyBtn);
            dialog.pack();
            dialog.setLocationRelativeTo(target);
            dialog.setVisible(true);
        }

        /**
         * Open a standard file chooser so the user can locate any {@code .ops}
         * file, then apply it.
         */
        private void browseAndApply() {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter(
                bundle.getString("macro.filefilter"), "ops"));
            fileChooser.setDialogTitle(bundle.getString("macro.load.title"));

            if (fileChooser.showOpenDialog(target) == JFileChooser.APPROVE_OPTION) {
                String filepath = fileChooser.getSelectedFile().getAbsolutePath();
                loadAndApply(filepath, target);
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
        macroMenu.add(createApplyMacroMenu());

        return macroMenu;
    }

    /**
     * Creates an "Apply Macro ▶" submenu whose arrow expands to show
     * "Browse..." and a "Recent Macros ▶" sub-submenu, matching the
     * style of other split-arrow menus in the app.
     */
    private JMenu createApplyMacroMenu() {
        JMenu applyMenu = new JMenu(bundle.getString("macro.apply.label"));

        JMenuItem browseItem = new JMenuItem(bundle.getString("macro.recent.browse"));
        browseItem.setMnemonic(KeyEvent.VK_B);
        browseItem.addActionListener(ae -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter(
                bundle.getString("macro.filefilter"), "ops"));
            fileChooser.setDialogTitle(bundle.getString("macro.load.title"));
            if (fileChooser.showOpenDialog(target()) == JFileChooser.APPROVE_OPTION) {
                loadAndApply(fileChooser.getSelectedFile().getAbsolutePath(), target());
            }
        });
        applyMenu.add(browseItem);

        JMenu recentMenu = new JMenu(bundle.getString("macro.recent.submenu"));
        List<String> recentMacros = loadRecentMacros();

        if (recentMacros.isEmpty()) {
            JMenuItem noneItem = new JMenuItem(bundle.getString("macro.recent.none"));
            noneItem.setEnabled(false);
            recentMenu.add(noneItem);
        } else {
            for (String path : recentMacros) {
                JMenuItem item = new JMenuItem(new File(path).getName());
                item.setToolTipText(path);
                item.addActionListener(ae -> loadAndApply(path, target()));
                recentMenu.add(item);
            }
        }

        applyMenu.add(recentMenu);
        return applyMenu;
    }
}