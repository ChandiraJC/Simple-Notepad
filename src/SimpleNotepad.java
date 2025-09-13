import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.*;

public class SimpleNotepad extends JFrame {

    private JTextArea textArea;
    private JFileChooser fileChooser;
    private JLabel statusBar;
    private JMenuItem printItem;

    public SimpleNotepad() {
        setTitle("Simple Notepad");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Add text area
        textArea = new JTextArea();
        textArea.setFont(new Font("Arial", Font.PLAIN, 14)); // default font
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // Initialize file chooser
        fileChooser = new JFileChooser();

        // Add status bar
        statusBar = new JLabel("Words : 0");
        add(statusBar, BorderLayout.SOUTH);

        // Live word count
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { updateWordCount(); }
            public void insertUpdate(DocumentEvent e) { updateWordCount(); }
            public void removeUpdate(DocumentEvent e) { updateWordCount(); }
        });

        // Menu bar
        JMenuBar menuBar = new JMenuBar();

        // ---------------- File Menu ----------------
        JMenu fileMenu = new JMenu("File");
        JMenuItem newItem = new JMenuItem("New");
        JMenuItem newWindowItem = new JMenuItem("New Window");
        JMenuItem openItem = new JMenuItem("Open");
        JMenuItem saveItem = new JMenuItem("Save");
        printItem = new JMenuItem("Print");
        JMenuItem exitItem = new JMenuItem("Exit");

        newItem.addActionListener(e -> textArea.setText(""));
        newWindowItem.addActionListener(e -> new SimpleNotepad().setVisible(true));
        openItem.addActionListener(e -> openFile());
        saveItem.addActionListener(e -> saveFile());
        printItem.addActionListener(e -> {
            try { textArea.print(); }
            catch (Exception ex) {
                JOptionPane.showMessageDialog(SimpleNotepad.this,
                        "Error printing: " + ex.getMessage(),
                        "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(newItem);
        fileMenu.add(newWindowItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(printItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // ---------------- Edit Menu ----------------
        JMenu editMenu = new JMenu("Edit");
        JMenuItem cutItem = new JMenuItem("Cut");
        JMenuItem copyItem = new JMenuItem("Copy");
        JMenuItem pasteItem = new JMenuItem("Paste");
        JMenuItem selectAllItem = new JMenuItem("Select All");

        cutItem.addActionListener(e -> textArea.cut());
        copyItem.addActionListener(e -> textArea.copy());
        pasteItem.addActionListener(e -> textArea.paste());
        selectAllItem.addActionListener(e -> textArea.selectAll());

        editMenu.add(cutItem);
        editMenu.add(copyItem);
        editMenu.add(pasteItem);
        editMenu.addSeparator();
        editMenu.add(selectAllItem);

        // ---------------- Font Menu ----------------
        JMenu fontMenu = new JMenu("Font");

        // Fonts
        String[] fonts = {"Arial", "Verdana", "Tahoma", "Times New Roman", "Courier New",
                "Georgia", "Impact", "Comic Sans MS", "Trebuchet MS", "Lucida Console"};

        JMenu fontFamilyMenu = new JMenu("Font Family");
        for (String fontName : fonts) {
            JMenuItem fontItem = new JMenuItem(fontName);
            fontItem.addActionListener(e -> {
                Font currentFont = textArea.getFont();
                textArea.setFont(new Font(fontName, currentFont.getStyle(), currentFont.getSize()));
            });
            fontFamilyMenu.add(fontItem);
        }

        // Sizes
        JMenu fontSizeMenu = new JMenu("Font Size");
        int[] sizes = {10, 12, 14, 16, 18, 20, 22, 24, 28, 32, 36};
        for (int size : sizes) {
            JMenuItem sizeItem = new JMenuItem(String.valueOf(size));
            sizeItem.addActionListener(e -> {
                Font currentFont = textArea.getFont();
                textArea.setFont(new Font(currentFont.getFamily(), currentFont.getStyle(), size));
            });
            fontSizeMenu.add(sizeItem);
        }

        fontMenu.add(fontFamilyMenu);
        fontMenu.add(fontSizeMenu);

        // ---------------- Help Menu ----------------
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Simple Notepad\nVersion 1.1\nCreated by Chandira Abeywickrama",
                "About",
                JOptionPane.INFORMATION_MESSAGE
        ));
        helpMenu.add(aboutItem);

        // Add menus to menu bar
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(fontMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void updateWordCount() {
        String text = textArea.getText().trim();
        int words = text.isEmpty() ? 0 : text.split("\\s+").length;
        statusBar.setText("Words : " + words);
    }

    private void openFile() {
        int option = fileChooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                textArea.read(reader, null);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error opening file: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveFile() {
        int option = fileChooser.showSaveDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                textArea.write(writer);
                JOptionPane.showMessageDialog(this, "File saved successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimpleNotepad().setVisible(true));
    }
}
