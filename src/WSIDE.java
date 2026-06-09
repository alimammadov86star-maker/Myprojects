// ====================================
// SORTED / ORGANIZED VERSION
// SimpleAI library: auto template + internet search based, no external LLM model
// ====================================

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.*;
import javax.swing.tree.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.Collections;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WSIDE extends JFrame {

    // ====================================
    // COMPONENTS
    // ====================================
    private JTextPane editor;
    private JTextArea output;

    // ====================================
    // PROJECT / FILE EXPLORER COMPONENTS
    // ====================================
    private JTree projectTree;

    private DefaultTreeModel projectTreeModel;

    private DefaultMutableTreeNode projectRootNode;

    private File currentProjectDirectory;

    private File currentFile;

    // ====================================
    // VARIABLES
    // ====================================
    private final HashMap<String, Object> variables =
            new HashMap<>();

    // ====================================
    // CONSTANT VARIABLES
    // Syntax:
    // const pi = 3.14
    // Constants cannot be changed with set.
    // ====================================
    private final HashMap<String, Object> constants =
            new HashMap<>();

    // ====================================
    // USER FUNCTIONS
    // ====================================
    private final HashMap<String, ArrayList<String>> functions =
            new HashMap<>();

    // ====================================
    // FUNCTION PARAMETERS
    // ====================================
    private final HashMap<String, ArrayList<String>> functionParameters =
            new HashMap<>();

    // ====================================
    // CLASS DEFINITIONS
    // ====================================
    private final HashMap<String, ArrayList<String>> classes =
            new HashMap<>();

    // ====================================
    // CLASS INSTANCES
    // ====================================
    private final HashMap<String, LinkedHashMap<String, Object>> classInstances =
            new HashMap<>();

    // ====================================
    // IMPORTED LIBRARIES
    // ====================================
    private final HashMap<String, Boolean> importedLibraries =
            new HashMap<>();

    // ====================================
    // SIMPLEAI GOOGLE SETTINGS
    // Put your Google Custom Search API key and CX here.
    // If empty, SimpleAI falls back to Wikipedia and DuckDuckGo.
    // ====================================
    private static final String GOOGLE_API_KEY =
            "";

    private static final String GOOGLE_CX =
            "";

    // ====================================
    // COLORS
    // ====================================
    private final Color BG =
            new Color(18,18,18);

    private final Color EDITOR_BG =
            Color.WHITE;

    private final Color OUTPUT_BG =
            new Color(0,0,0);

    // ====================================
    // TIMER
    // ====================================
    private Timer syntaxTimer;

    private boolean isHighlighting = false;

    // ====================================
    // MAIN WINDOW
    // ====================================
    public WSIDE() {

        setTitle("💧 WaterScript");

        setSize(1500,800);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        getContentPane().setBackground(BG);

        // ====================================
        // TOP PANEL
        // ====================================
        JPanel topPanel = new JPanel();

        topPanel.setBackground(BG);

        topPanel.setLayout(
                new FlowLayout(
                        FlowLayout.LEFT
                )
        );

        JLabel logo =
                new JLabel("💧");

        logo.setFont(
                new Font(
                        "Segoe UI Emoji",
                        Font.PLAIN,
                        25
                )
        );

        logo.setBorder(
                BorderFactory.createEmptyBorder(
                        8,
                        0,
                        0,
                        0
                )
        );
        
        logo.setForeground(
                new Color(
                        0,
                        170,
                        255
                )
        );

        JButton runBtn =
                createButton(
                        "RUN ▶",
                        new Color(50,205,50)
                );

        JButton saveBtn =
                createButton(
                        "SAVE 💾",
                        new Color(255,140,0)
                );

        JButton loadBtn =
                createButton(
                        "LOAD 📂",
                        new Color(0,191,255)
                );

        JButton clearBtn =
                createButton(
                        "CLEAR 🗑",
                        new Color(220,20,60)
                );

        JButton newPlusBtn =
                createButton(
                        "NEW +",
                        new Color(30,144,255)
                );

        JButton librariesBtn =
                createButton(
                        "LIBRARIES",
                        new Color(128,0,128)
                );

        JButton helpBtn =
                createButton(
                        "HELP / REFERENCE",
                        new Color(70,70,180)
                );

        topPanel.add(logo);
        topPanel.add(runBtn);
        topPanel.add(saveBtn);
        topPanel.add(loadBtn);
        topPanel.add(clearBtn);
        topPanel.add(newPlusBtn);
        topPanel.add(librariesBtn);
        topPanel.add(helpBtn);

        add(topPanel, BorderLayout.NORTH);

        // ====================================
        // EDITOR
        // ====================================
        editor = new JTextPane();

        editor.setBackground(EDITOR_BG);

        editor.setForeground(Color.BLACK);

        editor.setCaretColor(Color.BLACK);

        editor.setFont(
                new Font(
                        "Consolas",
                        Font.PLAIN,
                        18
                )
        );

        JScrollPane editorScroll =
                new JScrollPane(editor);

        // ====================================
        // OUTPUT
        // ====================================
        output = new JTextArea();

        output.setEditable(false);

        output.setBackground(OUTPUT_BG);

        output.setForeground(
                new Color(180,120,255)
        );

        output.setFont(
                new Font(
                        "Consolas",
                        Font.PLAIN,
                        15
                )
        );

        JScrollPane outputScroll =
                new JScrollPane(output);

        outputScroll.setPreferredSize(
                new Dimension(1000,220)
        );

        // ====================================
        // SPLIT
        // ====================================
        JSplitPane split =
                new JSplitPane(
                        JSplitPane.VERTICAL_SPLIT,
                        editorScroll,
                        outputScroll
                );

        split.setDividerLocation(540);

        // ====================================
        // PROJECT EXPLORER
        // ====================================
        projectRootNode =
                new DefaultMutableTreeNode(
                        "No project"
                );

        projectTreeModel =
                new DefaultTreeModel(
                        projectRootNode
                );

        projectTree =
                new JTree(
                        projectTreeModel
                );

        projectTree.setCellRenderer(
                new DefaultTreeCellRenderer() {

                    @Override
                    public Component getTreeCellRendererComponent(
                            JTree tree,
                            Object value,
                            boolean selected,
                            boolean expanded,
                            boolean leaf,
                            int row,
                            boolean hasFocus
                    ) {

                        Component component =
                                super.getTreeCellRendererComponent(
                                        tree,
                                        value,
                                        selected,
                                        expanded,
                                        leaf,
                                        row,
                                        hasFocus
                                );

                        if (value instanceof DefaultMutableTreeNode) {

                            DefaultMutableTreeNode node =
                                    (DefaultMutableTreeNode) value;

                            setText(
                                    fileDisplayName(
                                            node.getUserObject()
                                    )
                            );
                        }

                        return component;
                    }
                }
        );

        projectTree.setFont(
                new Font(
                        "Arial",
                        Font.PLAIN,
                        14
                )
        );

        projectTree.addMouseListener(
                new MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            MouseEvent e
                    ) {

                        if (e.getClickCount() == 2) {

                            openSelectedProjectFile();
                        }
                    }

                    @Override
                    public void mousePressed(
                            MouseEvent e
                    ) {

                        if (e.isPopupTrigger()) {

                            showProjectTreeContextMenu(e);
                        }
                    }

                    @Override
                    public void mouseReleased(
                            MouseEvent e
                    ) {

                        if (e.isPopupTrigger()) {

                            showProjectTreeContextMenu(e);
                        }
                    }
                }
        );

        JScrollPane projectScroll =
                new JScrollPane(
                        projectTree
                );

        projectScroll.setPreferredSize(
                new Dimension(260,700)
        );

        JPanel projectPanel =
                new JPanel(
                        new BorderLayout()
                );

        JLabel projectTitle =
                new JLabel(
                        "  WS Explorer"
                );

        projectTitle.setOpaque(true);

        projectTitle.setBackground(
                new Color(35,35,35)
        );

        projectTitle.setForeground(
                Color.WHITE
        );

        projectTitle.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        14
                )
        );

        projectPanel.add(
                projectTitle,
                BorderLayout.NORTH
        );

        projectPanel.add(
                projectScroll,
                BorderLayout.CENTER
        );

        JSplitPane mainSplit =
                new JSplitPane(
                        JSplitPane.HORIZONTAL_SPLIT,
                        projectPanel,
                        split
                );

        mainSplit.setDividerLocation(260);

        add(mainSplit, BorderLayout.CENTER);

        // ====================================
        // BUTTON EVENTS
        // ====================================
        runBtn.addActionListener(this::runCode);

        saveBtn.addActionListener(e -> saveFile());

        loadBtn.addActionListener(e -> loadFile());

        clearBtn.addActionListener(e -> {

            int choice =
                    JOptionPane.showConfirmDialog(
                            this,
                            "Are you sure you want to delete all code?",
                            "Clear Editor",
                            JOptionPane.YES_NO_OPTION
                    );

            if (choice == JOptionPane.YES_OPTION) {

                editor.setText("");

                output.setText("");
            }
        });

        newPlusBtn.addActionListener(
                e -> showNewPlusDialog()
        );

        librariesBtn.addActionListener(
                e -> showLibrariesDialog()
        );

        helpBtn.addActionListener(
                e -> showEnglishReferenceDialog()
        );

        // ====================================
        // KEYBOARD SHORTCUTS
        // ====================================
        editor.getInputMap().put(
                KeyStroke.getKeyStroke(
                        KeyEvent.VK_S,
                        InputEvent.CTRL_DOWN_MASK
                ),
                "saveFileShortcut"
        );

        editor.getActionMap().put(
                "saveFileShortcut",
                new AbstractAction() {

                    public void actionPerformed(
                            ActionEvent e
                    ) {

                        saveFile();
                    }
                }
        );

        editor.getInputMap().put(
                KeyStroke.getKeyStroke(
                        KeyEvent.VK_O,
                        InputEvent.CTRL_DOWN_MASK
                ),
                "loadFileShortcut"
        );

        editor.getActionMap().put(
                "loadFileShortcut",
                new AbstractAction() {

                    public void actionPerformed(
                            ActionEvent e
                    ) {

                        loadFile();
                    }
                }
        );


        // ====================================
        // OPTIMIZED SYNTAX TIMER
        // ====================================
        syntaxTimer =
                new Timer(
                        120,
                        e -> syntaxHighlight()
                );

        syntaxTimer.setRepeats(false);

        editor.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(
                            DocumentEvent e
                    ) {

                        syntaxTimer.restart();
                    }

                    public void removeUpdate(
                            DocumentEvent e
                    ) {

                        syntaxTimer.restart();
                    }

                    public void changedUpdate(
                            DocumentEvent e
                    ) {

                        syntaxTimer.restart();
                    }
                }
        );

        setVisible(true);
    }

    // ====================================
    // BUTTON STYLE
    // ====================================
    private JButton createButton(
            String text,
            Color color
    ) {

        JButton btn =
                new JButton(text);

        btn.setBackground(color);

        btn.setForeground(Color.WHITE);

        btn.setFocusPainted(false);

        btn.setBorderPainted(false);

        btn.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        btn.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        15
                )
        );

        return btn;
    }

    // ====================================
    // SYNTAX HIGHLIGHT
    // ====================================
    private void syntaxHighlight() {

        if (isHighlighting) return;

        isHighlighting = true;

        SwingUtilities.invokeLater(() -> {

            try {

                int caret = editor.getCaretPosition();

                int selectionStart = editor.getSelectionStart();

                int selectionEnd = editor.getSelectionEnd();

                StyledDocument doc = editor.getStyledDocument();

                String text = doc.getText(0, doc.getLength());

                SimpleAttributeSet normal = new SimpleAttributeSet();

                StyleConstants.setForeground(normal, Color.BLACK);

                doc.setCharacterAttributes(0, text.length(), normal, true);

                // ====================================
                // NUMBERS
                // ====================================
                applyRegexStyle(doc, text, "\\b\\d+(\\.\\d+)?\\b", new Color(0, 180, 180));

                // ====================================
                // STRINGS
                // ====================================
                applyRegexStyle(doc, text, "\"[^\"]*\"", new Color(200, 140, 0));

                // ====================================
                // MAIN KEYWORDS
                // ====================================
                applyRegexStyle(doc, text, "\\bprint\\b", new Color(128, 0, 128));
                applyRegexStyle(doc, text, "\\bfun\\b", new Color(255, 0, 0));
                applyRegexStyle(doc, text, "\\bif\\b", new Color(0, 255, 0));
                applyRegexStyle(doc, text, "\\belse\\b", new Color(0, 255, 0));
                applyRegexStyle(doc, text, "\\bfor\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bwhile\\b", new Color(255, 140, 0));

                // ====================================
                // WATERSCRIPT KEYWORDS
                // ====================================
                applyRegexStyle(doc, text, "\\badd\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bwave\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bparse\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bask\\b", new Color(255, 0, 0));
                applyRegexStyle(doc, text, "\\bcall\\b", new Color(255, 0, 0));
                applyRegexStyle(doc, text, "\\bset\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bconst\\b", new Color(0, 120, 255));

                // ====================================
                // BRACES AND BRACKETS
                // ====================================
                applyRegexStyle(doc, text, "[\\{\\}]", new Color(0, 100, 255));
                applyRegexStyle(doc, text, "[\\[\\]]", new Color(0, 100, 255));
                applyRegexStyle(doc, text, "[\\(\\)]", new Color(100, 100, 100));

                // ====================================
                // SIMPLEAI LIBRARY WORDS
                // These words become orange only after import SimpleAI.
                // ====================================
                boolean simpleAIImportedInEditor =
                        Pattern.compile("(?m)^\\s*import\\s+SimpleAI\\s*$")
                                .matcher(text)
                                .find();

                if (simpleAIImportedInEditor) {

                    applyRegexStyle(doc, text, "\\bSimpleAI\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bbrainModel\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bteach\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bguess\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bmemory\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bquestion\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\banswer\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bprompt\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bknowledge\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\blearn\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bscore\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\btokenize\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\btensor\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bdot\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bdense\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\brelu\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bsigmoid\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bmse\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\btrainLinear\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bnormalizeVector\\b", new Color(255, 140, 0));
                }

                // ====================================
                // STANDARD LIBRARY WORDS
                // These words become orange only after their own import line.
                // ====================================
                boolean waterMathImportedInEditor =
                        Pattern.compile("(?m)^\\s*import\\s+WaterMath\\s*$")
                                .matcher(text)
                                .find();

                if (waterMathImportedInEditor) {

                    applyRegexStyle(doc, text, "\\bWaterMath\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bsquare\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bcube\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bpower\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\babsVal\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bminVal\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bmaxVal\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\baverage\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\broundNum\\b", new Color(255, 140, 0));
                }

                boolean waterTextImportedInEditor =
                        Pattern.compile("(?m)^\\s*import\\s+WaterText\\s*$")
                                .matcher(text)
                                .find();

                if (waterTextImportedInEditor) {

                    applyRegexStyle(doc, text, "\\bWaterText\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\breverseText\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\btrimText\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bwordCount\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bleftText\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\brightText\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\brepeatText\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bjoinText\\b", new Color(255, 140, 0));
                }

                boolean waterListImportedInEditor =
                        Pattern.compile("(?m)^\\s*import\\s+WaterList\\s*$")
                                .matcher(text)
                                .find();

                if (waterListImportedInEditor) {

                    applyRegexStyle(doc, text, "\\bWaterList\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bsortAsc\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bsortDesc\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bfirstItem\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\blastItem\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bsumList\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bcontainsItem\\b", new Color(255, 140, 0));
                    applyRegexStyle(doc, text, "\\bindexOfItem\\b", new Color(255, 140, 0));
                }


                // ====================================
                // ADVANCED LANGUAGE WORDS
                // ====================================
                applyRegexStyle(doc, text, "\\bmodule\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bexport\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\binstall\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bdebug\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bwatch\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bspace\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bcontract\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bstate\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\basync\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bawait\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\binherits\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\buses\\b", new Color(255, 140, 0));
                applyRegexStyle(doc, text, "\\bspawn\\b", new Color(255, 0, 0));

                // ====================================
                // COMMENTS
                // ====================================
                applyRegexStyle(doc, text, "//.*", new Color(130, 130, 130));

                // ====================================
                // RESTORE SELECTION / CARET
                // ====================================
                int length = doc.getLength();

                if (
                        selectionStart != selectionEnd
                                &&
                                selectionStart <= length
                                &&
                                selectionEnd <= length
                ) {

                    editor.select(
                            selectionStart,
                            selectionEnd
                    );

                } else {

                    if (caret <= length) {

                        editor.setCaretPosition(caret);
                    }
                }
            }

            catch (Exception ex) {

                ex.printStackTrace();
            }

            isHighlighting = false;
        });
    }

    // ====================================
    // REGEX STYLE
    // ====================================
    private void applyRegexStyle(
            StyledDocument doc,
            String text,
            String regex,
            Color color
    ) {

        Style style = editor.addStyle(regex, null);

        StyleConstants.setForeground(style, color);

        Matcher matcher = Pattern.compile(regex).matcher(text);

        while (matcher.find()) {

            doc.setCharacterAttributes(
                    matcher.start(),
                    matcher.end() - matcher.start(),
                    style,
                    false
            );
        }
    }

    // ====================================
    // RUN CODE
    // ====================================
    private void runCode(ActionEvent e) {

        output.setText("");

        variables.clear();

        constants.clear();

        functions.clear();

        functionParameters.clear();

        classes.clear();

        classInstances.clear();

        importedLibraries.clear();

        ArrayList<String> lines =
                normalizeLines(editor.getText());

        executeProgram(lines);
    }

    // ====================================
    // EXECUTE PROGRAM
    // ====================================
    private void executeProgram(
            ArrayList<String> lines
    ) {

        for (
                int i = 0;
                i < lines.size();
                i++
        ) {

            String line = lines.get(i).trim();

            if (line.isEmpty()) {

                continue;
            }

            if (line.equals("}")) {

                continue;
            }

            try {

                // ====================================
                // TRY / CATCH WITH BRACES
                // ====================================
                if (line.startsWith("try")) {

                    BlockResult tryBlock =
                            collectCurlyOrEndBlock(
                                    lines,
                                    i
                            );

                    int catchIndex =
                            findNextMeaningfulLine(
                                    lines,
                                    tryBlock.endIndex + 1
                            );

                    boolean hasCatch =
                            catchIndex < lines.size()
                                    && lines.get(catchIndex).trim().startsWith("catch");

                    try {

                        executeBlock(tryBlock.commands);
                    }

                    catch (RuntimeException ex) {

                        if (hasCatch) {

                            BlockResult catchBlock =
                                    collectCurlyOrEndBlock(
                                            lines,
                                            catchIndex
                                    );

                            variables.put(
                                    "error",
                                    ex.getMessage()
                            );

                            executeBlock(catchBlock.commands);
                        }

                        else {

                            throw ex;
                        }
                    }

                    if (hasCatch) {

                        BlockResult catchBlock =
                                collectCurlyOrEndBlock(
                                        lines,
                                        catchIndex
                                );

                        i = catchBlock.endIndex;
                    }

                    else {

                        i = tryBlock.endIndex;
                    }
                }

                // ====================================
                // CLASS WITH BRACES
                // ====================================
                else if (line.startsWith("class")) {

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    lines,
                                    i
                            );

                    String className =
                            extractClassName(line);

                    if (className.isEmpty()) {

                        output.append("[ERROR] CLASS name not found\n");
                    }

                    else {

                        classes.put(
                                className,
                                block.commands
                        );
                    }

                    i = block.endIndex;
                }

                // ====================================
                // FUNCTION WITH BRACES
                // Syntax:
                // def hello {
                //     print("Hello")
                // }
                // ====================================
                else if (line.startsWith("fun")) {

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    lines,
                                    i
                            );

                    String functionName =
                            extractFunctionName(line);

                    if (functionName.isEmpty()) {

                        output.append("[ERROR] DEF name not found\n");
                    }

                    else {

                        functions.put(
                                functionName,
                                block.commands
                        );

                        functionParameters.put(
                                functionName,
                                extractFunctionParameters(line)
                        );
                    }

                    i = block.endIndex;
                }

                // ====================================
                // IF WITH BRACES
                // Syntax:
                // if a > b {
                //     print("a is bigger")
                // }
                // ====================================
                else if (line.startsWith("if")) {

                    boolean condition =
                            evaluateCondition(line);

                    BlockResult ifBlock =
                            collectCurlyOrEndBlock(
                                    lines,
                                    i
                            );

                    int elseIndex =
                            findNextMeaningfulLine(
                                    lines,
                                    ifBlock.endIndex + 1
                            );

                    boolean hasElse =
                            elseIndex < lines.size()
                                    && lines.get(elseIndex).trim().startsWith("else");

                    if (condition) {

                        executeBlock(ifBlock.commands);

                        if (hasElse) {

                            BlockResult elseBlock =
                                    collectCurlyOrEndBlock(
                                            lines,
                                            elseIndex
                                    );

                            i = elseBlock.endIndex;
                        }

                        else {

                            i = ifBlock.endIndex;
                        }
                    }

                    else {

                        if (hasElse) {

                            BlockResult elseBlock =
                                    collectCurlyOrEndBlock(
                                            lines,
                                            elseIndex
                                    );

                            executeBlock(elseBlock.commands);

                            i = elseBlock.endIndex;
                        }

                        else {

                            i = ifBlock.endIndex;
                        }
                    }
                }

                // ====================================
                // FOR WAVE WITH BRACES
                // Syntax:
                // for i wave(5) {
                //     print(i)
                // }
                // ====================================
                else if (line.startsWith("for")) {

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    lines,
                                    i
                            );

                    executeForWave(
                            line,
                            block.commands
                    );

                    i = block.endIndex;
                }

                // ====================================
                // WHILE WITH BRACES
                // ====================================
                else if (line.startsWith("while")) {

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    lines,
                                    i
                            );

                    executeWhileLoop(
                            line,
                            block.commands
                    );

                    i = block.endIndex;
                }

                // ====================================
                // SWITCH WITH BRACES
                // ====================================
                else if (line.startsWith("switch")) {

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    lines,
                                    i
                            );

                    executeSwitchBlock(
                            line,
                            block.commands
                    );

                    i = block.endIndex;
                }

                // ====================================
                // ADVANCED LANGUAGE BLOCKS
                // Lightweight support: register and skip body.
                // ====================================
                else if (
                        line.startsWith("space")
                                ||
                                line.startsWith("contract")
                                ||
                                line.startsWith("state")
                                ||
                                line.startsWith("async")
                ) {

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    lines,
                                    i
                            );

                    output.append(
                            "[INFO] Advanced block registered: "
                                    + line.replace("{", "").trim()
                                    + "\n"
                    );

                    i = block.endIndex;
                }

                // ====================================
                // NORMAL SINGLE LINE
                // ====================================
                else {

                    executeSingleLine(line);
                }
            }

            catch (BreakSignal ex) {
                throw ex;
            }
            catch (ContinueSignal ex) {
                throw ex;
            }
            catch (ReturnSignal ex) {
                throw ex;
            }
            catch (RuntimeException ex) {
                throw ex;
            }
            catch (Exception ex) {

                output.append(
                        "[ERROR] "
                                + ex.getMessage()
                                + "\n"
                );
            }
        }
    }

    // ====================================
    // EXECUTE BLOCK
    // ====================================
    private void executeBlock(
            ArrayList<String> commands
    ) {

        for (
                int i = 0;
                i < commands.size();
                i++
        ) {

            String line =
                    commands.get(i).trim();

            if (line.isEmpty()) {

                continue;
            }

            if (line.equals("}")) {

                continue;
            }

            try {

                if (line.startsWith("try")) {

                    BlockResult tryBlock =
                            collectCurlyOrEndBlock(
                                    commands,
                                    i
                            );

                    int catchIndex =
                            findNextMeaningfulLine(
                                    commands,
                                    tryBlock.endIndex + 1
                            );

                    boolean hasCatch =
                            catchIndex < commands.size()
                                    && commands.get(catchIndex).trim().startsWith("catch");

                    try {

                        executeBlock(tryBlock.commands);
                    }

                    catch (RuntimeException ex) {

                        if (hasCatch) {

                            BlockResult catchBlock =
                                    collectCurlyOrEndBlock(
                                            commands,
                                            catchIndex
                                    );

                            variables.put(
                                    "error",
                                    ex.getMessage()
                            );

                            executeBlock(catchBlock.commands);
                        }

                        else {

                            throw ex;
                        }
                    }

                    if (hasCatch) {

                        BlockResult catchBlock =
                                collectCurlyOrEndBlock(
                                        commands,
                                        catchIndex
                                );

                        i = catchBlock.endIndex;
                    }

                    else {

                        i = tryBlock.endIndex;
                    }
                }

                else if (line.startsWith("class")) {

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    commands,
                                    i
                            );

                    String className =
                            extractClassName(line);

                    if (!className.isEmpty()) {

                        classes.put(className, block.commands);
                    }

                    i = block.endIndex;
                }

                else if (line.startsWith("if")) {

                    boolean condition =
                            evaluateCondition(line);

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    commands,
                                    i
                            );

                    if (condition) {

                        executeBlock(block.commands);
                    }

                    i = block.endIndex;
                }

                else if (line.startsWith("for")) {

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    commands,
                                    i
                            );

                    executeForWave(
                            line,
                            block.commands
                    );

                    i = block.endIndex;
                }

                else if (line.startsWith("while")) {

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    commands,
                                    i
                            );

                    executeWhileLoop(
                            line,
                            block.commands
                    );

                    i = block.endIndex;
                }

                else if (line.startsWith("switch")) {

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    commands,
                                    i
                            );

                    executeSwitchBlock(
                            line,
                            block.commands
                    );

                    i = block.endIndex;
                }

                // ====================================
                // ADVANCED LANGUAGE BLOCKS
                // These blocks are accepted by the interpreter
                // so they do not produce Unknown command errors.
                // ====================================
                else if (
                        line.startsWith("space")
                                ||
                                line.startsWith("contract")
                                ||
                                line.startsWith("state")
                                ||
                                line.startsWith("async")
                ) {

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    commands,
                                    i
                            );

                    output.append(
                            "[INFO] Advanced block registered: "
                                    + line.replace("{", "").trim()
                                    + "\n"
                    );

                    i = block.endIndex;
                }

                else if (line.startsWith("fun")) {

                    BlockResult block =
                            collectCurlyOrEndBlock(
                                    commands,
                                    i
                            );

                    String functionName =
                            extractFunctionName(line);

                    if (!functionName.isEmpty()) {

                        functions.put(functionName, block.commands);

                        functionParameters.put(
                                functionName,
                                extractFunctionParameters(line)
                        );
                    }

                    i = block.endIndex;
                }

                else {

                    executeSingleLine(line);
                }
            }

            catch (BreakSignal ex) {

                throw ex;
            }

            catch (ContinueSignal ex) {

                throw ex;
            }

            catch (ReturnSignal ex) {

                throw ex;
            }

            catch (RuntimeException ex) {

                throw ex;
            }

            catch (Exception ex) {

                output.append(
                        "[ERROR] "
                                + ex.getMessage()
                                + "\n"
                );
            }
        }
    }

    // ====================================
    // EXECUTE SINGLE LINE
    // ====================================
    private void executeSingleLine(
            String line
    ) {

        line = line.trim();

        if (line.isEmpty()) {

            return;
        }

        try {

            // ====================================
            // IMPORT LIBRARY
            // ====================================
            if (line.startsWith("import ")) {

                String libName =
                        line.substring(7).trim();

                importedLibraries.put(
                        libName,
                        true
                );

                output.append(
                        "[INFO] Imported library: "
                                + libName
                                + "\n"
                );
            }

            // ====================================
            // CLEAR OUTPUT
            // ====================================
            else if (line.equals("clearOutput()")) {

                output.setText("");
            }

            // ====================================
            // MODULE DECLARATION
            // ====================================
            else if (line.startsWith("module ")) {

                output.append(
                        "[INFO] Module declared: "
                                + line.substring(7).trim()
                                + "\n"
                );
            }

            // ====================================
            // EXPORT DECLARATION
            // ====================================
            else if (line.startsWith("export ")) {

                output.append(
                        "[INFO] Export declared: "
                                + line.substring(7).trim()
                                + "\n"
                );
            }

            // ====================================
            // PACKAGE INSTALL PLACEHOLDER
            // ====================================
            else if (line.startsWith("install ")) {

                output.append(
                        "[INFO] Package loaded: "
                                + line.substring(8).trim()
                                + "\n"
                );
            }

            // ====================================
            // DEBUG MODE
            // ====================================
            else if (line.startsWith("debug ")) {

                output.append(
                        "[DEBUG] "
                                + line.substring(6).trim()
                                + "\n"
                );
            }

            // ====================================
            // WATCH VARIABLE
            // ====================================
            else if (line.startsWith("watch(") && line.endsWith(")")) {

                String inside =
                        line.substring(
                                6,
                                line.length() - 1
                        ).trim();

                Object value =
                        solveValue(inside);

                output.append(
                        "[WATCH] "
                                + inside
                                + " = "
                                + stringify(value)
                                + "\n"
                );
            }

            // ====================================
            // AWAIT PLACEHOLDER
            // ====================================
            else if (line.startsWith("await ")) {

                output.append(
                        "[INFO] Await completed: "
                                + line.substring(6).trim()
                                + "\n"
                );
            }

            // ====================================
            // BREAK LOOP
            // ====================================
            else if (line.equals("break")) {

                throw new BreakSignal();
            }

            // ====================================
            // CONTINUE LOOP
            // ====================================
            else if (line.equals("continue")) {

                throw new ContinueSignal();
            }

            // ====================================
            // THROW ERROR
            // ====================================
            else if (line.startsWith("throw(") && line.endsWith(")")) {

                String inside =
                        line.substring(
                                6,
                                line.length() - 1
                        ).trim();

                Object message =
                        solveValue(inside);

                throw new RuntimeException(
                        stringify(message)
                );
            }

            // ====================================
            // RETURN VALUE
            // ====================================
            else if (line.startsWith("return")) {

                String valueText =
                        line.length() > 6
                                ? line.substring(6).trim()
                                : "";

                Object value =
                        valueText.isEmpty()
                                ? ""
                                : solveValue(valueText);

                throw new ReturnSignal(value);
            }

            // ====================================
            // ARRAY PUSH STATEMENT
            // ====================================
            else if (line.startsWith("push(") && line.endsWith(")")) {

                runArrayPush(line);
            }

            // ====================================
            // ARRAY POP STATEMENT
            // ====================================
            else if (line.startsWith("pop(") && line.endsWith(")")) {

                runArrayPop(line);
            }

            // ====================================
            // SIMPLEAI TEACH STATEMENT
            // Syntax: teach(memory, "question", "answer")
            // ====================================
            else if (line.startsWith("teach(") && line.endsWith(")")) {

                runSimpleAITeach(line);
            }

            else if (line.startsWith("learn(") && line.endsWith(")")) {

                runSimpleAITeach(
                        "teach" + line.substring(5)
                );
            }

            else if (line.startsWith("writeFile(") && line.endsWith(")")) {

                solveValue(line);
            }

            else if (line.startsWith("appendFile(") && line.endsWith(")")) {

                solveValue(line);
            }

            else if (line.startsWith("deleteFile(") && line.endsWith(")")) {

                solveValue(line);
            }

            // ====================================
            // CONSTANT CREATION
            // Syntax:
            // const pi = 3.14
            // const appName = "WaterScript"
            // ====================================
            else if (line.startsWith("const ")) {

                createConstant(line);
            }

            // ====================================
            // VARIABLE CREATION
            // Only add creates variables.
            // Syntax:
            // add a = 10
            // add text = "hello"
            // add arr = [1,2,3]
            // add user = {name:"Nigar", age:25}
            // ====================================
            else if (isVariableAssignmentLine(line)) {

                createVariable(line);
            }

            // ====================================
            // BLOCKED OLD VARIABLE STYLE
            // a = 10 is not allowed now.
            // Use add a = 10
            // ====================================
            else if (looksLikeOldAssignment(line)) {

                output.append(
                        "[ERROR] Use 'add' to create variables\n"
                );
            }

            // ====================================
            // SET EXISTING VARIABLE OR ARRAY/OBJECT ITEM
            // Syntax:
            // set a = 20
            // set arr[0] = 50
            // set user.name = "Ali"
            // ====================================
            else if (line.startsWith("set ")) {

                setValue(line);
            }

            // ====================================
            // PRINT SYSTEM
            // ====================================
            else if (
                    line.startsWith("print(")
                            &&
                            line.endsWith(")")
            ) {

                String inside =
                        line.substring(
                                6,
                                line.length() - 1
                        ).trim();

                Object result =
                        solveValue(inside);

                output.append(
                        stringify(result)
                                + "\n"
                );
            }

            // ====================================
            // ASK INPUT DIRECTLY
            // ====================================
            else if (
                    line.startsWith("ask(")
                            &&
                            line.endsWith(")")
            ) {

                String inside =
                        line.substring(
                                4,
                                line.length() - 1
                        ).trim();

                Object result =
                        runAsk(inside);

                output.append(
                        stringify(result)
                                + "\n"
                );
            }

            // ====================================
            // PARSE DIRECTLY
            // ====================================
            else if (
                    line.startsWith("parse(")
                            &&
                            line.endsWith(")")
            ) {

                Object result =
                        solveValue(line);

                output.append(
                        stringify(result)
                                + "\n"
                );
            }

            // ====================================
            // AI MODEL TRAINING - PYTHON STYLE
            // Syntax:
            // model.fit(x, y)
            // ====================================
            else if (
                    isAiFitMethodCall(line)
            ) {

                runAiFitMethodCall(line);
            }

            // ====================================
            // AI MODEL TRAINING DIRECTLY
            // Syntax:
            // fit(model, x, y)
            // ====================================
            else if (
                    line.startsWith("fit(")
                            &&
                            line.endsWith(")")
            ) {

                runAiFit(line);
            }

            // ====================================
            // OBJECT METHOD CALL STATEMENT
            // ====================================
            else if (isObjectMethodCallExpression(line)) {

                runObjectMethodCall(line);
            }

            // ====================================
            // FUNCTION CALL WITH ()
            // ====================================
            else if (isFunctionCallExpression(line)) {

                runFunctionCallExpression(line);
            }

            // ====================================
            // FUNCTION CALL WITH call
            // ====================================
            else if (line.startsWith("call ")) {

                String callText =
                        line.substring(5).trim();

                if (isFunctionCallExpression(callText)) {

                    runFunctionCallExpression(callText);
                }

                else {

                    callFunction(callText);
                }
            }

            // ====================================
            // EMPTY ELSE WORD SUPPORT
            // ====================================
            else if (line.startsWith("else")) {

                output.append(
                        "[INFO] ELSE detected. Use if blocks before else.\n"
                );
            }

            // ====================================
            // ADVANCED BLOCK HEADER FALLBACK
            // ====================================
            else if (
                    line.startsWith("space")
                            ||
                            line.startsWith("contract")
                            ||
                            line.startsWith("state")
                            ||
                            line.startsWith("async")
            ) {

                output.append(
                        "[INFO] Advanced block registered: "
                                + line.replace("{", "").trim()
                                + "\n"
                );
            }

            // ====================================
            // UNKNOWN COMMAND
            // ====================================
            else {

                output.append(
                        "[ERROR] Unknown command: "
                                + line
                                + "\n"
                );
            }
        }

        catch (BreakSignal ex) {

            throw ex;
        }

        catch (ContinueSignal ex) {

            throw ex;
        }

        catch (ReturnSignal ex) {

            throw ex;
        }

        catch (RuntimeException ex) {

            throw ex;
        }

        catch (Exception ex) {

            output.append(
                    "[ERROR] "
                            + ex.getMessage()
                            + "\n"
            );
        }
    }

    // ====================================
    // VARIABLE ASSIGNMENT CHECK
    // ====================================
    private boolean isVariableAssignmentLine(
            String line
    ) {

        if (!line.startsWith("add ")) {

            return false;
        }

        String checkLine =
                line.substring(4).trim();

        return checkLine.contains("=")
                &&
                !checkLine.contains("==")
                &&
                !checkLine.contains("!=")
                &&
                !checkLine.contains(">=")
                &&
                !checkLine.contains("<=");
    }

    // ====================================
    // OLD ASSIGNMENT CHECK
    // ====================================
    private boolean looksLikeOldAssignment(
            String line
    ) {

        return line.contains("=")
                &&
                !line.contains("==")
                &&
                !line.contains("!=")
                &&
                !line.contains(">=")
                &&
                !line.contains("<=")
                &&
                !line.startsWith("add ")
                &&
                !line.startsWith("const ")
                &&
                !line.startsWith("set ")
                &&
                !line.startsWith("if");
    }

    // ====================================
    // CREATE CONSTANT
    // ====================================
    private void createConstant(
            String line
    ) {

        String assignmentLine =
                line.substring(6).trim();

        String[] parts =
                assignmentLine.split("=", 2);

        if (parts.length != 2) {

            output.append(
                    "[ERROR] Wrong const syntax\n"
            );

            return;
        }

        String constName =
                parts[0].trim();

        String value =
                parts[1].trim();

        if (constName.isEmpty()) {

            output.append(
                    "[ERROR] Constant name is empty\n"
            );

            return;
        }

        if (!constName.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {

            output.append(
                    "[ERROR] Wrong constant name: "
                            + constName
                            + "\n"
            );

            return;
        }

        if (variables.containsKey(constName)) {

            output.append(
                    "[ERROR] Name already exists: "
                            + constName
                            + "\n"
            );

            return;
        }

        Object result =
                solveValue(value);

        constants.put(
                constName,
                result
        );

        variables.put(
                constName,
                result
        );
    }

    // ====================================
    // CREATE VARIABLE
    // ====================================
    private void createVariable(
            String line
    ) {

        String assignmentLine =
                line.substring(4).trim();

        String[] parts =
                assignmentLine.split("=", 2);

        if (parts.length != 2) {

            output.append(
                    "[ERROR] Wrong add syntax\n"
            );

            return;
        }

        String var =
                parts[0].trim();

        String value =
                parts[1].trim();

        if (var.isEmpty()) {

            output.append(
                    "[ERROR] Variable name is empty\n"
            );

            return;
        }

        if (!var.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {

            output.append(
                    "[ERROR] Wrong variable name: "
                            + var
                            + "\n"
            );

            return;
        }

        if (constants.containsKey(var)) {

            output.append(
                    "[ERROR] Cannot recreate constant: "
                            + var
                            + "\n"
            );

            return;
        }

        Object result =
                solveValue(value);

        variables.put(
                var,
                result
        );
    }

    // ====================================
    // SET VALUE
    // ====================================
    private void setValue(
            String line
    ) {

        String body =
                line.substring(4).trim();

        String[] parts =
                body.split("=", 2);

        if (parts.length != 2) {

            output.append(
                    "[ERROR] Wrong set syntax\n"
            );

            return;
        }

        String target =
                parts[0].trim();

        String rootTarget =
                target;

        if (rootTarget.contains("[")) {

            rootTarget =
                    rootTarget.substring(
                            0,
                            rootTarget.indexOf("[")
                    ).trim();
        }

        if (rootTarget.contains(".")) {

            rootTarget =
                    rootTarget.substring(
                            0,
                            rootTarget.indexOf(".")
                    ).trim();
        }

        if (constants.containsKey(rootTarget)) {

            output.append(
                    "[ERROR] Cannot change constant: "
                            + rootTarget
                            + "\n"
            );

            return;
        }

        Object value =
                solveValue(parts[1].trim());

        if (target.contains("[") && target.endsWith("]")) {

            setArrayItem(target, value);

            return;
        }

        if (target.contains(".")) {

            setObjectField(target, value);

            return;
        }

        if (!variables.containsKey(target)) {

            output.append(
                    "[ERROR] "
                            + target
                            + " is not defined\n"
            );

            return;
        }

        variables.put(target, value);
    }

    // ====================================
    // SET ARRAY ITEM
    // ====================================
    private void setArrayItem(
            String target,
            Object value
    ) {

        int leftBracket =
                target.indexOf('[');

        String varName =
                target.substring(0, leftBracket).trim();

        String indexText =
                target.substring(
                        leftBracket + 1,
                        target.length() - 1
                ).trim();

        Object object =
                variables.get(varName);

        if (!(object instanceof ArrayList)) {

            output.append(
                    "[ERROR] "
                            + varName
                            + " is not an array\n"
            );

            return;
        }

        int index =
                toInt(solveValue(indexText));

        ArrayList<Object> list =
                castArray(object);

        if (index < 0 || index >= list.size()) {

            output.append(
                    "[ERROR] Array index out of range\n"
            );

            return;
        }

        list.set(index, value);
    }

    // ====================================
    // SET OBJECT FIELD
    // ====================================
    private void setObjectField(
            String target,
            Object value
    ) {

        String[] parts =
                target.split("\\.", 2);

        String varName =
                parts[0].trim();

        String fieldName =
                parts[1].trim();

        Object object =
                variables.get(varName);

        // ====================================
        // THIS OBJECT SUPPORT
        // ====================================
        if (varName.equals("this")) {

            object =
                    variables.get("this");
        }

        if (!(object instanceof LinkedHashMap)) {

            output.append(
                    "[ERROR] "
                            + varName
                            + " is not an object\n"
            );

            return;
        }

        LinkedHashMap<String, Object> map =
                castObject(object);

        map.put(fieldName, value);
    }

    // ====================================
    // FUNCTION CALL
    // ====================================
    private void callFunction(
            String functionName
    ) {

        try {

            callFunctionWithReturn(
                    functionName,
                    new ArrayList<>()
            );
        }

        catch (RuntimeException ex) {

            output.append(
                    "[ERROR] "
                            + ex.getMessage()
                            + "\n"
            );
        }
    }

    // ====================================
    // COLLECT CURLY OR END BLOCK
    // ====================================
    private BlockResult collectCurlyOrEndBlock(
            List<String> lines,
            int startIndex
    ) {

        String header =
                lines.get(startIndex).trim();

        ArrayList<String> commands =
                new ArrayList<>();

        boolean usesCurly =
                header.endsWith("{")
                        ||
                        header.contains(" {");

        if (usesCurly) {

            int depth = 0;

            for (
                    int i = startIndex;
                    i < lines.size();
                    i++
            ) {

                String current =
                        lines.get(i).trim();

                if (i == startIndex) {

                    depth = 1;

                    continue;
                }

                if (isBlockHeader(current)) {

                    commands.add(current);

                    depth++;

                    continue;
                }

                if (current.equals("}")) {

                    depth--;

                    if (depth == 0) {

                        return new BlockResult(
                                commands,
                                i
                        );
                    }

                    commands.add(current);

                    continue;
                }

                commands.add(current);
            }

            return new BlockResult(
                    commands,
                    lines.size() - 1
            );
        }

        else {

            for (
                    int i = startIndex + 1;
                    i < lines.size();
                    i++
            ) {

                String current =
                        lines.get(i).trim();

                if (current.equals("end")) {

                    return new BlockResult(
                            commands,
                            i
                    );
                }

                commands.add(current);
            }

            return new BlockResult(
                    commands,
                    lines.size() - 1
            );
        }
    }

    // ====================================
    // BLOCK HEADER CHECK
    // ====================================
    private boolean isBlockHeader(
            String line
    ) {

        return (line.startsWith("if")
                ||
                line.startsWith("else")
                ||
                line.startsWith("try")
                ||
                line.startsWith("catch")
                ||
                line.startsWith("class")
                ||
                line.startsWith("for")
                ||
                line.startsWith("fun")
                ||
                line.startsWith("while")
                ||
                line.startsWith("switch")
                ||
                line.startsWith("space")
                ||
                line.startsWith("contract")
                ||
                line.startsWith("state")
                ||
                line.startsWith("async"))
                &&
                (line.endsWith("{")
                        ||
                        line.contains(" {"));
    }

    // ====================================
    // EXTRACT FUNCTION NAME
    // ====================================
    private String extractFunctionName(
            String line
    ) {

        String clean =
                line.trim();

        if (!clean.startsWith("fun")) {

            return "";
        }

        clean =
                clean.substring(3).trim();

        clean =
                clean.replace("{", "").trim();

        int parenIndex =
                clean.indexOf('(');

        if (parenIndex >= 0) {

            clean =
                    clean.substring(
                            0,
                            parenIndex
                    ).trim();
        }

        if (clean.endsWith("()")) {

            clean =
                    clean.substring(
                            0,
                            clean.length() - 2
                    ).trim();
        }

        return clean;
    }

    // ====================================
    // EXTRACT FUNCTION PARAMETERS
    // ====================================
    private ArrayList<String> extractFunctionParameters(
            String line
    ) {

        ArrayList<String> params =
                new ArrayList<>();

        String clean =
                line.replace("{", "").trim();

        int open =
                clean.indexOf('(');

        int close =
                clean.lastIndexOf(')');

        if (open < 0 || close < 0 || close <= open) {

            return params;
        }

        String inside =
                clean.substring(
                        open + 1,
                        close
                ).trim();

        if (inside.isEmpty()) {

            return params;
        }

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        for (String part : parts) {

            String name =
                    part.trim();

            if (!name.isEmpty()) {

                params.add(name);
            }
        }

        return params;
    }

    // ====================================
    // EXTRACT CLASS NAME
    // ====================================
    private String extractClassName(
            String line
    ) {

        String clean =
                line.trim();

        if (!clean.startsWith("class")) {

            return "";
        }

        clean =
                clean.substring(5).trim();

        clean =
                clean.replace("{", "").trim();

        if (clean.contains(" ")) {

            clean =
                    clean.substring(
                            0,
                            clean.indexOf(' ')
                    ).trim();
        }

        return clean;
    }

    // ====================================
    // FOR WAVE ENGINE
    // ====================================
    private void executeForWave(
            String line,
            ArrayList<String> commands
    ) {

        try {

            String clean =
                    line.replace("{", "").trim();

            Pattern pattern =
                    Pattern.compile(
                            "for\\s+([a-zA-Z_][a-zA-Z0-9_]*)\\s+wave\\((.*?)\\)"
                    );

            Matcher matcher =
                    pattern.matcher(clean);

            if (!matcher.matches()) {

                output.append(
                        "[ERROR] FOR syntax is wrong. Use: for i wave(5) {\n"
                );

                return;
            }

            String varName =
                    matcher.group(1).trim();

            String inside =
                    matcher.group(2).trim();

            int start;

            int end;

            if (inside.contains(",")) {

                ArrayList<String> parts =
                        splitTopLevel(inside, ',');

                if (parts.size() != 2) {

                    output.append(
                            "[ERROR] wave needs one or two values\n"
                    );

                    return;
                }

                start =
                        toInt(solveValue(parts.get(0).trim()));

                end =
                        toInt(solveValue(parts.get(1).trim()));
            }

            else {

                start = 0;

                end =
                        toInt(solveValue(inside));
            }

            for (
                    int value = start;
                    value < end;
                    value++
            ) {

                variables.put(
                        varName,
                        value
                );

                try {

                    executeBlock(commands);
                }

                catch (ContinueSignal continueSignal) {

                    continue;
                }

                catch (BreakSignal breakSignal) {

                    break;
                }
            }
        }

        catch (BreakSignal breakSignal) {

            return;
        }

        catch (ContinueSignal continueSignal) {

            return;
        }

        catch (Exception ex) {

            output.append(
                    "[ERROR] FOR wave error: "
                            + ex.getMessage()
                            + "\n"
            );
        }
    }

    // ====================================
    // IF CONDITION ENGINE WITH and / or / not
    // ====================================
    private boolean evaluateCondition(
            String line
    ) {

        String condition =
                line.trim();

        if (condition.startsWith("if")) {

            condition =
                    condition.substring(2).trim();
        }

        condition =
                condition.replace("{", "").trim();

        ArrayList<String> orParts =
                splitLogic(condition, "or");

        for (String orPart : orParts) {

            boolean andResult = true;

            ArrayList<String> andParts =
                    splitLogic(orPart, "and");

            for (String andPart : andParts) {

                String part =
                        andPart.trim();

                boolean negate = false;

                if (part.startsWith("not ")) {

                    negate = true;

                    part =
                            part.substring(4).trim();
                }

                boolean value =
                        evaluateSimpleCondition(part);

                if (negate) {

                    value = !value;
                }

                andResult = andResult && value;
            }

            if (andResult) {

                return true;
            }
        }

        return false;
    }

    // ====================================
    // SIMPLE CONDITION ENGINE
    // ====================================
    private boolean evaluateSimpleCondition(
            String line
    ) {

        String condition =
                line.trim();

        if (condition.startsWith("if")) {

            condition =
                    condition.substring(2).trim();
        }

        condition =
                condition.replace("{", "").trim();

        String[] operators =
                {">=", "<=", "==", "!=", ">", "<"};

        String foundOperator =
                null;

        for (String op : operators) {

            if (condition.contains(op)) {

                foundOperator = op;

                break;
            }
        }

        if (foundOperator == null) {

            output.append(
                    "[ERROR] IF operator not found\n"
            );

            return false;
        }

        String[] parts =
                condition.split(
                        Pattern.quote(foundOperator),
                        2
                );

        if (parts.length != 2) {

            output.append(
                    "[ERROR] IF condition is wrong\n"
            );

            return false;
        }

        Object leftValue =
                solveValue(parts[0].trim());

        Object rightValue =
                solveValue(parts[1].trim());

        String left =
                stringify(leftValue);

        String right =
                stringify(rightValue);

        if (isNumber(left) && isNumber(right)) {

            double a =
                    Double.parseDouble(left);

            double b =
                    Double.parseDouble(right);

            switch (foundOperator) {

                case ">":
                    return a > b;

                case "<":
                    return a < b;

                case ">=":
                    return a >= b;

                case "<=":
                    return a <= b;

                case "==":
                    return a == b;

                case "!=":
                    return a != b;
            }
        }

        switch (foundOperator) {

            case "==":
                return left.equals(right);

            case "!=":
                return !left.equals(right);

            default:
                output.append(
                        "[ERROR] Text can use only == or !=\n"
                );

                return false;
        }
    }

    // ====================================
    // SOLVE VALUE ENGINE
    // ====================================
    private Object solveValue(
            String expr
    ) {

        expr = expr.trim();

        if (expr.isEmpty()) {

            return "";
        }

        // ====================================
        // ASK INPUT
        // ====================================
        if (expr.startsWith("ask(") && expr.endsWith(")")) {

            String inside =
                    expr.substring(
                            4,
                            expr.length() - 1
                    ).trim();

            return runAsk(inside);
        }

        // ====================================
        // PARSE TO INTEGER
        // ====================================
        if (expr.startsWith("parse(") && expr.endsWith(")")) {

            String inside =
                    expr.substring(
                            6,
                            expr.length() - 1
                    ).trim();

            Object result =
                    solveValue(inside);

            String value =
                    stringify(result).trim();

            if (value.contains(".")) {

                return (int) Double.parseDouble(value);
            }

            return Integer.parseInt(value);
        }

        // ====================================
        // BOOLEAN AND NULL LITERALS
        // ====================================
        if (expr.equals("true")) {

            return true;
        }

        if (expr.equals("false")) {

            return false;
        }

        if (expr.equals("null")) {

            return null;
        }

        // ====================================
        // NOW FUNCTION
        // ====================================
        if (expr.equals("now()")) {

            return LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            );
        }

        // ====================================
        // RANDOM FUNCTION
        // ====================================
        if (expr.startsWith("random(") && expr.endsWith(")")) {

            return runRandom(expr);
        }

        // ====================================
        // TYPEOF FUNCTION
        // ====================================
        if (expr.startsWith("typeOf(") && expr.endsWith(")")) {

            return runTypeOf(expr);
        }

        // ====================================
        // SIMPLEAI CHAT FUNCTION
        // Syntax:
        // SimpleAI("question")
        // SimpleAI(questionVariable)
        // ====================================
        if (expr.startsWith("SimpleAI(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            String inside =
                    expr.substring(
                            9,
                            expr.length() - 1
                    ).trim();

            Object question =
                    solveValue(inside);

            return runSimpleAI(
                    stringify(question)
            );
        }

        // ====================================
        // SIMPLEAI INTERNET ONLY
        // ====================================
        if (expr.startsWith("internetAI(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            String inside =
                    expr.substring(
                            11,
                            expr.length() - 1
                    ).trim();

            Object question =
                    solveValue(inside);

            String answer =
                    runSimpleAIInternet(
                            stringify(question)
                    );

            if (answer == null || answer.trim().isEmpty()) {

                return "No internet answer found.";
            }

            return answer;
        }

        // ====================================
        // SIMPLEAI SMART ANSWER
        // ====================================
        if (expr.startsWith("answerAI(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAISmartAnswer(expr);
        }

        // ====================================
        // SIMPLEAI PREDICT ALIAS
        // ====================================
        if (expr.startsWith("predictAI(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAISmartAnswer(
                    "answerAI" + expr.substring(9)
            );
        }

        // ====================================
        // SIMPLEAI OFFLINE BRAIN MODEL
        // Syntax: brainModel()
        // ====================================
        if (expr.equals("brainModel()")) {

            requireSimpleAIImported();

            return createSimpleAIBrainModel();
        }

        // ====================================
        // SIMPLEAI OFFLINE GUESS
        // Syntax: guess(memory, question)
        // ====================================
        if (expr.startsWith("guess(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAIGuess(expr);
        }



        // ====================================
        // SIMPLEAI KNOWLEDGE SIZE
        // ====================================
        if (expr.startsWith("knowledgeSize(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAIKnowledgeSize(expr);
        }

        // ====================================
        // SIMPLEAI TOKENIZER
        // Syntax: tokenize(text)
        // ====================================
        if (expr.startsWith("tokenize(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAITokenize(expr);
        }

        // ====================================
        // SIMPLEAI TENSOR CREATOR
        // Syntax: tensor([1,2,3])
        // ====================================
        if (expr.startsWith("tensor(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAITensor(expr);
        }

        // ====================================
        // SIMPLEAI DOT PRODUCT
        // Syntax: dot(a, b)
        // ====================================
        if (expr.startsWith("dot(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAIDot(expr);
        }

        // ====================================
        // SIMPLEAI DENSE LAYER
        // Syntax: dense(inputs, weights, bias)
        // ====================================
        if (expr.startsWith("dense(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAIDense(expr);
        }

        // ====================================
        // SIMPLEAI RELU ACTIVATION
        // Syntax: relu(value)
        // ====================================
        if (expr.startsWith("relu(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAIRelu(expr);
        }

        // ====================================
        // SIMPLEAI SIGMOID ACTIVATION
        // Syntax: sigmoid(value)
        // ====================================
        if (expr.startsWith("sigmoid(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAISigmoid(expr);
        }

        // ====================================
        // SIMPLEAI MEAN SQUARED ERROR
        // Syntax: mse(real, predicted)
        // ====================================
        if (expr.startsWith("mse(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAIMse(expr);
        }

        // ====================================
        // SIMPLEAI VECTOR NORMALIZATION
        // Syntax: normalizeVector([10,20,30])
        // ====================================
        if (expr.startsWith("normalizeVector(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAINormalizeVector(expr);
        }

        // ====================================
        // SIMPLEAI LINEAR TRAIN STEP
        // Syntax: trainLinear(x, y, weight, bias, rate)
        // ====================================
        if (expr.startsWith("trainLinear(") && expr.endsWith(")")) {

            requireSimpleAIImported();

            return runSimpleAITrainLinear(expr);
        }

        // ====================================
        // STRING LENGTH FUNCTION
        // Syntax: length(text)
        // ====================================
        if (expr.startsWith("length(") && expr.endsWith(")")) {

            String inside =
                    expr.substring(
                            7,
                            expr.length() - 1
                    ).trim();

            Object value =
                    solveValue(inside);

            return stringify(value).length();
        }

        // ====================================
        // STRING UPPER FUNCTION
        // Syntax: upper(text)
        // ====================================
        if (expr.startsWith("upper(") && expr.endsWith(")")) {

            String inside =
                    expr.substring(
                            6,
                            expr.length() - 1
                    ).trim();

            Object value =
                    solveValue(inside);

            return stringify(value).toUpperCase();
        }

        // ====================================
        // STRING LOWER FUNCTION
        // Syntax: lower(text)
        // ====================================
        if (expr.startsWith("lower(") && expr.endsWith(")")) {

            String inside =
                    expr.substring(
                            6,
                            expr.length() - 1
                    ).trim();

            Object value =
                    solveValue(inside);

            return stringify(value).toLowerCase();
        }

        // ====================================
        // STRING CONTAINS FUNCTION
        // ====================================
        if (expr.startsWith("contains(") && expr.endsWith(")")) {

            return runStringContains(expr);
        }

        // ====================================
        // STRING STARTS WITH FUNCTION
        // ====================================
        if (expr.startsWith("startsWith(") && expr.endsWith(")")) {

            return runStringStartsWith(expr);
        }

        // ====================================
        // STRING ENDS WITH FUNCTION
        // ====================================
        if (expr.startsWith("endsWith(") && expr.endsWith(")")) {

            return runStringEndsWith(expr);
        }

        // ====================================
        // STRING REPLACE FUNCTION
        // ====================================
        if (expr.startsWith("replace(") && expr.endsWith(")")) {

            return runStringReplace(expr);
        }

        // ====================================
        // STRING SUBSTRING FUNCTION
        // ====================================
        if (expr.startsWith("substring(") && expr.endsWith(")")) {

            return runStringSubstring(expr);
        }

        // ====================================
        // FILE READ FUNCTION
        // ====================================
        if (expr.startsWith("readFile(") && expr.endsWith(")")) {

            return runReadFile(expr);
        }

        // ====================================
        // FILE WRITE FUNCTION
        // ====================================
        if (expr.startsWith("writeFile(") && expr.endsWith(")")) {

            return runWriteFile(expr, false);
        }

        // ====================================
        // FILE APPEND FUNCTION
        // ====================================
        if (expr.startsWith("appendFile(") && expr.endsWith(")")) {

            return runWriteFile(expr, true);
        }

        // ====================================
        // FILE EXISTS FUNCTION
        // ====================================
        if (expr.startsWith("existsFile(") && expr.endsWith(")")) {

            return runExistsFile(expr);
        }

        // ====================================
        // FILE DELETE FUNCTION
        // ====================================
        if (expr.startsWith("deleteFile(") && expr.endsWith(")")) {

            return runDeleteFile(expr);
        }


        // ====================================
        // WATERMATH STANDARD LIBRARY FUNCTIONS
        // ====================================
        if (expr.startsWith("square(") && expr.endsWith(")")) {

            requireLibraryImported("WaterMath");

            return runWaterMathUnary(expr, "square");
        }

        if (expr.startsWith("cube(") && expr.endsWith(")")) {

            requireLibraryImported("WaterMath");

            return runWaterMathUnary(expr, "cube");
        }

        if (expr.startsWith("power(") && expr.endsWith(")")) {

            requireLibraryImported("WaterMath");

            return runWaterMathPower(expr);
        }

        if (expr.startsWith("absVal(") && expr.endsWith(")")) {

            requireLibraryImported("WaterMath");

            return runWaterMathUnary(expr, "absVal");
        }

        if (expr.startsWith("minVal(") && expr.endsWith(")")) {

            requireLibraryImported("WaterMath");

            return runWaterMathMinMax(expr, true);
        }

        if (expr.startsWith("maxVal(") && expr.endsWith(")")) {

            requireLibraryImported("WaterMath");

            return runWaterMathMinMax(expr, false);
        }

        if (expr.startsWith("average(") && expr.endsWith(")")) {

            requireLibraryImported("WaterMath");

            return runWaterMathAverage(expr);
        }

        if (expr.startsWith("roundNum(") && expr.endsWith(")")) {

            requireLibraryImported("WaterMath");

            return runWaterMathRound(expr);
        }

        // ====================================
        // WATERTEXT STANDARD LIBRARY FUNCTIONS
        // ====================================
        if (expr.startsWith("reverseText(") && expr.endsWith(")")) {

            requireLibraryImported("WaterText");

            return runWaterTextReverse(expr);
        }

        if (expr.startsWith("trimText(") && expr.endsWith(")")) {

            requireLibraryImported("WaterText");

            return runWaterTextTrim(expr);
        }

        if (expr.startsWith("wordCount(") && expr.endsWith(")")) {

            requireLibraryImported("WaterText");

            return runWaterTextWordCount(expr);
        }

        if (expr.startsWith("leftText(") && expr.endsWith(")")) {

            requireLibraryImported("WaterText");

            return runWaterTextSide(expr, true);
        }

        if (expr.startsWith("rightText(") && expr.endsWith(")")) {

            requireLibraryImported("WaterText");

            return runWaterTextSide(expr, false);
        }

        if (expr.startsWith("repeatText(") && expr.endsWith(")")) {

            requireLibraryImported("WaterText");

            return runWaterTextRepeat(expr);
        }

        if (expr.startsWith("joinText(") && expr.endsWith(")")) {

            requireLibraryImported("WaterText");

            return runWaterTextJoin(expr);
        }

        // ====================================
        // WATERLIST STANDARD LIBRARY FUNCTIONS
        // ====================================
        if (expr.startsWith("sortAsc(") && expr.endsWith(")")) {

            requireLibraryImported("WaterList");

            return runWaterListSort(expr, true);
        }

        if (expr.startsWith("sortDesc(") && expr.endsWith(")")) {

            requireLibraryImported("WaterList");

            return runWaterListSort(expr, false);
        }

        if (expr.startsWith("firstItem(") && expr.endsWith(")")) {

            requireLibraryImported("WaterList");

            return runWaterListFirstLast(expr, true);
        }

        if (expr.startsWith("lastItem(") && expr.endsWith(")")) {

            requireLibraryImported("WaterList");

            return runWaterListFirstLast(expr, false);
        }

        if (expr.startsWith("sumList(") && expr.endsWith(")")) {

            requireLibraryImported("WaterList");

            return runWaterListSum(expr);
        }

        if (expr.startsWith("containsItem(") && expr.endsWith(")")) {

            requireLibraryImported("WaterList");

            return runWaterListContains(expr);
        }

        if (expr.startsWith("indexOfItem(") && expr.endsWith(")")) {

            requireLibraryImported("WaterList");

            return runWaterListIndexOf(expr);
        }

        // ====================================
        // ARRAY SIZE FUNCTION
        // Syntax: size(arr)
        // ====================================
        if (expr.startsWith("size(") && expr.endsWith(")")) {

            return runArraySize(expr);
        }

        // ====================================
        // ARRAY POP VALUE FUNCTION
        // Syntax: pop(arr)
        // ====================================
        if (expr.startsWith("pop(") && expr.endsWith(")")) {

            return runArrayPop(expr);
        }

        // ====================================
        // NEW CLASS OBJECT
        // Syntax: new Person()
        // ====================================
        if (expr.startsWith("new ") && expr.endsWith(")")) {

            return createClassInstance(expr);
        }

        // ====================================
        // USER FUNCTION RETURN CALL
        // Syntax: sum(10, 20)
        // ====================================
        if (isFunctionCallExpression(expr)) {

            return runFunctionCallExpression(expr);
        }

        // ====================================
        // AI MODEL OBJECT
        // Syntax:
        // aiModel()
        // ====================================
        if (expr.equals("aiModel()")) {

            return createAiModel();
        }

        // ====================================
        // AI PREDICT
        // Syntax:
        // predict(model, [7])
        // ====================================
        if (expr.startsWith("predict(") && expr.endsWith(")")) {

            return runAiPredict(expr);
        }

        // ====================================
        // AI PREDICT - PYTHON STYLE
        // Syntax:
        // model.predict(7)
        // ====================================
        if (isAiPredictMethodCall(expr)) {

            return runAiPredictMethodCall(expr);
        }

        // ====================================
        // ARRAY LITERAL
        // Syntax:
        // [1, 2, "text"]
        // ====================================
        if (expr.startsWith("[") && expr.endsWith("]")) {

            return parseArrayLiteral(expr);
        }

        // ====================================
        // OBJECT LITERAL
        // Syntax:
        // {name:"Nigar", age:25}
        // ====================================
        if (expr.startsWith("{") && expr.endsWith("}")) {

            return parseObjectLiteral(expr);
        }

        // ====================================
        // STRING LITERAL
        // ====================================
        if (expr.startsWith("\"") && expr.endsWith("\"")) {

            return expr.substring(
                    1,
                    expr.length() - 1
            );
        }

        // ====================================
        // ARRAY ACCESS
        // Syntax:
        // arr[0]
        // ====================================
        if (isArrayAccess(expr)) {

            return getArrayItem(expr);
        }

        // ====================================
        // OBJECT METHOD CALL
        // Syntax: p.info(), p.rename("Ali")
        // ====================================
        if (isObjectMethodCallExpression(expr)) {

            return runObjectMethodCall(expr);
        }

        // ====================================
        // OBJECT FIELD ACCESS
        // Syntax:
        // user.name
        // ====================================
        if (isObjectAccess(expr)) {

            return getObjectField(expr);
        }

        // ====================================
        // VARIABLE EXACT
        // ====================================
        if (variables.containsKey(expr)) {

            return variables.get(expr);
        }

        // ====================================
        // MATH EXPRESSION
        // ====================================
        if (containsMathOperator(expr)) {

            return solveMathExpression(expr);
        }

        // ====================================
        // SINGLE NUMBER
        // ====================================
        if (isNumber(expr)) {

            return formatNumber(
                    Double.parseDouble(expr)
            );
        }

        // ====================================
        // UNDEFINED VARIABLE
        // If text is not in quotes and it looks like a name,
        // then it is treated as a variable name.
        // ====================================
        if (expr.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {

            throw new RuntimeException(
                    expr
                            + " is not defined"
            );
        }

        return expr;
    }

    // ====================================
    // MATH EXPRESSION ENGINE
    // ====================================
    private Object solveMathExpression(
            String expr
    ) {

        String prepared =
                replaceVariablesInMath(expr);

        return formatNumber(
                new MathPriorityParser(prepared)
                        .parseExpression()
        );
    }

    // ====================================
    // MATH PRIORITY PARSER
    // Supports (), *, /, +, - with correct order.
    // Example: 2 + 3 * 4 = 14
    // ====================================
    private static class MathPriorityParser {

        private final String text;

        private int pos = 0;

        MathPriorityParser(
                String text
        ) {

            this.text =
                    text.replaceAll("\\s+", "");
        }

        double parseExpression() {

            double value =
                    parseTerm();

            while (pos < text.length()) {

                char operator =
                        text.charAt(pos);

                if (operator != '+' && operator != '-') {

                    break;
                }

                pos++;

                double right =
                        parseTerm();

                if (operator == '+') {

                    value += right;
                }

                else {

                    value -= right;
                }
            }

            return value;
        }

        private double parseTerm() {

            double value =
                    parseFactor();

            while (pos < text.length()) {

                char operator =
                        text.charAt(pos);

                if (operator != '*' && operator != '/') {

                    break;
                }

                pos++;

                double right =
                        parseFactor();

                if (operator == '*') {

                    value *= right;
                }

                else {

                    value /= right;
                }
            }

            return value;
        }

        private double parseFactor() {

            if (pos >= text.length()) {

                throw new RuntimeException(
                        "Unexpected end of expression"
                );
            }

            char current =
                    text.charAt(pos);

            if (current == '+') {

                pos++;

                return parseFactor();
            }

            if (current == '-') {

                pos++;

                return -parseFactor();
            }

            if (current == '(') {

                pos++;

                double value =
                        parseExpression();

                if (pos >= text.length() || text.charAt(pos) != ')') {

                    throw new RuntimeException(
                            "Missing closing parenthesis"
                    );
                }

                pos++;

                return value;
            }

            int start =
                    pos;

            while (
                    pos < text.length()
                            &&
                            (
                                    Character.isDigit(
                                            text.charAt(pos)
                                    )
                                            ||
                                            text.charAt(pos) == '.'
                            )
            ) {

                pos++;
            }

            if (start == pos) {

                throw new RuntimeException(
                        "Wrong math expression near: "
                                + text.substring(pos)
                );
            }

            return Double.parseDouble(
                    text.substring(start, pos)
            );
        }
    }

    // ====================================
    // REPLACE VARIABLES IN MATH
    // ====================================
    private String replaceVariablesInMath(
            String expr
    ) {

        Matcher matcher =
                Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]*(\\[[^\\]]+\\]|\\.[a-zA-Z_][a-zA-Z0-9_]*)?")
                        .matcher(expr);

        StringBuffer buffer =
                new StringBuffer();

        while (matcher.find()) {

            String token =
                    matcher.group();

            Object value =
                    solveValue(token);

            if (!isNumber(stringify(value))) {

                throw new RuntimeException(
                        token
                                + " is not numeric"
                );
            }

            matcher.appendReplacement(
                    buffer,
                    Matcher.quoteReplacement(
                            stringify(value)
                    )
            );
        }

        matcher.appendTail(buffer);

        return buffer.toString();
    }

    // ====================================
    // ARRAY LITERAL PARSER
    // ====================================
    private ArrayList<Object> parseArrayLiteral(
            String expr
    ) {

        String inside =
                expr.substring(
                        1,
                        expr.length() - 1
                ).trim();

        ArrayList<Object> list =
                new ArrayList<>();

        if (inside.isEmpty()) {

            return list;
        }

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        for (String part : parts) {

            list.add(
                    solveValue(part.trim())
            );
        }

        return list;
    }

    // ====================================
    // OBJECT LITERAL PARSER
    // ====================================
    private LinkedHashMap<String, Object> parseObjectLiteral(
            String expr
    ) {

        String inside =
                expr.substring(
                        1,
                        expr.length() - 1
                ).trim();

        LinkedHashMap<String, Object> map =
                new LinkedHashMap<>();

        if (inside.isEmpty()) {

            return map;
        }

        ArrayList<String> pairs =
                splitTopLevel(inside, ',');

        for (String pair : pairs) {

            ArrayList<String> keyValue =
                    splitTopLevel(pair, ':');

            if (keyValue.size() != 2) {

                throw new RuntimeException(
                        "Wrong object syntax"
                );
            }

            String key =
                    keyValue.get(0).trim();

            if (key.startsWith("\"") && key.endsWith("\"")) {

                key =
                        key.substring(
                                1,
                                key.length() - 1
                        );
            }

            if (!key.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {

                throw new RuntimeException(
                        "Wrong object key: "
                                + key
                );
            }

            Object value =
                    solveValue(
                            keyValue.get(1).trim()
                    );

            map.put(key, value);
        }

        return map;
    }

    // ====================================
    // ARRAY ACCESS CHECK
    // ====================================
    private boolean isArrayAccess(
            String expr
    ) {

        return expr.matches("[a-zA-Z_][a-zA-Z0-9_]*\\[.+\\]");
    }

    // ====================================
    // ARRAY ACCESS ENGINE
    // ====================================
    private Object getArrayItem(
            String expr
    ) {

        int leftBracket =
                expr.indexOf('[');

        String varName =
                expr.substring(0, leftBracket).trim();

        String indexText =
                expr.substring(
                        leftBracket + 1,
                        expr.length() - 1
                ).trim();

        if (!variables.containsKey(varName)) {

            throw new RuntimeException(
                    varName
                            + " is not defined"
            );
        }

        Object object =
                variables.get(varName);

        if (!(object instanceof ArrayList)) {

            throw new RuntimeException(
                    varName
                            + " is not an array"
            );
        }

        ArrayList<Object> list =
                castArray(object);

        int index =
                toInt(solveValue(indexText));

        if (index < 0 || index >= list.size()) {

            throw new RuntimeException(
                    "Array index out of range"
            );
        }

        return list.get(index);
    }

    // ====================================
    // OBJECT ACCESS CHECK
    // ====================================
    private boolean isObjectAccess(
            String expr
    ) {

        return expr.matches("[a-zA-Z_][a-zA-Z0-9_]*\\.[a-zA-Z_][a-zA-Z0-9_]*");
    }

    // ====================================
    // OBJECT ACCESS ENGINE
    // ====================================
    private Object getObjectField(
            String expr
    ) {

        String[] parts =
                expr.split("\\.", 2);

        String varName =
                parts[0].trim();

        String fieldName =
                parts[1].trim();

        if (!variables.containsKey(varName)) {

            throw new RuntimeException(
                    varName
                            + " is not defined"
            );
        }

        Object object =
                variables.get(varName);

        // ====================================
        // THIS OBJECT SUPPORT
        // ====================================
        if (varName.equals("this")) {

            object =
                    variables.get("this");
        }

        if (!(object instanceof LinkedHashMap)) {

            throw new RuntimeException(
                    varName
                            + " is not an object"
            );
        }

        LinkedHashMap<String, Object> map =
                castObject(object);

        if (!map.containsKey(fieldName)) {

            throw new RuntimeException(
                    fieldName
                            + " is not defined"
            );
        }

        return map.get(fieldName);
    }

    // ====================================
    // NORMALIZE LINES
    // ====================================
    private ArrayList<String> normalizeLines(
            String code
    ) {

        ArrayList<String> result =
                new ArrayList<>();

        String[] rawLines =
                code.split("\\n");

        for (String raw : rawLines) {

            String line =
                    removeComment(raw).trim();

            if (line.isEmpty()) {

                result.add("");

                continue;
            }

            result.add(line);
        }

        return result;
    }

    // ====================================
    // TOP LEVEL SPLITTER
    // ====================================
    private ArrayList<String> splitTopLevel(
            String text,
            char delimiter
    ) {

        ArrayList<String> result =
                new ArrayList<>();

        StringBuilder current =
                new StringBuilder();

        int square = 0;

        int curly = 0;

        int round = 0;

        boolean inString = false;

        for (int i = 0; i < text.length(); i++) {

            char c = text.charAt(i);

            if (c == '"') {

                inString = !inString;

                current.append(c);

                continue;
            }

            if (!inString) {

                if (c == '[') square++;

                if (c == ']') square--;

                if (c == '{') curly++;

                if (c == '}') curly--;

                if (c == '(') round++;

                if (c == ')') round--;

                if (c == delimiter && square == 0 && curly == 0 && round == 0) {

                    result.add(current.toString());

                    current.setLength(0);

                    continue;
                }
            }

            current.append(c);
        }

        result.add(current.toString());

        return result;
    }

    // ====================================
    // MATH OPERATOR CHECK
    // ====================================
    private boolean containsMathOperator(
            String expr
    ) {

        return expr.contains("+")
                ||
                (expr.contains("-") && !expr.startsWith("-"))
                ||
                expr.contains("*")
                ||
                expr.contains("/");
    }

    // ====================================
    // NUMBER CHECK
    // ====================================
    private boolean isNumber(
            String text
    ) {

        return text.matches(
                "-?\\d+(\\.\\d+)?"
        );
    }

    // ====================================
    // TO INTEGER
    // ====================================
    private int toInt(
            Object value
    ) {

        String text =
                stringify(value);

        if (text.contains(".")) {

            return (int) Double.parseDouble(text);
        }

        return Integer.parseInt(text);
    }

    // ====================================
    // FORMAT NUMBER
    // ====================================
    private Object formatNumber(
            double num
    ) {

        if (num == (int) num) {

            return (int) num;
        }

        return num;
    }

    // ====================================
    // ASK FUNCTION
    // ====================================
    private Object runAsk(
            String messageExpression
    ) {

        String message =
                messageExpression.trim();

        if (message.startsWith("\"") && message.endsWith("\"")) {

            message =
                    message.substring(
                            1,
                            message.length() - 1
                    );
        }

        else {

            Object value =
                    solveValue(message);

            message =
                    stringify(value);
        }

        String result =
                JOptionPane.showInputDialog(
                        this,
                        message
                );

        if (result == null) {

            return "";
        }

        return result;
    }

    // ====================================
    // STRINGIFY VALUE
    // ====================================
    private String stringify(
            Object value
    ) {

        if (value == null) {

            return "null";
        }

        if (value instanceof ArrayList) {

            ArrayList<?> list =
                    (ArrayList<?>) value;

            StringBuilder builder =
                    new StringBuilder();

            builder.append("[");

            for (int i = 0; i < list.size(); i++) {

                if (i > 0) {

                    builder.append(", ");
                }

                builder.append(
                        stringify(list.get(i))
                );
            }

            builder.append("]");

            return builder.toString();
        }

        if (value instanceof LinkedHashMap) {

            LinkedHashMap<?, ?> map =
                    (LinkedHashMap<?, ?>) value;

            StringBuilder builder =
                    new StringBuilder();

            builder.append("{");

            int index = 0;

            for (Map.Entry<?, ?> entry : map.entrySet()) {

                if (index > 0) {

                    builder.append(", ");
                }

                builder.append(entry.getKey());

                builder.append(":");

                builder.append(
                        stringify(entry.getValue())
                );

                index++;
            }

            builder.append("}");

            return builder.toString();
        }

        return value.toString();
    }

    // ====================================
    // ARRAY CAST
    // ====================================
    @SuppressWarnings("unchecked")
    private ArrayList<Object> castArray(
            Object object
    ) {

        return (ArrayList<Object>) object;
    }

    // ====================================
    // OBJECT CAST
    // ====================================
    @SuppressWarnings("unchecked")
    private LinkedHashMap<String, Object> castObject(
            Object object
    ) {

        return (LinkedHashMap<String, Object>) object;
    }


    // ====================================
    // REMOVE COMMENT
    // ====================================
    private String removeComment(
            String line
    ) {

        boolean inString = false;

        for (int i = 0; i < line.length() - 1; i++) {

            char current =
                    line.charAt(i);

            if (current == '"') {

                inString = !inString;
            }

            if (!inString
                    && current == '/'
                    && line.charAt(i + 1) == '/') {

                return line.substring(0, i);
            }
        }

        return line;
    }

    // ====================================
    // FIND NEXT MEANINGFUL LINE
    // ====================================
    private int findNextMeaningfulLine(
            List<String> lines,
            int startIndex
    ) {

        for (int i = startIndex; i < lines.size(); i++) {

            String line =
                    lines.get(i).trim();

            if (!line.isEmpty()) {

                return i;
            }
        }

        return lines.size();
    }

    // ====================================
    // LIBRARIES DIALOG
    // ====================================
    private void showLibrariesDialog() {

        String[] options =
                {
                        "SimpleAI Library",
                        "WaterMath Library",
                        "WaterText Library",
                        "WaterList Library"
                };

        String choice =
                (String) JOptionPane.showInputDialog(
                        this,
                        "Choose a WaterScript library:",
                        "Libraries",
                        JOptionPane.PLAIN_MESSAGE,
                        null,
                        options,
                        options[0]
                );

        if (choice == null) {

            return;
        }

        if (choice.equals("SimpleAI Library")) {

            insertTextAtCaret(
                    simpleAILibraryTemplate()
            );

            showSimpleAILibraryDialog();
        }

        else if (choice.equals("WaterMath Library")) {

            insertTextAtCaret(
                    waterMathLibraryTemplate()
            );

            showStandardLibraryDialog(
                    "WaterMath Library",
                    "Numeric helpers: square, cube, power, absVal, minVal, maxVal, average, roundNum."
            );
        }

        else if (choice.equals("WaterText Library")) {

            insertTextAtCaret(
                    waterTextLibraryTemplate()
            );

            showStandardLibraryDialog(
                    "WaterText Library",
                    "Text helpers: reverseText, trimText, wordCount, leftText, rightText, repeatText, joinText."
            );
        }

        else if (choice.equals("WaterList Library")) {

            insertTextAtCaret(
                    waterListLibraryTemplate()
            );

            showStandardLibraryDialog(
                    "WaterList Library",
                    "Array helpers: sortAsc, sortDesc, firstItem, lastItem, sumList, containsItem, indexOfItem."
            );
        }
    }

    // ====================================
    // SIMPLEAI LIBRARY DIALOG
    // ====================================
    private void showSimpleAILibraryDialog() {

        JTextArea info =
                new JTextArea();

        info.setEditable(false);

        info.setFont(
                new Font(
                        "Consolas",
                        Font.PLAIN,
                        13
                )
        );

        info.setText(
                "SimpleAI Library loaded into the editor.\n\n"
                        + "Generated commands:\n"
                        + "import SimpleAI\n"
                        + "brainModel()  -> creates your own small offline AI memory\n"
                        + "teach()       -> teaches a question-answer pair\n"
                        + "guess()       -> answers from your offline memory\n"
                        + "learn()       -> same as teach(), easier training word\n"
                        + "answerAI()    -> offline memory first, internet second\n"
                        + "predictAI()   -> same as answerAI()\n"
                        + "internetAI()  -> internet sources only\n"
                        + "knowledgeSize()-> count learned answers\n"
                        + "tokenize()    -> splits text into word tokens\n"
                        + "tensor()      -> creates a numeric vector\n"
                        + "dot()         -> vector dot product\n"
                        + "dense()       -> simple neuron layer: dot(inputs, weights)+bias\n"
                        + "relu()        -> ReLU activation\n"
                        + "sigmoid()     -> sigmoid activation\n"
                        + "mse()         -> mean squared error\n"
                        + "trainLinear() -> one gradient step for a tiny linear model\n"
                        + "SimpleAI()    -> asks the internet and returns an answer\n\n"
                        + "If there is no internet, SimpleAI() returns: No internet connection.\n"
                        + "The rest of WaterScript works offline."
        );

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(info),
                "SimpleAI Library",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ====================================
    // SIMPLEAI LIBRARY TEMPLATE
    // ====================================
    private String simpleAILibraryTemplate() {

        return "\n"
                + "// ===============================\n"
                + "// SIMPLEAI LIBRARY\n"
                + "// ===============================\n"
                + "import SimpleAI\n"
                + "\n"
                + "clearOutput()\n"
                + "\n"
                + "add question = ask(\"Ask anything:\")\n"
                + "\n"
                + "// Then ask internet SimpleAI\n"
                + "add internetAnswer = SimpleAI(question)\n"
                + "\n"
                + "print(\"Internet SimpleAI answer:\")\n"
                + "print(internetAnswer)\n";

    }

    // ====================================
    // INSERT TEXT AT CARET
    // ====================================
    private void insertTextAtCaret(
            String text
    ) {

        try {

            int position =
                    editor.getCaretPosition();

            editor.getDocument().insertString(
                    position,
                    text,
                    null
            );

            syntaxHighlight();
        }

        catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Template could not be inserted."
            );
        }
    }

    // ====================================
    // AI CLASSIFICATION TEMPLATE
    // ====================================
    private String aiClassificationTemplate() {

        return "\n"
                + "// ===============================\n"
                + "// AI CLASSIFICATION TEMPLATE\n"
                + "// ===============================\n"
                + "add model = {name:\"Simple Classifier\", version:1}\n"
                + "add dataset = [10, 20, 30, 40]\n"
                + "add vector = parse(ask(\"Enter numeric feature:\"))\n"
                + "\n"
                + "if vector >= 50 {\n"
                + "    add label = \"High\"\n"
                + "}\n"
                + "else {\n"
                + "    add label = \"Low\"\n"
                + "}\n"
                + "\n"
                + "fun classify {\n"
                + "    print(\"AI model:\")\n"
                + "    print(model.name)\n"
                + "    print(\"Prediction label:\")\n"
                + "    print(label)\n"
                + "}\n"
                + "\n"
                + "call classify\n";
    }

    // ====================================
    // AI CHAT TEMPLATE
    // ====================================
    private String aiChatTemplate() {

        return "\n"
                + "// ===============================\n"
                + "// AI CHAT TEMPLATE\n"
                + "// ===============================\n"
                + "add ai = {name:\"Water Assistant\", mode:\"chat\"}\n"
                + "add prompt = ask(\"Ask AI something:\")\n"
                + "add answer = \"I received your question.\"\n"
                + "\n"
                + "fun chat {\n"
                + "    print(\"AI name:\")\n"
                + "    print(ai.name)\n"
                + "    print(\"User prompt:\")\n"
                + "    print(prompt)\n"
                + "    print(\"AI answer:\")\n"
                + "    print(answer)\n"
                + "}\n"
                + "\n"
                + "call chat\n";
    }

    // ====================================
    // AI SCORE TEMPLATE
    // ====================================
    private String aiScoreTemplate() {

        return "\n"
                + "// ===============================\n"
                + "// AI SCORE TEMPLATE\n"
                + "// ===============================\n"
                + "add first = parse(ask(\"Enter first score:\"))\n"
                + "add second = parse(ask(\"Enter second score:\"))\n"
                + "add score = first + second / 2\n"
                + "\n"
                + "if score >= 50 {\n"
                + "    print(\"AI decision: accepted\")\n"
                + "}\n"
                + "else {\n"
                + "    print(\"AI decision: rejected\")\n"
                + "}\n";
    }

    // ====================================
    // AI DATASET TEMPLATE
    // ====================================
    private String aiDatasetTemplate() {

        return "\n"
                + "// ===============================\n"
                + "// AI DATASET TEMPLATE\n"
                + "// ===============================\n"
                + "add dataset = [12, 18, 25, 40, 55]\n"
                + "add train = {epochs:5, status:\"ready\"}\n"
                + "\n"
                + "for i wave(5) {\n"
                + "    print(dataset[i])\n"
                + "}\n"
                + "\n"
                + "print(\"Training epochs:\")\n"
                + "print(train.epochs)\n";
    }



    // ====================================
    // WHILE LOOP ENGINE
    // ====================================
    private void executeWhileLoop(
            String line,
            ArrayList<String> commands
    ) {

        String conditionLine =
                line.replace("{", "").trim();

        String condition =
                conditionLine.substring(5).trim();

        int guard = 0;

        while (evaluateCondition("if " + condition)) {

            guard++;

            if (guard > 10000) {

                output.append("[ERROR] WHILE stopped: maximum loop limit reached\n");

                break;
            }

            try {

                executeBlock(commands);
            }

            catch (ContinueSignal continueSignal) {

                continue;
            }

            catch (BreakSignal breakSignal) {

                break;
            }
        }
    }

    // ====================================
    // SWITCH / CASE ENGINE
    // ====================================
    private void executeSwitchBlock(
            String line,
            ArrayList<String> commands
    ) {

        String header =
                line.replace("{", "").trim();

        String expression =
                header.substring(6).trim();

        String switchText =
                stringify(
                        solveValue(expression)
                );

        ArrayList<String> selected =
                new ArrayList<>();

        ArrayList<String> defaults =
                new ArrayList<>();

        boolean collectingCase = false;

        boolean collectingDefault = false;

        boolean matched = false;

        for (String rawLine : commands) {

            String current =
                    rawLine.trim();

            if (current.startsWith("case ") && current.endsWith(":")) {

                if (matched) {

                    break;
                }

                selected.clear();

                collectingDefault = false;

                String caseExpression =
                        current.substring(
                                5,
                                current.length() - 1
                        ).trim();

                String caseText =
                        stringify(
                                solveValue(caseExpression)
                        );

                collectingCase =
                        caseText.equals(switchText);

                matched = collectingCase;

                continue;
            }

            if (current.equals("default:")) {

                if (matched) {

                    break;
                }

                collectingCase = false;

                collectingDefault = true;

                continue;
            }

            if (collectingCase) {

                selected.add(current);
            }

            else if (collectingDefault) {

                defaults.add(current);
            }
        }

        if (matched) {

            executeBlock(selected);
        }

        else {

            executeBlock(defaults);
        }
    }

    // ====================================
    // RANDOM FUNCTION ENGINE
    // ====================================
    private Object runRandom(
            String expr
    ) {

        String inside =
                expr.substring(
                        7,
                        expr.length() - 1
                ).trim();

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        Random random =
                new Random();

        if (inside.isEmpty()) {

            return random.nextDouble();
        }

        if (parts.size() == 1) {

            int max =
                    toInt(
                            solveValue(parts.get(0).trim())
                    );

            return random.nextInt(max);
        }

        if (parts.size() == 2) {

            int min =
                    toInt(
                            solveValue(parts.get(0).trim())
                    );

            int max =
                    toInt(
                            solveValue(parts.get(1).trim())
                    );

            return min + random.nextInt(max - min + 1);
        }

        throw new RuntimeException(
                "random needs: random(), random(max) or random(min, max)"
        );
    }

    // ====================================
    // TYPEOF FUNCTION ENGINE
    // ====================================
    private String runTypeOf(
            String expr
    ) {

        String inside =
                expr.substring(
                        7,
                        expr.length() - 1
                ).trim();

        Object value =
                solveValue(inside);

        if (value == null) return "null";

        if (value instanceof Boolean) return "bool";

        if (value instanceof Integer || value instanceof Double || value instanceof Float) return "number";

        if (value instanceof String) return "string";

        if (value instanceof ArrayList) return "array";

        if (value instanceof LinkedHashMap) return "object";

        return value.getClass().getSimpleName();
    }

    // ====================================
    // GENERIC FUNCTION ARG SPLITTER
    // ====================================
    private ArrayList<String> functionArguments(
            String expr,
            String name,
            int expected
    ) {

        String inside =
                expr.substring(
                        name.length() + 1,
                        expr.length() - 1
                ).trim();

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        if (parts.size() != expected) {

            throw new RuntimeException(
                    name + " needs " + expected + " argument(s)"
            );
        }

        return parts;
    }

    private boolean runStringContains(String expr) {

        ArrayList<String> p = functionArguments(expr, "contains", 2);

        return stringify(solveValue(p.get(0).trim())).contains(
                stringify(solveValue(p.get(1).trim()))
        );
    }

    private boolean runStringStartsWith(String expr) {

        ArrayList<String> p = functionArguments(expr, "startsWith", 2);

        return stringify(solveValue(p.get(0).trim())).startsWith(
                stringify(solveValue(p.get(1).trim()))
        );
    }

    private boolean runStringEndsWith(String expr) {

        ArrayList<String> p = functionArguments(expr, "endsWith", 2);

        return stringify(solveValue(p.get(0).trim())).endsWith(
                stringify(solveValue(p.get(1).trim()))
        );
    }

    private String runStringReplace(String expr) {

        ArrayList<String> p = functionArguments(expr, "replace", 3);

        return stringify(solveValue(p.get(0).trim())).replace(
                stringify(solveValue(p.get(1).trim())),
                stringify(solveValue(p.get(2).trim()))
        );
    }

    private String runStringSubstring(String expr) {

        ArrayList<String> p = functionArguments(expr, "substring", 3);

        String value =
                stringify(
                        solveValue(p.get(0).trim())
                );

        int start =
                toInt(
                        solveValue(p.get(1).trim())
                );

        int end =
                toInt(
                        solveValue(p.get(2).trim())
                );

        return value.substring(start, end);
    }

    private String runReadFile(String expr) {

        ArrayList<String> p = functionArguments(expr, "readFile", 1);

        String path =
                stringify(
                        solveValue(p.get(0).trim())
                );

        try {

            return new String(
                    Files.readAllBytes(Paths.get(path)),
                    StandardCharsets.UTF_8
            );
        }

        catch (Exception ex) {

            throw new RuntimeException(
                    "Could not read file: " + ex.getMessage()
            );
        }
    }

    private boolean runWriteFile(String expr, boolean append) {

        String name = append ? "appendFile" : "writeFile";

        ArrayList<String> p = functionArguments(expr, name, 2);

        String path =
                stringify(
                        solveValue(p.get(0).trim())
                );

        String content =
                stringify(
                        solveValue(p.get(1).trim())
                );

        try {

            if (append) {

                FileWriter writer =
                        new FileWriter(path, true);

                writer.write(content);

                writer.close();
            }

            else {

                Files.write(
                        Paths.get(path),
                        content.getBytes(StandardCharsets.UTF_8)
                );
            }

            return true;
        }

        catch (Exception ex) {

            throw new RuntimeException(
                    "Could not write file: " + ex.getMessage()
            );
        }
    }

    private boolean runExistsFile(String expr) {

        ArrayList<String> p = functionArguments(expr, "existsFile", 1);

        return Files.exists(
                Paths.get(
                        stringify(
                                solveValue(p.get(0).trim())
                        )
                )
        );
    }

    private boolean runDeleteFile(String expr) {

        ArrayList<String> p = functionArguments(expr, "deleteFile", 1);

        try {

            return Files.deleteIfExists(
                    Paths.get(
                            stringify(
                                    solveValue(p.get(0).trim())
                            )
                    )
            );
        }

        catch (Exception ex) {

            throw new RuntimeException(
                    "Could not delete file: " + ex.getMessage()
            );
        }
    }

    // ====================================
    // SIMPLEAI SMART ANSWER ENGINE
    // ====================================
    private Object runSimpleAISmartAnswer(
            String expr
    ) {

        String inside =
                expr.substring(
                        9,
                        expr.length() - 1
                ).trim();

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        if (parts.size() != 2) {

            throw new RuntimeException(
                    "answerAI needs: answerAI(memory, question)"
            );
        }

        Object local =
                runSimpleAIGuess(
                        "guess(" + parts.get(0).trim() + ", " + parts.get(1).trim() + ")"
                );

        String localText =
                stringify(local);

        if (!localText.equals("SimpleAI memory does not know this yet.")
                && !localText.trim().isEmpty()) {

            return localText;
        }

        Object question =
                solveValue(parts.get(1).trim());

        return runSimpleAI(
                stringify(question)
        );
    }

    // ====================================
    // SIMPLEAI KNOWLEDGE SIZE ENGINE
    // ====================================
    private int runSimpleAIKnowledgeSize(
            String expr
    ) {

        String inside =
                expr.substring(
                        14,
                        expr.length() - 1
                ).trim();

        if (!variables.containsKey(inside)) {

            throw new RuntimeException(
                    inside + " is not defined"
            );
        }

        Object brainObject =
                variables.get(inside);

        if (!(brainObject instanceof LinkedHashMap)) {

            throw new RuntimeException(
                    inside + " is not a SimpleAI brain"
            );
        }

        LinkedHashMap<String, Object> brain =
                castObject(brainObject);

        Object knowledgeObject =
                brain.get("knowledge");

        if (!(knowledgeObject instanceof LinkedHashMap)) {

            return 0;
        }

        return castObject(knowledgeObject).size();
    }


    // ====================================
    // STANDARD LIBRARY IMPORT CHECK
    // ====================================
    private void requireLibraryImported(
            String libraryName
    ) {

        if (!importedLibraries.containsKey(libraryName)) {

            throw new RuntimeException(
                    "Library not imported. Use: import "
                            + libraryName
            );
        }
    }

    // ====================================
    // STANDARD LIBRARY DIALOG
    // ====================================
    private void showStandardLibraryDialog(
            String title,
            String message
    ) {

        JTextArea info =
                new JTextArea();

        info.setEditable(false);

        info.setFont(
                new Font(
                        "Consolas",
                        Font.PLAIN,
                        13
                )
        );

        info.setText(
                title
                        + " loaded into the editor.\n\n"
                        + message
                        + "\n\n"
                        + "These commands work only after the correct import line."
        );

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(info),
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ====================================
    // WATERMATH LIBRARY TEMPLATE
    // ====================================
    private String waterMathLibraryTemplate() {

        return "\n"
                + "// ===============================\n"
                + "// WATERMATH STANDARD LIBRARY\n"
                + "// ===============================\n"
                + "import WaterMath\n"
                + "\n"
                + "add number = parse(ask(\"Enter a number:\"))\n"
                + "print(square(number))\n"
                + "print(cube(number))\n"
                + "print(power(number, 3))\n"
                + "print(absVal(-25))\n"
                + "print(minVal(10, 4, 7))\n"
                + "print(maxVal(10, 4, 7))\n"
                + "print(average([10, 20, 30, 40]))\n"
                + "print(roundNum(12.7))\n";
    }

    // ====================================
    // WATERTEXT LIBRARY TEMPLATE
    // ====================================
    private String waterTextLibraryTemplate() {

        return "\n"
                + "// ===============================\n"
                + "// WATERTEXT STANDARD LIBRARY\n"
                + "// ===============================\n"
                + "import WaterText\n"
                + "\n"
                + "add text = ask(\"Enter text:\")\n"
                + "print(reverseText(text))\n"
                + "print(trimText(\"   WaterScript   \"))\n"
                + "print(wordCount(text))\n"
                + "print(leftText(text, 5))\n"
                + "print(rightText(text, 5))\n"
                + "print(repeatText(\"WS\", 3))\n"
                + "print(joinText([\"Water\", \"Script\", \"Lang\"], \"-\"))\n";
    }

    // ====================================
    // WATERLIST LIBRARY TEMPLATE
    // ====================================
    private String waterListLibraryTemplate() {

        return "\n"
                + "// ===============================\n"
                + "// WATERLIST STANDARD LIBRARY\n"
                + "// ===============================\n"
                + "import WaterList\n"
                + "\n"
                + "add values = [5, 2, 9, 1, 7]\n"
                + "print(sortAsc(values))\n"
                + "print(sortDesc(values))\n"
                + "print(firstItem(values))\n"
                + "print(lastItem(values))\n"
                + "print(sumList(values))\n"
                + "print(containsItem(values, 9))\n"
                + "print(indexOfItem(values, 7))\n";
    }

    // ====================================
    // WATERMATH: UNARY FUNCTIONS
    // ====================================
    private Object runWaterMathUnary(
            String expr,
            String mode
    ) {

        String inside =
                expr.substring(
                        expr.indexOf('(') + 1,
                        expr.length() - 1
                ).trim();

        double value =
                Double.parseDouble(
                        stringify(
                                solveValue(inside)
                        )
                );

        if (mode.equals("square")) {

            return formatNumber(value * value);
        }

        if (mode.equals("cube")) {

            return formatNumber(value * value * value);
        }

        if (mode.equals("absVal")) {

            return formatNumber(Math.abs(value));
        }

        return formatNumber(value);
    }

    // ====================================
    // WATERMATH: POWER
    // ====================================
    private Object runWaterMathPower(
            String expr
    ) {

        ArrayList<String> parts =
                splitTopLevel(
                        expr.substring(
                                expr.indexOf('(') + 1,
                                expr.length() - 1
                        ),
                        ','
                );

        if (parts.size() != 2) {

            throw new RuntimeException(
                    "power(value, exponent) needs 2 arguments"
            );
        }

        double base =
                Double.parseDouble(
                        stringify(
                                solveValue(parts.get(0).trim())
                        )
                );

        double exponent =
                Double.parseDouble(
                        stringify(
                                solveValue(parts.get(1).trim())
                        )
                );

        return formatNumber(
                Math.pow(base, exponent)
        );
    }

    // ====================================
    // WATERMATH: MIN / MAX
    // ====================================
    private Object runWaterMathMinMax(
            String expr,
            boolean minimum
    ) {

        String inside =
                expr.substring(
                        expr.indexOf('(') + 1,
                        expr.length() - 1
                ).trim();

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        if (parts.isEmpty()) {

            throw new RuntimeException(
                    "minVal/maxVal needs values"
            );
        }

        double result =
                Double.parseDouble(
                        stringify(
                                solveValue(parts.get(0).trim())
                        )
                );

        for (int i = 1; i < parts.size(); i++) {

            double value =
                    Double.parseDouble(
                            stringify(
                                    solveValue(parts.get(i).trim())
                            )
                    );

            if (minimum) {

                result = Math.min(result, value);
            }

            else {

                result = Math.max(result, value);
            }
        }

        return formatNumber(result);
    }

    // ====================================
    // WATERMATH: AVERAGE
    // ====================================
    private Object runWaterMathAverage(
            String expr
    ) {

        String inside =
                expr.substring(
                        expr.indexOf('(') + 1,
                        expr.length() - 1
                ).trim();

        Object value =
                solveValue(inside);

        ArrayList<Object> list;

        if (value instanceof ArrayList) {

            list =
                    castArray(value);
        }

        else {

            list =
                    new ArrayList<>();

            for (String part : splitTopLevel(inside, ',')) {

                list.add(
                        solveValue(part.trim())
                );
            }
        }

        if (list.isEmpty()) {

            throw new RuntimeException(
                    "average needs at least one number"
            );
        }

        double sum = 0;

        for (Object item : list) {

            sum +=
                    Double.parseDouble(
                            stringify(item)
                    );
        }

        return formatNumber(
                sum / list.size()
        );
    }

    // ====================================
    // WATERMATH: ROUND
    // ====================================
    private Object runWaterMathRound(
            String expr
    ) {

        String inside =
                expr.substring(
                        expr.indexOf('(') + 1,
                        expr.length() - 1
                ).trim();

        double value =
                Double.parseDouble(
                        stringify(
                                solveValue(inside)
                        )
                );

        return (int) Math.round(value);
    }

    // ====================================
    // WATERTEXT: REVERSE
    // ====================================
    private Object runWaterTextReverse(
            String expr
    ) {

        String inside =
                expr.substring(
                        expr.indexOf('(') + 1,
                        expr.length() - 1
                ).trim();

        String value =
                stringify(
                        solveValue(inside)
                );

        return new StringBuilder(value)
                .reverse()
                .toString();
    }

    // ====================================
    // WATERTEXT: TRIM
    // ====================================
    private Object runWaterTextTrim(
            String expr
    ) {

        String inside =
                expr.substring(
                        expr.indexOf('(') + 1,
                        expr.length() - 1
                ).trim();

        return stringify(
                solveValue(inside)
        ).trim();
    }

    // ====================================
    // WATERTEXT: WORD COUNT
    // ====================================
    private Object runWaterTextWordCount(
            String expr
    ) {

        String inside =
                expr.substring(
                        expr.indexOf('(') + 1,
                        expr.length() - 1
                ).trim();

        String value =
                stringify(
                        solveValue(inside)
                ).trim();

        if (value.isEmpty()) {

            return 0;
        }

        return value.split("\\s+").length;
    }

    // ====================================
    // WATERTEXT: LEFT / RIGHT
    // ====================================
    private Object runWaterTextSide(
            String expr,
            boolean left
    ) {

        ArrayList<String> parts =
                splitTopLevel(
                        expr.substring(
                                expr.indexOf('(') + 1,
                                expr.length() - 1
                        ),
                        ','
                );

        if (parts.size() != 2) {

            throw new RuntimeException(
                    "leftText/rightText needs 2 arguments"
            );
        }

        String value =
                stringify(
                        solveValue(parts.get(0).trim())
                );

        int count =
                toInt(
                        solveValue(parts.get(1).trim())
                );

        if (count < 0) {

            count = 0;
        }

        if (count > value.length()) {

            count = value.length();
        }

        if (left) {

            return value.substring(0, count);
        }

        return value.substring(
                value.length() - count
        );
    }

    // ====================================
    // WATERTEXT: REPEAT
    // ====================================
    private Object runWaterTextRepeat(
            String expr
    ) {

        ArrayList<String> parts =
                splitTopLevel(
                        expr.substring(
                                expr.indexOf('(') + 1,
                                expr.length() - 1
                        ),
                        ','
                );

        if (parts.size() != 2) {

            throw new RuntimeException(
                    "repeatText(text, count) needs 2 arguments"
            );
        }

        String value =
                stringify(
                        solveValue(parts.get(0).trim())
                );

        int count =
                toInt(
                        solveValue(parts.get(1).trim())
                );

        StringBuilder builder =
                new StringBuilder();

        for (int i = 0; i < count; i++) {

            builder.append(value);
        }

        return builder.toString();
    }

    // ====================================
    // WATERTEXT: JOIN
    // ====================================
    private Object runWaterTextJoin(
            String expr
    ) {

        ArrayList<String> parts =
                splitTopLevel(
                        expr.substring(
                                expr.indexOf('(') + 1,
                                expr.length() - 1
                        ),
                        ','
                );

        if (parts.size() != 2) {

            throw new RuntimeException(
                    "joinText(array, separator) needs 2 arguments"
            );
        }

        Object value =
                solveValue(parts.get(0).trim());

        if (!(value instanceof ArrayList)) {

            throw new RuntimeException(
                    "joinText first argument must be array"
            );
        }

        String separator =
                stringify(
                        solveValue(parts.get(1).trim())
                );

        ArrayList<Object> list =
                castArray(value);

        StringBuilder builder =
                new StringBuilder();

        for (int i = 0; i < list.size(); i++) {

            if (i > 0) {

                builder.append(separator);
            }

            builder.append(
                    stringify(
                            list.get(i)
                    )
            );
        }

        return builder.toString();
    }

    // ====================================
    // WATERLIST: SORT
    // ====================================
    private Object runWaterListSort(
            String expr,
            boolean ascending
    ) {

        String inside =
                expr.substring(
                        expr.indexOf('(') + 1,
                        expr.length() - 1
                ).trim();

        Object value =
                solveValue(inside);

        if (!(value instanceof ArrayList)) {

            throw new RuntimeException(
                    "sortAsc/sortDesc argument must be array"
            );
        }

        ArrayList<Object> original =
                castArray(value);

        ArrayList<Object> copy =
                new ArrayList<>(original);

        copy.sort(
                (a, b) -> stringify(a).compareTo(stringify(b))
        );

        if (!ascending) {

            Collections.reverse(copy);
        }

        return copy;
    }

    // ====================================
    // WATERLIST: FIRST / LAST
    // ====================================
    private Object runWaterListFirstLast(
            String expr,
            boolean first
    ) {

        String inside =
                expr.substring(
                        expr.indexOf('(') + 1,
                        expr.length() - 1
                ).trim();

        Object value =
                solveValue(inside);

        if (!(value instanceof ArrayList)) {

            throw new RuntimeException(
                    "firstItem/lastItem argument must be array"
            );
        }

        ArrayList<Object> list =
                castArray(value);

        if (list.isEmpty()) {

            return "";
        }

        if (first) {

            return list.get(0);
        }

        return list.get(
                list.size() - 1
        );
    }

    // ====================================
    // WATERLIST: SUM
    // ====================================
    private Object runWaterListSum(
            String expr
    ) {

        String inside =
                expr.substring(
                        expr.indexOf('(') + 1,
                        expr.length() - 1
                ).trim();

        Object value =
                solveValue(inside);

        if (!(value instanceof ArrayList)) {

            throw new RuntimeException(
                    "sumList argument must be array"
            );
        }

        ArrayList<Object> list =
                castArray(value);

        double sum = 0;

        for (Object item : list) {

            sum +=
                    Double.parseDouble(
                            stringify(item)
                    );
        }

        return formatNumber(sum);
    }

    // ====================================
    // WATERLIST: CONTAINS
    // ====================================
    private Object runWaterListContains(
            String expr
    ) {

        ArrayList<String> parts =
                splitTopLevel(
                        expr.substring(
                                expr.indexOf('(') + 1,
                                expr.length() - 1
                        ),
                        ','
                );

        if (parts.size() != 2) {

            throw new RuntimeException(
                    "containsItem(array, value) needs 2 arguments"
            );
        }

        Object value =
                solveValue(parts.get(0).trim());

        if (!(value instanceof ArrayList)) {

            throw new RuntimeException(
                    "containsItem first argument must be array"
            );
        }

        String target =
                stringify(
                        solveValue(parts.get(1).trim())
                );

        for (Object item : castArray(value)) {

            if (stringify(item).equals(target)) {

                return true;
            }
        }

        return false;
    }

    // ====================================
    // WATERLIST: INDEX OF
    // ====================================
    private Object runWaterListIndexOf(
            String expr
    ) {

        ArrayList<String> parts =
                splitTopLevel(
                        expr.substring(
                                expr.indexOf('(') + 1,
                                expr.length() - 1
                        ),
                        ','
                );

        if (parts.size() != 2) {

            throw new RuntimeException(
                    "indexOfItem(array, value) needs 2 arguments"
            );
        }

        Object value =
                solveValue(parts.get(0).trim());

        if (!(value instanceof ArrayList)) {

            throw new RuntimeException(
                    "indexOfItem first argument must be array"
            );
        }

        String target =
                stringify(
                        solveValue(parts.get(1).trim())
                );

        ArrayList<Object> list =
                castArray(value);

        for (int i = 0; i < list.size(); i++) {

            if (stringify(list.get(i)).equals(target)) {

                return i;
            }
        }

        return -1;
    }


    // ====================================
    // CLASS CONSTRUCTOR ENGINE
    // ====================================
    private void runConstructorIfExists(
            LinkedHashMap<String, Object> object,
            String className,
            ArrayList<Object> args
    ) {

        ArrayList<String> body =
                classes.get(className);

        if (body == null) {

            return;
        }

        for (int i = 0; i < body.size(); i++) {

            String line =
                    body.get(i).trim();

            if (line.startsWith("spawn")) {

                BlockResult block =
                        collectCurlyOrEndBlock(body, i);

                ArrayList<String> params =
                        extractSpawnParameters(line);

                HashMap<String, Object> backup =
                        new HashMap<>(variables);

                variables.put("this", object);

                for (int p = 0; p < params.size(); p++) {

                    variables.put(
                            params.get(p),
                            p < args.size() ? args.get(p) : ""
                    );
                }

                executeBlock(block.commands);

                variables.clear();

                variables.putAll(backup);

                return;
            }
        }
    }

    // ====================================
    // EXTRACT SPAWN PARAMETERS
    // ====================================
    private ArrayList<String> extractSpawnParameters(
            String line
    ) {

        ArrayList<String> params =
                new ArrayList<>();

        String clean =
                line.replace("{", "").trim();

        int open =
                clean.indexOf('(');

        int close =
                clean.lastIndexOf(')');

        if (open < 0 || close < 0 || close <= open) {

            return params;
        }

        String inside =
                clean.substring(open + 1, close).trim();

        if (inside.isEmpty()) {

            return params;
        }

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        for (String part : parts) {

            String name =
                    part.trim();

            if (!name.isEmpty()) {

                params.add(name);
            }
        }

        return params;
    }

    // ====================================
    // OBJECT METHOD CALL CHECK
    // ====================================
    private boolean isObjectMethodCallExpression(
            String expr
    ) {

        return expr.matches(
                "[a-zA-Z_][a-zA-Z0-9_]*\\.[a-zA-Z_][a-zA-Z0-9_]*\\(.*\\)"
        );
    }

    // ====================================
    // OBJECT METHOD CALL ENGINE
    // ====================================
    private Object runObjectMethodCall(
            String expr
    ) {

        int dot =
                expr.indexOf('.');

        int open =
                expr.indexOf('(', dot);

        int close =
                expr.lastIndexOf(')');

        String objectName =
                expr.substring(0, dot).trim();

        String methodName =
                expr.substring(dot + 1, open).trim();

        Object raw =
                variables.get(objectName);

        if (!(raw instanceof LinkedHashMap)) {

            throw new RuntimeException(
                    objectName + " is not an object instance"
            );
        }

        LinkedHashMap<String, Object> object =
                castObject(raw);

        String className =
                stringify(object.get("__class"));

        if (!classes.containsKey(className)) {

            throw new RuntimeException(
                    "Class not found: " + className
            );
        }

        String argsText =
                expr.substring(open + 1, close).trim();

        ArrayList<Object> args =
                new ArrayList<>();

        if (!argsText.isEmpty()) {

            ArrayList<String> parts =
                    splitTopLevel(argsText, ',');

            for (String part : parts) {

                args.add(solveValue(part.trim()));
            }
        }

        ArrayList<String> body =
                classes.get(className);

        for (int i = 0; i < body.size(); i++) {

            String line =
                    body.get(i).trim();

            if (line.startsWith("fun")
                    && extractFunctionName(line).equals(methodName)) {

                BlockResult block =
                        collectCurlyOrEndBlock(body, i);

                ArrayList<String> params =
                        extractFunctionParameters(line);

                HashMap<String, Object> backup =
                        new HashMap<>(variables);

                variables.put("this", object);

                for (int p = 0; p < params.size(); p++) {

                    variables.put(
                            params.get(p),
                            p < args.size() ? args.get(p) : ""
                    );
                }

                try {

                    executeBlock(block.commands);
                }

                catch (ReturnSignal signal) {

                    variables.clear();

                    variables.putAll(backup);

                    return signal.value;
                }

                variables.clear();

                variables.putAll(backup);

                return "";
            }
        }

        throw new RuntimeException(
                "Method not found: " + methodName
        );
    }


    // ====================================
    // SIMPLEAI IMPORT CHECK
    // ====================================
    private void requireSimpleAIImported() {

        if (!importedLibraries.containsKey("SimpleAI")) {

            throw new RuntimeException(
                    "SimpleAI library is not imported. Use: import SimpleAI"
            );
        }
    }

    // ====================================
    // SIMPLEAI OFFLINE BRAIN MODEL CREATOR
    // ====================================
    private LinkedHashMap<String, Object> createSimpleAIBrainModel() {

        LinkedHashMap<String, Object> brain =
                new LinkedHashMap<>();

        brain.put(
                "type",
                "SimpleAIBrain"
        );

        brain.put(
                "knowledge",
                new LinkedHashMap<String, Object>()
        );

        return brain;
    }

    // ====================================
    // SIMPLEAI TEACH ENGINE
    // ====================================
    private void runSimpleAITeach(
            String line
    ) {

        requireSimpleAIImported();

        String inside =
                line.substring(
                        6,
                        line.length() - 1
                ).trim();

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        if (parts.size() != 3) {

            throw new RuntimeException(
                    "teach needs: teach(memory, question, answer)"
            );
        }

        String brainName =
                parts.get(0).trim();

        if (!variables.containsKey(brainName)) {

            throw new RuntimeException(
                    brainName + " is not defined"
            );
        }

        Object brainObject =
                variables.get(brainName);

        if (!(brainObject instanceof LinkedHashMap)) {

            throw new RuntimeException(
                    brainName + " is not a SimpleAI brain"
            );
        }

        LinkedHashMap<String, Object> brain =
                castObject(brainObject);

        Object knowledgeObject =
                brain.get("knowledge");

        if (!(knowledgeObject instanceof LinkedHashMap)) {

            throw new RuntimeException(
                    brainName + " is not a SimpleAI brain"
            );
        }

        LinkedHashMap<String, Object> knowledge =
                castObject(knowledgeObject);

        String question =
                normalizeSimpleAIText(
                        stringify(
                                solveValue(
                                        parts.get(1).trim()
                                )
                        )
                );

        String answer =
                stringify(
                        solveValue(
                                parts.get(2).trim()
                        )
                );

        knowledge.put(
                question,
                answer
        );
    }

    // ====================================
    // SIMPLEAI GUESS ENGINE
    // ====================================
    private Object runSimpleAIGuess(
            String expr
    ) {

        String inside =
                expr.substring(
                        6,
                        expr.length() - 1
                ).trim();

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        if (parts.size() != 2) {

            throw new RuntimeException(
                    "guess needs: guess(memory, question)"
            );
        }

        String brainName =
                parts.get(0).trim();

        if (!variables.containsKey(brainName)) {

            throw new RuntimeException(
                    brainName + " is not defined"
            );
        }

        Object brainObject =
                variables.get(brainName);

        if (!(brainObject instanceof LinkedHashMap)) {

            throw new RuntimeException(
                    brainName + " is not a SimpleAI brain"
            );
        }

        LinkedHashMap<String, Object> brain =
                castObject(brainObject);

        Object knowledgeObject =
                brain.get("knowledge");

        if (!(knowledgeObject instanceof LinkedHashMap)) {

            throw new RuntimeException(
                    brainName + " is not a SimpleAI brain"
            );
        }

        LinkedHashMap<String, Object> knowledge =
                castObject(knowledgeObject);

        String question =
                normalizeSimpleAIText(
                        stringify(
                                solveValue(
                                        parts.get(1).trim()
                                )
                        )
                );

        if (knowledge.containsKey(question)) {

            return knowledge.get(question);
        }

        String bestAnswer =
                "SimpleAI memory does not know this yet.";

        int bestScore = 0;

        for (Map.Entry<String, Object> entry : knowledge.entrySet()) {

            String storedQuestion =
                    entry.getKey();

            int score =
                    simpleAIMatchScore(
                            question,
                            storedQuestion
                    );

            if (score > bestScore) {

                bestScore = score;

                bestAnswer =
                        stringify(
                                entry.getValue()
                        );
            }
        }

        if (bestScore <= 0) {

            return "SimpleAI memory does not know this yet.";
        }

        return bestAnswer;
    }

    // ====================================
    // SIMPLEAI TEXT NORMALIZER
    // ====================================
    private String normalizeSimpleAIText(
            String text
    ) {

        return text
                .toLowerCase()
                .replace("?", "")
                .replace(".", "")
                .replace(",", "")
                .trim();
    }

    // ====================================
    // SIMPLEAI SIMPLE MATCH SCORE
    // ====================================
    private int simpleAIMatchScore(
            String question,
            String storedQuestion
    ) {

        int score = 0;

        String[] words =
                question.split("\\s+");

        for (String word : words) {

            if (word.length() < 3) {

                continue;
            }

            if (storedQuestion.contains(word)) {

                score++;
            }
        }

        return score;
    }

    // ====================================
    // SIMPLEAI TOKENIZE ENGINE
    // ====================================
    private ArrayList<Object> runSimpleAITokenize(
            String expr
    ) {

        String inside =
                expr.substring(
                        9,
                        expr.length() - 1
                ).trim();

        String text =
                stringify(
                        solveValue(inside)
                ).toLowerCase();

        text =
                text.replaceAll("[^a-zA-Z0-9]+", " ").trim();

        ArrayList<Object> tokens =
                new ArrayList<>();

        if (text.isEmpty()) {

            return tokens;
        }

        String[] parts =
                text.split("\\s+");

        for (String part : parts) {

            if (!part.trim().isEmpty()) {

                tokens.add(part.trim());
            }
        }

        return tokens;
    }

    // ====================================
    // SIMPLEAI TENSOR ENGINE
    // ====================================
    private ArrayList<Object> runSimpleAITensor(
            String expr
    ) {

        String inside =
                expr.substring(
                        7,
                        expr.length() - 1
                ).trim();

        Object value =
                solveValue(inside);

        ArrayList<Object> tensor =
                new ArrayList<>();

        if (value instanceof ArrayList) {

            ArrayList<Object> list =
                    castArray(value);

            for (Object item : list) {

                tensor.add(
                        toDoubleValue(item)
                );
            }

            return tensor;
        }

        tensor.add(
                toDoubleValue(value)
        );

        return tensor;
    }

    // ====================================
    // SIMPLEAI DOT PRODUCT ENGINE
    // ====================================
    private Object runSimpleAIDot(
            String expr
    ) {

        String inside =
                expr.substring(
                        4,
                        expr.length() - 1
                ).trim();

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        if (parts.size() != 2) {

            throw new RuntimeException(
                    "dot needs: dot(vectorA, vectorB)"
            );
        }

        ArrayList<Object> a =
                toNumericList(
                        solveValue(parts.get(0).trim())
                );

        ArrayList<Object> b =
                toNumericList(
                        solveValue(parts.get(1).trim())
                );

        if (a.size() != b.size()) {

            throw new RuntimeException(
                    "dot vectors must have same size"
            );
        }

        double result = 0;

        for (int i = 0; i < a.size(); i++) {

            result +=
                    toDoubleValue(a.get(i))
                            *
                            toDoubleValue(b.get(i));
        }

        return formatNumber(result);
    }

    // ====================================
    // SIMPLEAI DENSE LAYER ENGINE
    // ====================================
    private Object runSimpleAIDense(
            String expr
    ) {

        String inside =
                expr.substring(
                        6,
                        expr.length() - 1
                ).trim();

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        if (parts.size() != 3) {

            throw new RuntimeException(
                    "dense needs: dense(inputs, weights, bias)"
            );
        }

        ArrayList<Object> inputs =
                toNumericList(
                        solveValue(parts.get(0).trim())
                );

        ArrayList<Object> weights =
                toNumericList(
                        solveValue(parts.get(1).trim())
                );

        double bias =
                toDoubleValue(
                        solveValue(parts.get(2).trim())
                );

        if (inputs.size() != weights.size()) {

            throw new RuntimeException(
                    "dense inputs and weights must have same size"
            );
        }

        double result = bias;

        for (int i = 0; i < inputs.size(); i++) {

            result +=
                    toDoubleValue(inputs.get(i))
                            *
                            toDoubleValue(weights.get(i));
        }

        return formatNumber(result);
    }

    // ====================================
    // SIMPLEAI RELU ENGINE
    // ====================================
    private Object runSimpleAIRelu(
            String expr
    ) {

        String inside =
                expr.substring(
                        5,
                        expr.length() - 1
                ).trim();

        double value =
                toDoubleValue(
                        solveValue(inside)
                );

        return formatNumber(
                Math.max(0, value)
        );
    }

    // ====================================
    // SIMPLEAI SIGMOID ENGINE
    // ====================================
    private Object runSimpleAISigmoid(
            String expr
    ) {

        String inside =
                expr.substring(
                        8,
                        expr.length() - 1
                ).trim();

        double value =
                toDoubleValue(
                        solveValue(inside)
                );

        return 1.0 / (1.0 + Math.exp(-value));
    }

    // ====================================
    // SIMPLEAI MSE ENGINE
    // ====================================
    private Object runSimpleAIMse(
            String expr
    ) {

        String inside =
                expr.substring(
                        4,
                        expr.length() - 1
                ).trim();

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        if (parts.size() != 2) {

            throw new RuntimeException(
                    "mse needs: mse(realValues, predictedValues)"
            );
        }

        ArrayList<Object> real =
                toNumericList(
                        solveValue(parts.get(0).trim())
                );

        ArrayList<Object> predicted =
                toNumericList(
                        solveValue(parts.get(1).trim())
                );

        if (real.size() != predicted.size()) {

            throw new RuntimeException(
                    "mse arrays must have same size"
            );
        }

        double sum = 0;

        for (int i = 0; i < real.size(); i++) {

            double diff =
                    toDoubleValue(real.get(i))
                            -
                            toDoubleValue(predicted.get(i));

            sum += diff * diff;
        }

        return sum / real.size();
    }

    // ====================================
    // SIMPLEAI NORMALIZE VECTOR ENGINE
    // ====================================
    private ArrayList<Object> runSimpleAINormalizeVector(
            String expr
    ) {

        String inside =
                expr.substring(
                        16,
                        expr.length() - 1
                ).trim();

        ArrayList<Object> values =
                toNumericList(
                        solveValue(inside)
                );

        ArrayList<Object> result =
                new ArrayList<>();

        if (values.isEmpty()) {

            return result;
        }

        double min =
                toDoubleValue(values.get(0));

        double max = min;

        for (Object item : values) {

            double v =
                    toDoubleValue(item);

            if (v < min) min = v;

            if (v > max) max = v;
        }

        double range = max - min;

        for (Object item : values) {

            double v =
                    toDoubleValue(item);

            if (range == 0) {

                result.add(0);
            }

            else {

                result.add((v - min) / range);
            }
        }

        return result;
    }

    // ====================================
    // SIMPLEAI TRAIN LINEAR ENGINE
    // ====================================
    private LinkedHashMap<String, Object> runSimpleAITrainLinear(
            String expr
    ) {

        String inside =
                expr.substring(
                        12,
                        expr.length() - 1
                ).trim();

        ArrayList<String> parts =
                splitTopLevel(inside, ',');

        if (parts.size() != 5) {

            throw new RuntimeException(
                    "trainLinear needs: trainLinear(x, y, weight, bias, rate)"
            );
        }

        double x =
                toDoubleValue(
                        solveValue(parts.get(0).trim())
                );

        double y =
                toDoubleValue(
                        solveValue(parts.get(1).trim())
                );

        double weight =
                toDoubleValue(
                        solveValue(parts.get(2).trim())
                );

        double bias =
                toDoubleValue(
                        solveValue(parts.get(3).trim())
                );

        double rate =
                toDoubleValue(
                        solveValue(parts.get(4).trim())
                );

        double prediction =
                weight * x + bias;

        double error =
                prediction - y;

        double newWeight =
                weight - rate * error * x;

        double newBias =
                bias - rate * error;

        LinkedHashMap<String, Object> result =
                new LinkedHashMap<>();

        result.put("weight", formatNumber(newWeight));

        result.put("bias", formatNumber(newBias));

        result.put("prediction", formatNumber(prediction));

        result.put("error", formatNumber(error));

        return result;
    }

    // ====================================
    // NUMERIC LIST CONVERTER
    // ====================================
    private ArrayList<Object> toNumericList(
            Object value
    ) {

        if (!(value instanceof ArrayList)) {

            throw new RuntimeException(
                    "value is not a numeric array"
            );
        }

        ArrayList<Object> input =
                castArray(value);

        ArrayList<Object> result =
                new ArrayList<>();

        for (Object item : input) {

            result.add(
                    toDoubleValue(item)
            );
        }

        return result;
    }

    // ====================================
    // SIMPLEAI MAIN ENGINE
    // ====================================
    private String runSimpleAI(
            String question
    ) {

        if (question == null || question.trim().isEmpty()) {

            return "SimpleAI needs a question.";
        }

        
        String internetAnswer =
                runSimpleAIInternet(question);

        if (internetAnswer != null && !internetAnswer.trim().isEmpty()) {

            return internetAnswer.trim();
        }

        // 2) If internet is not available or no result is found, use offline fallback.
        String localAnswer =
                runSimpleAIFallback(question);

        if (localAnswer != null && !localAnswer.trim().isEmpty()) {

            return localAnswer.trim();
        }

        return "No answer found. Check internet connection or teach SimpleAI this question.";
    }

    // ====================================
    // SIMPLEAI INTERNET ENGINE
    // ====================================
    private String runSimpleAIInternet(
            String question
    ) {

        // DuckDuckGo Instant Answer is tried first because it accepts natural questions.
        String duckAnswer =
                searchDuckDuckGoAnswer(question);

        if (duckAnswer != null && !duckAnswer.trim().isEmpty()) {

            return duckAnswer;
        }

        // Wikipedia is tried second. It works well for factual concepts.
        String wikiAnswer =
                searchWikipediaSummary(question);

        if (wikiAnswer != null && !wikiAnswer.trim().isEmpty()) {

            return wikiAnswer;
        }

        return null;
    }

    // ====================================
    // SIMPLEAI WIKIPEDIA SEARCH
    // ====================================
    private String searchWikipediaSummary(
            String question
    ) {

        try {

            String topic =
                    extractSimpleAITopic(question);

            if (topic.isEmpty()) {

                return null;
            }

            String directAnswer =
                    getWikipediaSummaryByTitle(topic);

            if (directAnswer != null && !directAnswer.trim().isEmpty()) {

                return directAnswer;
            }

            String bestTitle =
                    searchWikipediaBestTitle(question);

            if (bestTitle == null || bestTitle.trim().isEmpty()) {

                return null;
            }

            return getWikipediaSummaryByTitle(bestTitle);
        }

        catch (Exception ex) {

            return null;
        }
    }

    // ====================================
    // SIMPLEAI WIKIPEDIA SUMMARY BY TITLE
    // ====================================
    private String getWikipediaSummaryByTitle(
            String topic
    ) {

        try {

            String encoded =
                    URLEncoder.encode(
                            topic,
                            StandardCharsets.UTF_8.toString()
                    ).replace("+", "_");

            URL url =
                    new URL(
                            "https://en.wikipedia.org/api/rest_v1/page/summary/"
                                    + encoded
                    );

            HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");

            connection.setConnectTimeout(8000);

            connection.setReadTimeout(10000);

            connection.setRequestProperty(
                    "User-Agent",
                    "WaterScriptSimpleAI/1.0 (educational local IDE)"
            );

            int code =
                    connection.getResponseCode();

            if (code < 200 || code >= 300) {

                connection.disconnect();

                return null;
            }

            String response =
                    readStreamAsText(
                            connection.getInputStream()
                    );

            connection.disconnect();

            String type =
                    extractJsonStringValue(
                            response,
                            "type"
                    );

            if (type != null && type.equalsIgnoreCase("disambiguation")) {

                return null;
            }

            String extract =
                    extractJsonStringValue(
                            response,
                            "extract"
                    );

            if (extract == null || extract.trim().isEmpty()) {

                return null;
            }

            String loweredExtract =
                    extract.toLowerCase();

            if (loweredExtract.contains("may refer to")
                    || loweredExtract.contains("can refer to")) {

                return null;
            }

            return extract;
        }

        catch (Exception ex) {

            return null;
        }
    }

    // ====================================
    // SIMPLEAI WIKIPEDIA TITLE SEARCH
    // ====================================
    private String searchWikipediaBestTitle(
            String question
    ) {

        try {

            String encoded =
                    URLEncoder.encode(
                            question,
                            StandardCharsets.UTF_8.toString()
                    );

            URL url =
                    new URL(
                            "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch="
                                    + encoded
                                    + "&format=json&utf8=1&srlimit=1"
                    );

            HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");

            connection.setConnectTimeout(8000);

            connection.setReadTimeout(10000);

            connection.setRequestProperty(
                    "User-Agent",
                    "WaterScriptSimpleAI/1.0 (educational local IDE)"
            );

            int code =
                    connection.getResponseCode();

            if (code < 200 || code >= 300) {

                connection.disconnect();

                return null;
            }

            String response =
                    readStreamAsText(
                            connection.getInputStream()
                    );

            connection.disconnect();

            return extractJsonStringValue(
                    response,
                    "title"
            );
        }

        catch (Exception ex) {

            return null;
        }
    }

    // ====================================
    // SIMPLEAI DUCKDUCKGO INSTANT ANSWER
    // ====================================
    private String searchDuckDuckGoAnswer(
            String question
    ) {

        try {

            String encoded =
                    URLEncoder.encode(
                            question,
                            StandardCharsets.UTF_8.toString()
                    );

            URL url =
                    new URL(
                            "https://api.duckduckgo.com/?q="
                                    + encoded
                                    + "&format=json&no_html=1&skip_disambig=1"
                    );

            HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");

            connection.setConnectTimeout(8000);

            connection.setReadTimeout(10000);

            connection.setRequestProperty(
                    "User-Agent",
                    "WaterScriptSimpleAI/1.0 (educational local IDE)"
            );

            int code =
                    connection.getResponseCode();

            if (code < 200 || code >= 300) {

                connection.disconnect();

                return null;
            }

            String response =
                    readStreamAsText(
                            connection.getInputStream()
                    );

            connection.disconnect();

            String answer =
                    extractJsonStringValue(
                            response,
                            "Answer"
                    );

            if (answer != null && !answer.trim().isEmpty()) {

                return answer;
            }

            String abstractText =
                    extractJsonStringValue(
                            response,
                            "AbstractText"
                    );

            if (abstractText != null && !abstractText.trim().isEmpty()) {

                return abstractText;
            }

            String definition =
                    extractJsonStringValue(
                            response,
                            "Definition"
                    );

            if (definition != null && !definition.trim().isEmpty()) {

                return definition;
            }

            return null;
        }

        catch (Exception ex) {

            return null;
        }
    }

    // ====================================
    // SIMPLEAI TOPIC EXTRACTOR
    // ====================================
    private String extractSimpleAITopic(
            String question
    ) {

        String topic =
                question.toLowerCase().trim();

        topic = topic.replace("?", "");
        topic = topic.replace(".", "");
        topic = topic.replace(",", "");
        topic = topic.replace("'", "");
        topic = topic.replace("\"", "");

        // Common short terms must be mapped to exact encyclopedia topics.
        // Otherwise Wikipedia may return disambiguation pages such as
        // "Python may refer to" or "AI may refer to".
        if (topic.equals("ai")
                || topic.equals("what is ai")
                || topic.equals("what is artificial intelligence")
                || topic.equals("artificial intelligence")
                || topic.equals("define ai")
                || topic.contains("ai nedir")
                || topic.contains("ai nədir")) {

            return "Artificial intelligence";
        }

        if (topic.equals("python")
                || topic.equals("what is python")
                || topic.equals("what is python programming language")
                || topic.contains("python programming")) {

            return "Python (programming language)";
        }

        if (topic.equals("java")
                || topic.equals("what is java")
                || topic.contains("java programming")) {

            return "Java (programming language)";
        }

        if (topic.equals("javascript")
                || topic.equals("what is javascript")) {

            return "JavaScript";
        }

        if (topic.contains("highest mountain")
                || topic.contains("tallest mountain")) {

            return "Mount Everest";
        }

        if (topic.contains("capital of azerbaijan")) {

            return "Baku";
        }

        if (topic.contains("capital of france")) {

            return "Paris";
        }

        String[] starters =
                {
                        "what is the ",
                        "what is ",
                        "who is the ",
                        "who is ",
                        "where is the ",
                        "where is ",
                        "explain the ",
                        "explain ",
                        "tell me about the ",
                        "tell me about ",
                        "define the ",
                        "define ",
                        "what are the ",
                        "what are "
                };

        for (String starter : starters) {

            if (topic.startsWith(starter)) {

                topic =
                        topic.substring(
                                starter.length()
                        ).trim();

                break;
            }
        }

        if (topic.isEmpty()) {

            return "";
        }

        String[] words =
                topic.split("\\s+");

        StringBuilder builder =
                new StringBuilder();

        for (String word : words) {

            if (word.isEmpty()) {

                continue;
            }

            if (builder.length() > 0) {

                builder.append(" ");
            }

            builder.append(
                    word.substring(0, 1).toUpperCase()
            );

            if (word.length() > 1) {

                builder.append(
                        word.substring(1)
                );
            }
        }

        return builder.toString();
    }

    // ====================================
    // READ STREAM AS TEXT
    // ====================================
    private String readStreamAsText(
            InputStream inputStream
    ) throws IOException {

        StringBuilder builder =
                new StringBuilder();

        try (
                BufferedReader reader =
                        new BufferedReader(
                                new InputStreamReader(
                                        inputStream,
                                        StandardCharsets.UTF_8
                                )
                        )
        ) {

            String line;

            while ((line = reader.readLine()) != null) {

                builder.append(line);
            }
        }

        return builder.toString();
    }

    // ====================================
    // SIMPLEAI FALLBACK ENGINE
    // ====================================
    private String runSimpleAIFallback(
            String question
    ) {

        if (question == null) {

            return "SimpleAI needs a question.";
        }

        String q =
                question.toLowerCase().trim();

        q = q.replace("?", "");
        q = q.replace(".", "");
        q = q.replace(",", "");

        if (q.equals("ai")
                || q.equals("what is ai")
                || q.equals("what is artificial intelligence")
                || q.contains("artificial intelligence")
                || q.contains("ai nedir")
                || q.contains("ai nədir")) {

            return "AI means Artificial Intelligence. It is a field of computer science that creates systems able to learn from data, recognize patterns, reason, and answer questions.";
        }

        if (q.equals("python")
                || q.equals("what is python")
                || q.contains("python programming")) {

            return "Python is a high-level programming language widely used for AI, data analysis, automation, web development, and education.";
        }

        if (q.equals("java")
                || q.equals("what is java")
                || q.contains("java programming")) {

            return "Java is a programming language used to build desktop, mobile, web, enterprise, and server applications.";
        }

        if (q.contains("machine learning")) {

            return "Machine learning is a part of AI where a system learns patterns from data and uses them to make predictions or decisions.";
        }

        if (q.contains("deep learning")) {

            return "Deep learning is a branch of machine learning that uses neural networks with many layers to learn complex patterns from data.";
        }

        if (q.contains("neural network")) {

            return "A neural network is an AI model inspired by the brain. It uses connected layers of units to transform inputs into outputs.";
        }

        if (q.contains("dataset")) {

            return "A dataset is a collection of data used to train, test, or evaluate an AI model.";
        }

        if (q.contains("model training")
                || q.contains("training")) {

            return "Model training is the process of showing data to an AI model so it can adjust its parameters and learn useful patterns.";
        }

        if (q.contains("highest mountain")
                || q.contains("tallest mountain")) {

            return "Mount Everest is the highest mountain in the world.";
        }

        if (q.contains("capital of azerbaijan")) {

            return "The capital of Azerbaijan is Baku.";
        }

        if (q.contains("capital of france")) {

            return "The capital of France is Paris.";
        }

        if (q.contains("ram")) {

            return "RAM is temporary computer memory used to store data and programs while they are running.";
        }

        if (q.contains("cpu")) {

            return "CPU means Central Processing Unit. It is the main processor that executes instructions in a computer.";
        }

        if (q.contains("gpu")) {

            return "GPU means Graphics Processing Unit. It is used for graphics rendering and parallel computing, including AI tasks.";
        }

        if (q.contains("internet")) {

            return "The Internet is a global network of connected computers that exchange information using standard communication protocols.";
        }

        if (q.contains("cybersecurity")) {

            return "Cybersecurity is the protection of computers, networks, systems, and data from digital attacks.";
        }

        return "No internet connection.";
    }

    // ====================================
    // JSON ESCAPE
    // ====================================
    private String escapeJson(
            String text
    ) {

        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // ====================================
    // JSON STRING VALUE EXTRACTOR
    // ====================================
    private String extractJsonStringValue(
            String json,
            String key
    ) {

        String pattern =
                "\"" + key + "\"";

        int keyIndex =
                json.indexOf(pattern);

        if (keyIndex < 0) {

            return null;
        }

        int colonIndex =
                json.indexOf(':', keyIndex + pattern.length());

        if (colonIndex < 0) {

            return null;
        }

        int startQuote =
                json.indexOf('"', colonIndex + 1);

        if (startQuote < 0) {

            return null;
        }

        StringBuilder result =
                new StringBuilder();

        boolean escaped = false;

        for (int i = startQuote + 1; i < json.length(); i++) {

            char c =
                    json.charAt(i);

            if (escaped) {

                if (c == 'n') {

                    result.append('\n');
                }

                else if (c == 'r') {

                    result.append('\r');
                }

                else if (c == 't') {

                    result.append('\t');
                }

                else {

                    result.append(c);
                }

                escaped = false;

                continue;
            }

            if (c == '\\') {

                escaped = true;

                continue;
            }

            if (c == '"') {

                return result.toString();
            }

            result.append(c);
        }

        return null;
    }


    // ====================================
    // LOGIC SPLITTER
    // ====================================
    private ArrayList<String> splitLogic(
            String text,
            String operator
    ) {

        ArrayList<String> result =
                new ArrayList<>();

        String regex =
                "\\s+" + operator + "\\s+";

        String[] parts =
                text.split(regex);

        for (String part : parts) {

            result.add(part);
        }

        return result;
    }

    // ====================================
    // FUNCTION CALL CHECK
    // ====================================
    private boolean isFunctionCallExpression(
            String expr
    ) {

        if (!expr.matches("[a-zA-Z_][a-zA-Z0-9_]*\\(.*\\)")) {

            return false;
        }

        String name =
                expr.substring(
                        0,
                        expr.indexOf('(')
                ).trim();

        return functions.containsKey(name);
    }

    // ====================================
    // RUN FUNCTION CALL EXPRESSION
    // ====================================
    private Object runFunctionCallExpression(
            String expr
    ) {

        String name =
                expr.substring(
                        0,
                        expr.indexOf('(')
                ).trim();

        String inside =
                expr.substring(
                        expr.indexOf('(') + 1,
                        expr.length() - 1
                ).trim();

        ArrayList<String> argTexts =
                inside.isEmpty()
                        ? new ArrayList<>()
                        : splitTopLevel(inside, ',');

        ArrayList<Object> argValues =
                new ArrayList<>();

        for (String argText : argTexts) {

            argValues.add(
                    solveValue(argText.trim())
            );
        }

        return callFunctionWithReturn(
                name,
                argValues
        );
    }

    // ====================================
    // CALL FUNCTION WITH RETURN AND LOCAL SCOPE
    // ====================================
    private Object callFunctionWithReturn(
            String functionName,
            ArrayList<Object> args
    ) {

        if (!functions.containsKey(functionName)) {

            throw new RuntimeException(
                    "Function "
                            + functionName
                            + " is not defined"
            );
        }

        ArrayList<String> params =
                functionParameters.containsKey(functionName)
                        ? functionParameters.get(functionName)
                        : new ArrayList<>();

        HashMap<String, Object> before =
                new HashMap<>(variables);

        for (int i = 0; i < params.size(); i++) {

            Object value =
                    i < args.size()
                            ? args.get(i)
                            : "";

            variables.put(
                    params.get(i),
                    value
            );
        }

        try {

            executeBlock(
                    functions.get(functionName)
            );
        }

        catch (ReturnSignal returnSignal) {

            variables.clear();

            variables.putAll(before);

            return returnSignal.value;
        }

        variables.clear();

        variables.putAll(before);

        return "";
    }

    // ====================================
    // ARRAY PUSH ENGINE
    // ====================================
    private void runArrayPush(
            String line
    ) {

        String inside =
                line.substring(
                        5,
                        line.length() - 1
                ).trim();

        ArrayList<String> args =
                splitTopLevel(inside, ',');

        if (args.size() != 2) {

            throw new RuntimeException("push needs array and value");
        }

        String arrayName =
                args.get(0).trim();

        Object object =
                variables.get(arrayName);

        if (!(object instanceof ArrayList)) {

            throw new RuntimeException(arrayName + " is not an array");
        }

        castArray(object).add(
                solveValue(args.get(1).trim())
        );
    }

    // ====================================
    // ARRAY POP ENGINE
    // ====================================
    private Object runArrayPop(
            String expr
    ) {

        String inside =
                expr.substring(
                        4,
                        expr.length() - 1
                ).trim();

        Object object =
                variables.get(inside);

        if (!(object instanceof ArrayList)) {

            throw new RuntimeException(inside + " is not an array");
        }

        ArrayList<Object> list =
                castArray(object);

        if (list.isEmpty()) {

            throw new RuntimeException("Array is empty");
        }

        return list.remove(list.size() - 1);
    }

    // ====================================
    // ARRAY SIZE ENGINE
    // ====================================
    private Object runArraySize(
            String expr
    ) {

        String inside =
                expr.substring(
                        5,
                        expr.length() - 1
                ).trim();

        Object object =
                solveValue(inside);

        if (object instanceof ArrayList) {

            return castArray(object).size();
        }

        return stringify(object).length();
    }

    // ====================================
    // CREATE CLASS INSTANCE
    // ====================================
    // ====================================
    // CREATE CLASS INSTANCE WITH CONSTRUCTOR
    // ====================================
    private Object createClassInstance(
            String expr
    ) {

        String clean =
                expr.substring(4).trim();

        int open =
                clean.indexOf('(');

        int close =
                clean.lastIndexOf(')');

        if (open < 0 || close < 0 || close < open) {

            throw new RuntimeException(
                    "Wrong new syntax. Use: new ClassName()"
            );
        }

        String className =
                clean.substring(0, open).trim();

        if (!classes.containsKey(className)) {

            throw new RuntimeException(
                    "Class not found: "
                            + className
            );
        }

        String inside =
                clean.substring(open + 1, close).trim();

        ArrayList<Object> args =
                new ArrayList<>();

        if (!inside.isEmpty()) {

            ArrayList<String> parts =
                    splitTopLevel(inside, ',');

            for (String part : parts) {

                args.add(
                        solveValue(part.trim())
                );
            }
        }

        LinkedHashMap<String, Object> object =
                new LinkedHashMap<>();

        object.put("__class", className);

        runConstructorIfExists(object, className, args);

        return object;
    }


    // ====================================
    // BREAK SIGNAL
    // ====================================
    private static class BreakSignal extends RuntimeException {
    }

    // ====================================
    // CONTINUE SIGNAL
    // ====================================
    private static class ContinueSignal extends RuntimeException {
    }

    // ====================================
    // RETURN SIGNAL
    // ====================================
    private static class ReturnSignal extends RuntimeException {

        Object value;

        ReturnSignal(Object value) {

            this.value = value;
        }
    }

    // ====================================
    // NEW PLUS DIALOG
    // ====================================
    private void showNewPlusDialog() {

        String[] options =
                {
                        "WS Project",
                        "WS File",
                        "Open Project Folder"
                };

        String choice =
                (String) JOptionPane.showInputDialog(
                        this,
                        "Choose what you want to create:",
                        "New +",
                        JOptionPane.PLAIN_MESSAGE,
                        null,
                        options,
                        options[0]
                );

        if (choice == null) {

            return;
        }

        if (choice.equals("WS Project")) {

            createNewProjectDialog();
        }

        else if (choice.equals("WS File")) {

            createNewWsFileDialog();
        }

        else if (choice.equals("Open Project Folder")) {

            openProjectFolderDialog();
        }
    }

    // ====================================
    // CREATE NEW PROJECT DIALOG
    // ====================================
    private void createNewProjectDialog() {

        JTextField projectNameField =
                new JTextField();

        JTextField locationField =
                new JTextField(
                        System.getProperty("user.home")
                                + File.separator
                                + "Desktop"
                );

        JButton browseButton =
                new JButton("Browse...");

        browseButton.addActionListener(e -> {

            JFileChooser chooser =
                    new JFileChooser();

            chooser.setFileSelectionMode(
                    JFileChooser.DIRECTORIES_ONLY
            );

            int result =
                    chooser.showOpenDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {

                locationField.setText(
                        chooser.getSelectedFile()
                                .getAbsolutePath()
                );
            }
        });

        JPanel locationPanel =
                new JPanel(
                        new BorderLayout(5,5)
                );

        locationPanel.add(
                locationField,
                BorderLayout.CENTER
        );

        locationPanel.add(
                browseButton,
                BorderLayout.EAST
        );

        JPanel panel =
                new JPanel(
                        new GridLayout(0,1,6,6)
                );

        panel.add(
                new JLabel("Project name:")
        );

        panel.add(
                projectNameField
        );

        panel.add(
                new JLabel("Project location:")
        );

        panel.add(
                locationPanel
        );

        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        panel,
                        "Create WS Project",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

        if (choice != JOptionPane.OK_OPTION) {

            return;
        }

        String projectName =
                projectNameField.getText().trim();

        String location =
                locationField.getText().trim();

        if (projectName.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Project name cannot be empty."
            );

            return;
        }

        if (!projectName.matches("[a-zA-Z_][a-zA-Z0-9_\\- ]*")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Wrong project name. Use letters, numbers, space, _ or -."
            );

            return;
        }

        File root =
                new File(location);

        File projectDir =
                new File(root, projectName);

        if (!projectDir.exists()) {

            boolean created =
                    projectDir.mkdirs();

            if (!created) {

                JOptionPane.showMessageDialog(
                        this,
                        "Project folder could not be created."
                );

                return;
            }
        }

        File srcDir =
                new File(projectDir, "src");

        if (!srcDir.exists()) {

            srcDir.mkdirs();
        }

        File mainFile =
                new File(srcDir, "main.ws");

        if (!mainFile.exists()) {

            try {

                FileWriter writer =
                        new FileWriter(mainFile);

                writer.write(
                        "print(\"Welcome to "
                                + projectName
                                + "\")\n"
                );

                writer.close();
            }

            catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Main file could not be created."
                );
            }
        }

        currentProjectDirectory =
                projectDir;

        currentFile =
                mainFile;

        refreshProjectTree();

        openFileInEditor(mainFile);

        setTitle(
                "💧 WaterScript - "
                        + projectName
        );
    }

    // ====================================
    // CREATE NEW WS FILE DIALOG
    // ====================================
    private void createNewWsFileDialog() {

        if (currentProjectDirectory == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Create or open a WS Project first."
            );

            return;
        }

        JTextField fileNameField =
                new JTextField("newFile");

        JCheckBox openAfterCreate =
                new JCheckBox(
                        "Open file after create",
                        true
                );

        JPanel panel =
                new JPanel(
                        new GridLayout(0,1,6,6)
                );

        panel.add(
                new JLabel("WS file name:")
        );

        panel.add(
                fileNameField
        );

        panel.add(
                openAfterCreate
        );

        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        panel,
                        "Create WS File",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

        if (choice != JOptionPane.OK_OPTION) {

            return;
        }

        String fileName =
                fileNameField.getText().trim();

        if (fileName.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "File name cannot be empty."
            );

            return;
        }

        if (!fileName.endsWith(".ws")) {

            fileName =
                    fileName + ".ws";
        }

        if (!fileName.matches("[a-zA-Z_][a-zA-Z0-9_\\- ]*\\.ws")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Wrong file name. It must end with .ws"
            );

            return;
        }

        File srcDir =
                new File(currentProjectDirectory, "src");

        if (!srcDir.exists()) {

            srcDir.mkdirs();
        }

        File wsFile =
                new File(srcDir, fileName);

        if (wsFile.exists()) {

            JOptionPane.showMessageDialog(
                    this,
                    "This file already exists."
            );

            return;
        }

        try {

            FileWriter writer =
                    new FileWriter(wsFile);

            writer.write(
                    "// "
                            + fileName
                            + "\n"
            );

            writer.close();

            refreshProjectTree();

            if (openAfterCreate.isSelected()) {

                openFileInEditor(wsFile);
            }
        }

        catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "WS file could not be created."
            );
        }
    }

    // ====================================
    // OPEN PROJECT FOLDER DIALOG
    // ====================================
    private void openProjectFolderDialog() {

        JFileChooser chooser =
                new JFileChooser();

        chooser.setFileSelectionMode(
                JFileChooser.DIRECTORIES_ONLY
        );

        int result =
                chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            currentProjectDirectory =
                    chooser.getSelectedFile();

            refreshProjectTree();

            setTitle(
                    "💧 WaterScript - "
                            + currentProjectDirectory.getName()
            );
        }
    }

    // ====================================
    // REFRESH PROJECT TREE
    // ====================================
    private void refreshProjectTree() {

        if (currentProjectDirectory == null) {

            projectRootNode =
                    new DefaultMutableTreeNode(
                            "No project"
                    );
        }

        else {

            projectRootNode =
                    buildFileTree(
                            currentProjectDirectory
                    );
        }

        projectTreeModel.setRoot(
                projectRootNode
        );

        projectTreeModel.reload();

        for (int i = 0; i < projectTree.getRowCount(); i++) {

            projectTree.expandRow(i);
        }
    }

    // ====================================
    // BUILD FILE TREE
    // ====================================
    private DefaultMutableTreeNode buildFileTree(
            File file
    ) {

        DefaultMutableTreeNode node =
                new DefaultMutableTreeNode(
                        file
                );

        if (file.isDirectory()) {

            File[] children =
                    file.listFiles();

            if (children != null) {

                java.util.Arrays.sort(
                        children,
                        (a,b) -> a.getName().compareToIgnoreCase(b.getName())
                );

                for (File child : children) {

                    node.add(
                            buildFileTree(child)
                    );
                }
            }
        }

        return node;
    }


    // ====================================
    // PROJECT TREE CONTEXT MENU
    // ====================================
    private void showProjectTreeContextMenu(
            MouseEvent e
    ) {

        TreePath path =
                projectTree.getPathForLocation(
                        e.getX(),
                        e.getY()
                );

        if (path == null) {

            return;
        }

        projectTree.setSelectionPath(path);

        DefaultMutableTreeNode node =
                (DefaultMutableTreeNode) path.getLastPathComponent();

        Object userObject =
                node.getUserObject();

        if (!(userObject instanceof File)) {

            return;
        }

        File selectedFile =
                (File) userObject;

        JPopupMenu menu =
                new JPopupMenu();

        JMenuItem renameItem =
                new JMenuItem("Rename");

        JMenuItem deleteItem =
                new JMenuItem("Delete");

        renameItem.addActionListener(event -> {

            renameProjectItem(selectedFile);
        });

        deleteItem.addActionListener(event -> {

            deleteProjectItem(selectedFile);
        });

        menu.add(renameItem);

        menu.add(deleteItem);

        menu.show(
                projectTree,
                e.getX(),
                e.getY()
        );
    }

    // ====================================
    // RENAME PROJECT ITEM
    // ====================================
    private void renameProjectItem(
            File selectedFile
    ) {

        if (selectedFile == null) {

            return;
        }

        String oldName =
                selectedFile.getName();

        String newName =
                JOptionPane.showInputDialog(
                        this,
                        "Enter new name:",
                        oldName
                );

        if (newName == null) {

            return;
        }

        newName =
                newName.trim();

        if (newName.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Name cannot be empty."
            );

            return;
        }

        if (selectedFile.isFile() && oldName.endsWith(".ws") && !newName.endsWith(".ws")) {

            newName =
                    newName + ".ws";
        }

        if (!newName.matches("[a-zA-Z_][a-zA-Z0-9_\\- ]*(\\.ws)?")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Wrong name. Use letters, numbers, space, _ or -."
            );

            return;
        }

        File newFile =
                new File(
                        selectedFile.getParentFile(),
                        newName
                );

        if (newFile.exists()) {

            JOptionPane.showMessageDialog(
                    this,
                    "A file or folder with this name already exists."
            );

            return;
        }

        boolean renamed =
                selectedFile.renameTo(newFile);

        if (!renamed) {

            JOptionPane.showMessageDialog(
                    this,
                    "Rename failed."
            );

            return;
        }

        if (currentFile != null && selectedFile.equals(currentFile)) {

            currentFile =
                    newFile;
        }

        if (currentProjectDirectory != null && selectedFile.equals(currentProjectDirectory)) {

            currentProjectDirectory =
                    newFile;

            setTitle(
                    "💧 WaterScript - "
                            + currentProjectDirectory.getName()
            );
        }

        refreshProjectTree();

        output.append(
                "[INFO] Renamed to: "
                        + newName
                        + "\n"
        );
    }

    // ====================================
    // DELETE PROJECT ITEM
    // ====================================
    private void deleteProjectItem(
            File selectedFile
    ) {

        if (selectedFile == null) {

            return;
        }

        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to delete '"
                                + selectedFile.getName()
                                + "'?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

        if (choice != JOptionPane.YES_OPTION) {

            return;
        }

        boolean deleted =
                deleteRecursively(selectedFile);

        if (!deleted) {

            JOptionPane.showMessageDialog(
                    this,
                    "Delete failed."
            );

            return;
        }

        if (currentFile != null && isSameOrChild(selectedFile, currentFile)) {

            currentFile =
                    null;

            editor.setText("");
        }

        if (currentProjectDirectory != null && selectedFile.equals(currentProjectDirectory)) {

            currentProjectDirectory =
                    null;

            currentFile =
                    null;

            editor.setText("");

            setTitle("💧 WaterScript");
        }

        refreshProjectTree();

        output.append(
                "[INFO] Deleted: "
                        + selectedFile.getName()
                        + "\n"
        );
    }

    // ====================================
    // DELETE RECURSIVELY
    // ====================================
    private boolean deleteRecursively(
            File file
    ) {

        if (file == null || !file.exists()) {

            return false;
        }

        if (file.isDirectory()) {

            File[] children =
                    file.listFiles();

            if (children != null) {

                for (File child : children) {

                    boolean childDeleted =
                            deleteRecursively(child);

                    if (!childDeleted) {

                        return false;
                    }
                }
            }
        }

        return file.delete();
    }

    // ====================================
    // SAME OR CHILD CHECK
    // ====================================
    private boolean isSameOrChild(
            File parent,
            File child
    ) {

        try {

            String parentPath =
                    parent.getCanonicalPath();

            String childPath =
                    child.getCanonicalPath();

            return childPath.equals(parentPath)
                    ||
                    childPath.startsWith(
                            parentPath
                                    + File.separator
                    );
        }

        catch (Exception ex) {

            return false;
        }
    }

    // ====================================
    // OPEN SELECTED PROJECT FILE
    // ====================================
    private void openSelectedProjectFile() {

        TreePath path =
                projectTree.getSelectionPath();

        if (path == null) {

            return;
        }

        DefaultMutableTreeNode node =
                (DefaultMutableTreeNode) path.getLastPathComponent();

        Object userObject =
                node.getUserObject();

        if (!(userObject instanceof File)) {

            return;
        }

        File file =
                (File) userObject;

        if (file.isFile()) {

            openFileInEditor(file);
        }
    }

    // ====================================
    // OPEN FILE IN EDITOR
    // ====================================
    private void openFileInEditor(
            File file
    ) {

        try {

            String content =
                    new String(
                            Files.readAllBytes(
                                    file.toPath()
                            ),
                            StandardCharsets.UTF_8
                    );

            editor.setText(content);

            currentFile =
                    file;

            currentProjectDirectory =
                    file.getParentFile();

            output.append(
                    "[INFO] Opened: "
                            + file.getAbsolutePath()
                            + "\n"
            );

            refreshProjectTree();

            syntaxHighlight();
        }

        catch (Exception ex) {

            output.append(
                    "[ERROR] Open failed: "
                            + ex.getMessage()
                            + "\n"
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Open Error:\n"
                            + ex.getMessage()
            );
        }
    }

    // ====================================
    // TREE FILE NAME DISPLAY
    // ====================================
    private String fileDisplayName(
            Object object
    ) {

        if (object instanceof File) {

            File file =
                    (File) object;

            return file.getName();
        }

        return object.toString();
    }



    // ====================================
    // AI FIT METHOD CALL CHECK
    // ====================================
    private boolean isAiFitMethodCall(
            String line
    ) {

        return line.matches(
                "[a-zA-Z_][a-zA-Z0-9_]*\\.fit\\(.*\\)"
        );
    }

    // ====================================
    // AI PREDICT METHOD CALL CHECK
    // ====================================
    private boolean isAiPredictMethodCall(
            String expr
    ) {

        return expr.matches(
                "[a-zA-Z_][a-zA-Z0-9_]*\\.predict\\(.*\\)"
        );
    }

    // ====================================
    // AI FIT PYTHON STYLE ENGINE
    // ====================================
    private void runAiFitMethodCall(
            String line
    ) {

        int dotIndex =
                line.indexOf(".fit(");

        String modelName =
                line.substring(
                        0,
                        dotIndex
                ).trim();

        String inside =
                line.substring(
                        dotIndex + 5,
                        line.length() - 1
                ).trim();

        String convertedLine =
                "fit("
                        + modelName
                        + ","
                        + inside
                        + ")";

        runAiFit(convertedLine);
    }

    // ====================================
    // AI PREDICT PYTHON STYLE ENGINE
    // ====================================
    private Object runAiPredictMethodCall(
            String expr
    ) {

        int dotIndex =
                expr.indexOf(".predict(");

        String modelName =
                expr.substring(
                        0,
                        dotIndex
                ).trim();

        String inside =
                expr.substring(
                        dotIndex + 9,
                        expr.length() - 1
                ).trim();

        String convertedExpression =
                "predict("
                        + modelName
                        + ","
                        + inside
                        + ")";

        return runAiPredict(convertedExpression);
    }

    // ====================================
    // AI MODEL CREATOR
    // ====================================
    private LinkedHashMap<String, Object> createAiModel() {

        LinkedHashMap<String, Object> model =
                new LinkedHashMap<>();

        model.put("type", "LinearRegression");

        model.put("trained", "false");

        model.put("slope", 0);

        model.put("intercept", 0);

        model.put("samples", 0);

        return model;
    }

    // ====================================
    // AI FIT ENGINE
    // ====================================
    private void runAiFit(
            String line
    ) {

        String inside =
                line.substring(
                        4,
                        line.length() - 1
                ).trim();

        ArrayList<String> args =
                splitTopLevel(inside, ',');

        if (args.size() != 3) {

            output.append(
                    "[ERROR] fit needs 3 values: fit(model, x, y)\n"
            );

            return;
        }

        String modelName =
                args.get(0).trim();

        if (!variables.containsKey(modelName)) {

            output.append(
                    "[ERROR] "
                            + modelName
                            + " is not defined\n"
            );

            return;
        }

        Object modelObject =
                variables.get(modelName);

        if (!(modelObject instanceof LinkedHashMap)) {

            output.append(
                    "[ERROR] "
                            + modelName
                            + " is not an AI model\n"
            );

            return;
        }

        Object xObject =
                solveValue(args.get(1).trim());

        Object yObject =
                solveValue(args.get(2).trim());

        if (!(xObject instanceof ArrayList) || !(yObject instanceof ArrayList)) {

            output.append(
                    "[ERROR] fit needs arrays for x and y\n"
            );

            return;
        }

        ArrayList<Object> xList =
                castArray(xObject);

        ArrayList<Object> yList =
                castArray(yObject);

        if (xList.size() != yList.size() || xList.isEmpty()) {

            output.append(
                    "[ERROR] x and y must have the same non-zero size\n"
            );

            return;
        }

        double sumX = 0;

        double sumY = 0;

        for (int i = 0; i < xList.size(); i++) {

            sumX += toDoubleValue(xList.get(i));

            sumY += toDoubleValue(yList.get(i));
        }

        double meanX =
                sumX / xList.size();

        double meanY =
                sumY / yList.size();

        double numerator = 0;

        double denominator = 0;

        for (int i = 0; i < xList.size(); i++) {

            double x =
                    toDoubleValue(xList.get(i));

            double y =
                    toDoubleValue(yList.get(i));

            numerator +=
                    (x - meanX) * (y - meanY);

            denominator +=
                    (x - meanX) * (x - meanX);
        }

        double slope = 0;

        if (denominator != 0) {

            slope =
                    numerator / denominator;
        }

        double intercept =
                meanY - slope * meanX;

        LinkedHashMap<String, Object> model =
                castObject(modelObject);

        model.put("trained", "true");

        model.put("slope", formatNumber(slope));

        model.put("intercept", formatNumber(intercept));

        model.put("samples", xList.size());

        output.append(
                "[INFO] AI model trained\n"
        );
    }

    // ====================================
    // AI PREDICT ENGINE
    // ====================================
    private Object runAiPredict(
            String expr
    ) {

        String inside =
                expr.substring(
                        8,
                        expr.length() - 1
                ).trim();

        ArrayList<String> args =
                splitTopLevel(inside, ',');

        if (args.size() != 2) {

            throw new RuntimeException(
                    "predict needs 2 values: predict(model, value)"
            );
        }

        String modelName =
                args.get(0).trim();

        if (!variables.containsKey(modelName)) {

            throw new RuntimeException(
                    modelName
                            + " is not defined"
            );
        }

        Object modelObject =
                variables.get(modelName);

        if (!(modelObject instanceof LinkedHashMap)) {

            throw new RuntimeException(
                    modelName
                            + " is not an AI model"
            );
        }

        LinkedHashMap<String, Object> model =
                castObject(modelObject);

        String trained =
                stringify(model.get("trained"));

        if (!trained.equals("true")) {

            throw new RuntimeException(
                    modelName
                            + " is not trained"
            );
        }

        Object inputObject =
                solveValue(args.get(1).trim());

        double x;

        if (inputObject instanceof ArrayList) {

            ArrayList<Object> inputList =
                    castArray(inputObject);

            if (inputList.isEmpty()) {

                throw new RuntimeException(
                        "predict input array is empty"
                );
            }

            x =
                    toDoubleValue(inputList.get(0));
        }

        else {

            x =
                    toDoubleValue(inputObject);
        }

        double slope =
                toDoubleValue(model.get("slope"));

        double intercept =
                toDoubleValue(model.get("intercept"));

        double result =
                slope * x + intercept;

        return formatNumber(result);
    }

    // ====================================
    // VALUE TO DOUBLE
    // ====================================
    private double toDoubleValue(
            Object value
    ) {

        String text =
                stringify(value).trim();

        if (!isNumber(text)) {

            throw new RuntimeException(
                    text
                            + " is not numeric"
            );
        }

        return Double.parseDouble(text);
    }

    // ====================================
    // AI FIT PREDICT TEMPLATE
    // ====================================
    private String aiFitPredictTemplate() {

        return "\n"
                + "// ===============================\n"
                + "// AI FIT / PREDICT TEMPLATE\n"
                + "// Python style idea: model.fit(x, y), model.predict(value)\n"
                + "// WaterScript style: fit(model, x, y), predict(model, value)\n"
                + "// ===============================\n"
                + "\n"
                + "add x = [1, 2, 3, 4, 5]\n"
                + "add y = [2, 4, 6, 8, 10]\n"
                + "\n"
                + "add model = aiModel()\n"
                + "\n"
                + "fit(model, x, y)\n"
                + "\n"
                + "add result = predict(model, 7)\n"
                + "\n"
                + "print(\"AI prediction result:\")\n"
                + "print(result)\n";
    }

    // ====================================
    // SAVE FILE
    // ====================================
    private void saveFile() {

        try {

            if (currentFile == null) {

                JFileChooser chooser =
                        new JFileChooser();

                chooser.setDialogTitle(
                        "Save WaterScript file"
                );

                chooser.setFileFilter(
                        new FileNameExtensionFilter(
                                "WaterScript / Text / Java (*.ws, *.txt, *.java)",
                                "ws",
                                "txt",
                                "java"
                        )
                );

                if (currentProjectDirectory != null) {

                    chooser.setCurrentDirectory(
                            currentProjectDirectory
                    );
                }

                int result =
                        chooser.showSaveDialog(this);

                if (result != JFileChooser.APPROVE_OPTION) {

                    output.append(
                            "[INFO] Save cancelled\n"
                    );

                    return;
                }

                File selected =
                        chooser.getSelectedFile();

                String name =
                        selected.getName();

                if (
                        !name.endsWith(".ws")
                                &&
                                !name.endsWith(".txt")
                                &&
                                !name.endsWith(".java")
                ) {

                    selected =
                            new File(
                                    selected.getParentFile(),
                                    selected.getName()
                                            + ".ws"
                            );
                }

                currentFile =
                        selected;
            }

            File parent =
                    currentFile.getParentFile();

            if (parent != null && !parent.exists()) {

                parent.mkdirs();
            }

            Files.write(
                    currentFile.toPath(),
                    editor.getText().getBytes(
                            StandardCharsets.UTF_8
                    )
            );

            output.append(
                    "[INFO] Saved: "
                            + currentFile.getAbsolutePath()
                            + "\n"
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Saved successfully:\n"
                            + currentFile.getAbsolutePath()
            );

            if (currentProjectDirectory == null) {

                currentProjectDirectory =
                        currentFile.getParentFile();
            }

            refreshProjectTree();
        }

        catch (Exception ex) {

            output.append(
                    "[ERROR] Save failed: "
                            + ex.getMessage()
                            + "\n"
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Save Error:\n"
                            + ex.getMessage()
            );
        }
    }

    // ====================================
    // LOAD FILE
    // ====================================
    private void loadFile() {

        JFileChooser chooser =
                new JFileChooser();

        chooser.setDialogTitle(
                "Open WaterScript file"
        );

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "WaterScript / Text / Java (*.ws, *.txt, *.java)",
                        "ws",
                        "txt",
                        "java"
                )
        );

        if (currentProjectDirectory != null) {

            chooser.setCurrentDirectory(
                    currentProjectDirectory
            );
        }

        int result =
                chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            openFileInEditor(
                    chooser.getSelectedFile()
            );
        }

        else {

            output.append(
                    "[INFO] Load cancelled\n"
            );
        }
    }
    // ====================================
    // BLOCK RESULT CLASS
    // ====================================
    private static class BlockResult {

        ArrayList<String> commands;

        int endIndex;

        BlockResult(
                ArrayList<String> commands,
                int endIndex
        ) {

            this.commands = commands;

            this.endIndex = endIndex;
        }
    }

    // WATER SCRIPT LANGUAGE GUIDE LINE 0001: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0002: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0003: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0004: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0005: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0006: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0007: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0008: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0009: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0010: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0011: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0012: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0013: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0014: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0015: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0016: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0017: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0018: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0019: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0020: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0021: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0022: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0023: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0024: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0025: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0026: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0027: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0028: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0029: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0030: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0031: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0032: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0033: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0034: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0035: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0036: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0037: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0038: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0039: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0040: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0041: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0042: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0043: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0044: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0045: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0046: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0047: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0048: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0049: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0050: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0051: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0052: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0053: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0054: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0055: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0056: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0057: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0058: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0059: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0060: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0061: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0062: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0063: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0064: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0065: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0066: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0067: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0068: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0069: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0070: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0071: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0072: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0073: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0074: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0075: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0076: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0077: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0078: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0079: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0080: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0081: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0082: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0083: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0084: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0085: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0086: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0087: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0088: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0089: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0090: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0091: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0092: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0093: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0094: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0095: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0096: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0097: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0098: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0099: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0100: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0101: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0102: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0103: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0104: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0105: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0106: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0107: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0108: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0109: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0110: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0111: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0112: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0113: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0114: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0115: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0116: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0117: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0118: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0119: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0120: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0121: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0122: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0123: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0124: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0125: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0126: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0127: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0128: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0129: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0130: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0131: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0132: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0133: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0134: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0135: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0136: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0137: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0138: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0139: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0140: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0141: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0142: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0143: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0144: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0145: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0146: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0147: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0148: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0149: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0150: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0151: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0152: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0153: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0154: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0155: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0156: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0157: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0158: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0159: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0160: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0161: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0162: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0163: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0164: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0165: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0166: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0167: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0168: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0169: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0170: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0171: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0172: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0173: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0174: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0175: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0176: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0177: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0178: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0179: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0180: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0181: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0182: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0183: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0184: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0185: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0186: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0187: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0188: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0189: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0190: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0191: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0192: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0193: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0194: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0195: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0196: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0197: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0198: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0199: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0200: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0201: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0202: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0203: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0204: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0205: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0206: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0207: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0208: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0209: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0210: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0211: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0212: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0213: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0214: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0215: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0216: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0217: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0218: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0219: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0220: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0221: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0222: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0223: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0224: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0225: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0226: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0227: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0228: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0229: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0230: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0231: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0232: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0233: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0234: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0235: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0236: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0237: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0238: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0239: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0240: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0241: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0242: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0243: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0244: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0245: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0246: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0247: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0248: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0249: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0250: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0251: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0252: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0253: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0254: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0255: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0256: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0257: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0258: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0259: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0260: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0261: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0262: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0263: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0264: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0265: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0266: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0267: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0268: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0269: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0270: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0271: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0272: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0273: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0274: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0275: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0276: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0277: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0278: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0279: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0280: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0281: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0282: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0283: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0284: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0285: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0286: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0287: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0288: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0289: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0290: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0291: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0292: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0293: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0294: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0295: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0296: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0297: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0298: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0299: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0300: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0301: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0302: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0303: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0304: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0305: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0306: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0307: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0308: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0309: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0310: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0311: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0312: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0313: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0314: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0315: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0316: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0317: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0318: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0319: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0320: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0321: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0322: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0323: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0324: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0325: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0326: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0327: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0328: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0329: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0330: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0331: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0332: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0333: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0334: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0335: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0336: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0337: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0338: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0339: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0340: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0341: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0342: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0343: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0344: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0345: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0346: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0347: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0348: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0349: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0350: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0351: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0352: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0353: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0354: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0355: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0356: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0357: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0358: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0359: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0360: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0361: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0362: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0363: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0364: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0365: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0366: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0367: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0368: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0369: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0370: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0371: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0372: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0373: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0374: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0375: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0376: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0377: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0378: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0379: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0380: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0381: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0382: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0383: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0384: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0385: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0386: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0387: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0388: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0389: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0390: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0391: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0392: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0393: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0394: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0395: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0396: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0397: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0398: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0399: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0400: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0401: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0402: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0403: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0404: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0405: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0406: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0407: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0408: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0409: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0410: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0411: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0412: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0413: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0414: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0415: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0416: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0417: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0418: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0419: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0420: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0421: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0422: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0423: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0424: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0425: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0426: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0427: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0428: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0429: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0430: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0431: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0432: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0433: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0434: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0435: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0436: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0437: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0438: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0439: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0440: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0441: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0442: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0443: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0444: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0445: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0446: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0447: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0448: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0449: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0450: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0451: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0452: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0453: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0454: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0455: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0456: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0457: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0458: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0459: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0460: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0461: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0462: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0463: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0464: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0465: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0466: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0467: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0468: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0469: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0470: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0471: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0472: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0473: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0474: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0475: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0476: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0477: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0478: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0479: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0480: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0481: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0482: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0483: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0484: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0485: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0486: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0487: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0488: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0489: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0490: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0491: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0492: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0493: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0494: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0495: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0496: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0497: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0498: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0499: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0500: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0501: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0502: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0503: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0504: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0505: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0506: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0507: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0508: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0509: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0510: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0511: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0512: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0513: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0514: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0515: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0516: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0517: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0518: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0519: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0520: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0521: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0522: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0523: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0524: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0525: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0526: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0527: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0528: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0529: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0530: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0531: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0532: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0533: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0534: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0535: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0536: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0537: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0538: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0539: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0540: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0541: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0542: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0543: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0544: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0545: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0546: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0547: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0548: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0549: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0550: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0551: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0552: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0553: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0554: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0555: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0556: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0557: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0558: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0559: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0560: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0561: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0562: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0563: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0564: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0565: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0566: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0567: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0568: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0569: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0570: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0571: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0572: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0573: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0574: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0575: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0576: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0577: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0578: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0579: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0580: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0581: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0582: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0583: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0584: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0585: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0586: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0587: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0588: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0589: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0590: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0591: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0592: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0593: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0594: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0595: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0596: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0597: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0598: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0599: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0600: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0601: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0602: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0603: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0604: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0605: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0606: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0607: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0608: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0609: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0610: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0611: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0612: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0613: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0614: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0615: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0616: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0617: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0618: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0619: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0620: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0621: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0622: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0623: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0624: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0625: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0626: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0627: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0628: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0629: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0630: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0631: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0632: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0633: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0634: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0635: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0636: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0637: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0638: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0639: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0640: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0641: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0642: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0643: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0644: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0645: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0646: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0647: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0648: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0649: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0650: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0651: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0652: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0653: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0654: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0655: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0656: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0657: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0658: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0659: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0660: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0661: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0662: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0663: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0664: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0665: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0666: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0667: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0668: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0669: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0670: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0671: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0672: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0673: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0674: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0675: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0676: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0677: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0678: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0679: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0680: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0681: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0682: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0683: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0684: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0685: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0686: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0687: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0688: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0689: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0690: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0691: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0692: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0693: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0694: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0695: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0696: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0697: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0698: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0699: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0700: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0701: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0702: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0703: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0704: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0705: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0706: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0707: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0708: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0709: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0710: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0711: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0712: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0713: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0714: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0715: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0716: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0717: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0718: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0719: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0720: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0721: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0722: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0723: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0724: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0725: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0726: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0727: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0728: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0729: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0730: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0731: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0732: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0733: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0734: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0735: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0736: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0737: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0738: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0739: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0740: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0741: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0742: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0743: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0744: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0745: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0746: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0747: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0748: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0749: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0750: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0751: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0752: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0753: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0754: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0755: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0756: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0757: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0758: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0759: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0760: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0761: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0762: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0763: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0764: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0765: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0766: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0767: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0768: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0769: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0770: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0771: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0772: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0773: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0774: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0775: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0776: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0777: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0778: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0779: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0780: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0781: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0782: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0783: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0784: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0785: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0786: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0787: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0788: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0789: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0790: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0791: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0792: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0793: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0794: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0795: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0796: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0797: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0798: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0799: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0800: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0801: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0802: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0803: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0804: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0805: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0806: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0807: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0808: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0809: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0810: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0811: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0812: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0813: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0814: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0815: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0816: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0817: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0818: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0819: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0820: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0821: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0822: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0823: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0824: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0825: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0826: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0827: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0828: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0829: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0830: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0831: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0832: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0833: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0834: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0835: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0836: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0837: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0838: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0839: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0840: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0841: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0842: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0843: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0844: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0845: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0846: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0847: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0848: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0849: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0850: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0851: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0852: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0853: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0854: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0855: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0856: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0857: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0858: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0859: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0860: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0861: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0862: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0863: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0864: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0865: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0866: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0867: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0868: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0869: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0870: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0871: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0872: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0873: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0874: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0875: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0876: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0877: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0878: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0879: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0880: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0881: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0882: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0883: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0884: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0885: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0886: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0887: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0888: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0889: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0890: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0891: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE   0892: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0893: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0894: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0895: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0896: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0897: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0898: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0899: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.
    // WATER SCRIPT LANGUAGE GUIDE LINE 0900: arrays, objects, add, set, if { }, for wave { }, def { } are documented here.


    // ====================================
    // WATERSCRIPT PROFESSIONAL LANGUAGE NOTES
    // ====================================
    // Feature 001: variables with add
    // Feature 002: updating values with set
    // Feature 003: numbers
    // Feature 004: strings
    // Feature 005: booleans
    // Feature 006: null
    // Feature 007: arrays
    // Feature 008: objects
    // Feature 009: array indexing
    // Feature 010: object fields
    // Feature 011: functions
    // Feature 012: parameters
    // Feature 013: return
    // Feature 014: if / else
    // Feature 015: and / or / not
    // Feature 016: for wave loops
    // Feature 017: while loops
    // Feature 018: break
    // Feature 019: continue
    // Feature 020: try / catch
    // Feature 021: throw
    // Feature 022: switch / case / default
    // Feature 023: class
    // Feature 024: new object
    // Feature 025: import
    // Feature 026: length
    // Feature 027: upper
    // Feature 028: lower
    // Feature 029: contains
    // Feature 030: startsWith
    // Feature 031: endsWith
    // Feature 032: replace
    // Feature 033: substring
    // Feature 034: push
    // Feature 035: pop
    // Feature 036: size
    // Feature 037: readFile
    // Feature 038: writeFile
    // Feature 039: appendFile
    // Feature 040: existsFile
    // Feature 041: deleteFile
    // Feature 042: random
    // Feature 043: now
    // Feature 044: typeOf
    // Feature 045: clearOutput
    // Feature 046: SimpleAI
    // Feature 047: brainModel
    // Feature 048: teach
    // Feature 049: learn
    // Feature 050: guess
    // Feature 051: answerAI
    // Feature 052: predictAI
    // Feature 053: internetAI
    // Feature 054: knowledgeSize
    // Feature 055: Wikipedia summary search
    // Feature 056: Wikipedia title search
    // Feature 057: DuckDuckGo instant answer
    // Feature 058: tokenization
    // Feature 059: tensors
    // Feature 060: dot product
    // Feature 061: dense layer
    // Feature 062: relu
    // Feature 063: sigmoid
    // Feature 064: mse
    // Feature 065: trainLinear
    // ====================================
    // MAIN
    // ====================================

    // ====================================
    // ENGLISH HELP / REFERENCE DIALOG
    // ====================================
    private void showEnglishReferenceDialog() {

        JTextArea help =
                new JTextArea();

        help.setEditable(false);

        help.setFont(
                new Font(
                        "Consolas",
                        Font.PLAIN,
                        13
                )
        );

        help.setText(
                waterScriptReferenceText()
        );

        help.setCaretPosition(0);

        JScrollPane scroll =
                new JScrollPane(help);

        scroll.setPreferredSize(
                new Dimension(900, 650)
        );

        JOptionPane.showMessageDialog(
                this,
                scroll,
                "WaterScript English Reference",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ====================================
    // WATERSCRIPT ENGLISH REFERENCE TEXT
    // ====================================
    private String waterScriptReferenceText() {

        return ""
                + "WATERSCRIPT LANGUAGE REFERENCE\n"
                + "================================\n\n"
                + "BASIC COMMANDS\n"
                + "add name = \"Ali\"        -> creates a variable\n"
                + "set name = \"Nigar\"      -> changes a variable\n"
                + "print(value)             -> prints output\n"
                + "ask(\"message\")          -> asks user input\n"
                + "parse(text)              -> converts text to number\n\n"
                + "CONDITIONS\n"
                + "if age >= 18 and active == true { print(\"OK\") }\n"
                + "else { print(\"NO\") }\n"
                + "Supported words: and, or, not.\n\n"
                + "LOOPS\n"
                + "for i wave(5) { print(i) }\n"
                + "while counter < 3 { print(counter) }\n\n"
                + "FUNCTIONS\n"
                + "fun sum(a, b) { return a + b }\n"
                + "print(sum(10, 20))\n\n"
                + "ARRAYS\n"
                + "add nums = [5, 2, 9]\n"
                + "push(nums, 7), pop(nums), size(nums), nums[0]\n\n"
                + "OBJECTS\n"
                + "add user = {name:\"Ali\", age:25}\n"
                + "print(user.name)\n"
                + "set user.age = 30\n\n"
                + "CLASSES\n"
                + "class Person { fun info() { print(\"Person\") } }\n"
                + "add p = new Person()\n\n"
                + "ERROR HANDLING\n"
                + "try { throw(\"Error\") } catch { print(error) }\n\n"
                + "FILE API\n"
                + "writeFile(\"a.txt\", \"Hello\")\n"
                + "appendFile(\"a.txt\", \" text\")\n"
                + "readFile(\"a.txt\"), existsFile(\"a.txt\"), deleteFile(\"a.txt\")\n\n"
                + "STRING FUNCTIONS\n"
                + "length, upper, lower, contains, startsWith, endsWith, replace, substring\n\n"
                + "WATERMATH\n"
                + "import WaterMath\n"
                + "square, cube, power, absVal, minVal, maxVal, average, roundNum\n\n"
                + "WATERTEXT\n"
                + "import WaterText\n"
                + "reverseText, trimText, wordCount, leftText, rightText, repeatText, joinText\n\n"
                + "WATERLIST\n"
                + "import WaterList\n"
                + "sortAsc, sortDesc, firstItem, lastItem, sumList, containsItem, indexOfItem\n\n"
                + "SIMPLEAI\n"
                + "import SimpleAI\n"
                + "brainModel, teach, learn, guess, knowledgeSize, SimpleAI, internetAI, answerAI, predictAI\n\n"
                + "ADVANCED DECLARATIONS\n"
                + "module DemoProject, export fun start, install WaterMath, debug on, watch(name)\n"
                + "space Tools { ... }, contract Flyable { ... }, state Color { ... }, async job { ... }, await job\n\n"
                + "MATH PRIORITY\n"
                + "2 + 3 * 4 returns 14.\n";
    }


    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                WSIDE::new
        );
    }
}