package com.houarizegai.calculator.ui;

import org.scilab.forge.jlatexmath.TeXConstants;
import org.scilab.forge.jlatexmath.TeXFormula;
import org.scilab.forge.jlatexmath.TeXIcon;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class FormulaPanel extends JPanel {
    private JTextArea latexInput;
    private JLabel formulaOutput;
    private JList<String> historyList;
    private DefaultListModel<String> historyModel;
    private List<String> formulaHistory;
    private Timer renderTimer;
    private CalculatorUI calculatorUI;

    public FormulaPanel(CalculatorUI calculatorUI) {
        this.calculatorUI = calculatorUI;
        initComponents();
        initLayout();
        initListeners();
        loadExample();
    }

    private void initComponents() {
        // LaTeX输入框
        latexInput = new JTextArea();
        latexInput.setFont(new Font("Monospaced", Font.PLAIN, 14));
        latexInput.setLineWrap(true);
        latexInput.setWrapStyleWord(true);

        // 公式输出标签
        formulaOutput = new JLabel();
        formulaOutput.setHorizontalAlignment(SwingConstants.CENTER);
        formulaOutput.setVerticalAlignment(SwingConstants.CENTER);
        formulaOutput.setOpaque(true);
        formulaOutput.setBackground(Color.WHITE);

        // 历史记录列表
        historyModel = new DefaultListModel<>();
        historyList = new JList<>(historyModel);
        historyList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        formulaHistory = new ArrayList<>();

        // 渲染定时器
        renderTimer = new Timer();
    }

    private void initLayout() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 左侧历史记录面板
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setPreferredSize(new Dimension(200, 0));
        historyPanel.add(new JLabel("公式历史:"), BorderLayout.NORTH);
        historyPanel.add(new JScrollPane(historyList), BorderLayout.CENTER);
        add(historyPanel, BorderLayout.WEST);

        // 中间主要内容面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        // LaTeX输入区域
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.add(new JLabel("LaTeX代码:"), BorderLayout.NORTH);
        inputPanel.add(new JScrollPane(latexInput), BorderLayout.CENTER);
        mainPanel.add(inputPanel, BorderLayout.NORTH);

        // 公式输出区域
        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.add(new JLabel("公式渲染:"), BorderLayout.NORTH);
        outputPanel.add(new JScrollPane(formulaOutput), BorderLayout.CENTER);
        mainPanel.add(outputPanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // 右侧按钮面板
        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        buttonPanel.setPreferredSize(new Dimension(150, 0));

        JButton copyBtn = new JButton("复制为图片");
        copyBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                copyFormulaToClipboard();
            }
        });

        JButton sendBtn = new JButton("发送到计算器");
        sendBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendResultToCalculator();
            }
        });

        JButton saveBtn = new JButton("保存为PNG");
        saveBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveFormulaAsPNG();
            }
        });

        buttonPanel.add(copyBtn);
        buttonPanel.add(sendBtn);
        buttonPanel.add(saveBtn);
        add(buttonPanel, BorderLayout.EAST);
    }

    private void initListeners() {
        // LaTeX输入框文档监听器，实现实时渲染
        latexInput.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                scheduleRender();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                scheduleRender();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                scheduleRender();
            }
        });

        // 历史记录列表双击事件
        historyList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int index = historyList.locationToIndex(e.getPoint());
                    if (index >= 0) {
                        latexInput.setText(formulaHistory.get(index));
                    }
                }
            }
        });
    }

    // 延迟渲染，避免输入时频繁渲染
    private void scheduleRender() {
        renderTimer.cancel();
        renderTimer = new Timer();
        renderTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                renderFormula();
            }
        }, 300); // 300毫秒延迟
    }

    // 渲染LaTeX公式
    private void renderFormula() {
        String latexCode = latexInput.getText().trim();
        if (latexCode.isEmpty()) {
            formulaOutput.setIcon(null);
            formulaOutput.setText("请输入LaTeX代码");
            return;
        }

        try {
            // 创建TeXFormula对象
            TeXFormula formula = new TeXFormula(latexCode);

            // 设置公式样式和大小
            TeXIcon icon = formula.createTeXIcon(TeXConstants.STYLE_DISPLAY, 20);
            icon.setInsets(new Insets(5, 5, 5, 5));

            // 创建BufferedImage并绘制公式
            BufferedImage image = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = image.createGraphics();
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, icon.getIconWidth(), icon.getIconHeight());
            icon.paintIcon(null, g2d, 0, 0);
            g2d.dispose();

            // 在EDT中更新UI
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    formulaOutput.setIcon(new ImageIcon(image));
                    formulaOutput.setText(null);
                }
            });

        } catch (Exception ex) {
            // 渲染错误时显示错误信息
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    formulaOutput.setIcon(null);
                    formulaOutput.setText("渲染错误: " + ex.getMessage());
                }
            });
        }
    }

    // 复制公式图片到剪贴板
    private void copyFormulaToClipboard() {
        Icon icon = formulaOutput.getIcon();
        if (icon == null) {
            JOptionPane.showMessageDialog(this, "没有可复制的公式图片", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 将Icon转换为BufferedImage
        BufferedImage image = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        icon.paintIcon(null, g2d, 0, 0);
        g2d.dispose();

        // 复制到剪贴板
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(new ImageTransferable(image), null);

        JOptionPane.showMessageDialog(this, "公式图片已复制到剪贴板", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    // 发送数值结果到计算器（这里简化处理，实际可以解析公式结果）
    private void sendResultToCalculator() {
        // 这里可以添加解析LaTeX公式结果的逻辑
        // 目前简化为获取输入框中的数值
        String latexCode = latexInput.getText().trim();
        try {
            // 尝试解析为数值
            double result = Double.parseDouble(latexCode);
            // 这里需要CalculatorUI提供设置输入的方法
            // 暂时使用 JOptionPane 显示
            JOptionPane.showMessageDialog(this, "数值结果: " + result, "提示", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "无法解析为数值", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    // 保存公式为PNG图片
    private void saveFormulaAsPNG() {
        Icon icon = formulaOutput.getIcon();
        if (icon == null) {
            JOptionPane.showMessageDialog(this, "没有可保存的公式图片", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 将Icon转换为BufferedImage
        BufferedImage image = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        icon.paintIcon(null, g2d, 0, 0);
        g2d.dispose();

        // 显示文件选择器
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存公式图片");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG图片", "png"));
        fileChooser.setSelectedFile(new File("formula.png"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            // 确保文件扩展名为.png
            if (!fileToSave.getAbsolutePath().endsWith(".png")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".png");
            }

            try {
                // 保存图片
                ImageIO.write(image, "png", fileToSave);
                JOptionPane.showMessageDialog(this, "公式图片已保存", "提示", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "保存失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // 加载示例公式
    private void loadExample() {
        String example = "\\int_{-\\infty}^{\\infty} e^{-x^2} dx = \\sqrt{\\pi}";
        latexInput.setText(example);
        renderFormula();
        addToHistory(example);
    }

    // 添加公式到历史记录
    private void addToHistory(String formula) {
        if (!formulaHistory.contains(formula)) {
            formulaHistory.add(formula);
            historyModel.addElement(formula);
        }
    }

    // 图片传输类，用于将BufferedImage复制到剪贴板
    private static class ImageTransferable implements Transferable {
        private final BufferedImage image;

        public ImageTransferable(BufferedImage image) {
            this.image = image;
        }

        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{DataFlavor.imageFlavor};
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return DataFlavor.imageFlavor.equals(flavor);
        }

        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException, IOException {
            if (!isDataFlavorSupported(flavor)) {
                throw new UnsupportedFlavorException(flavor);
            }
            return image;
        }
    }
}
