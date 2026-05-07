package com.tdou.burptoolkit.ui.panel;

import com.tdou.burptoolkit.service.ClipboardService;
import com.tdou.burptoolkit.service.LineToolkitService;
import com.tdou.burptoolkit.service.TextExportService;
import com.tdou.burptoolkit.service.TextImportService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.charset.StandardCharsets;

public final class DictionaryToolsPanel extends JPanel
{
    private final ClipboardService clipboardService = new ClipboardService();
    private final LineToolkitService lineToolkitService = new LineToolkitService();
    private final TextExportService textExportService = new TextExportService();
    private final TextImportService textImportService = new TextImportService();

    private final JTextArea sourceArea = new JTextArea();
    private final JTextArea resultArea = new JTextArea();
    private final JTextField delimiterField = new JTextField("#", 6);
    private final JLabel statusLabel = new JLabel("就绪");

    public DictionaryToolsPanel()
    {
        setLayout(new BorderLayout(8, 8));

        add(createToolbar(), BorderLayout.NORTH);
        add(createEditors(), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        sourceArea.setLineWrap(true);
        sourceArea.setWrapStyleWord(true);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setEditable(false);
    }

    public void loadSource(String text, String status)
    {
        sourceArea.setText(text == null ? "" : text);
        sourceArea.setCaretPosition(0);
        statusLabel.setText(status);
    }

    private JPanel createToolbar()
    {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton importText = new JButton("导入文本");
        importText.addActionListener(event -> {
            try
            {
                TextImportService.ImportedText importedText = textImportService.importText(this, StandardCharsets.UTF_8);
                if (importedText != null)
                {
                    sourceArea.setText(importedText.text());
                    sourceArea.setCaretPosition(0);
                    statusLabel.setText("已导入 " + importedText.fileName());
                }
            }
            catch (RuntimeException exception)
            {
                resultArea.setText(exception.getMessage());
                resultArea.setCaretPosition(0);
                statusLabel.setText("导入失败");
            }
        });

        JButton dedupe = new JButton("按行去重");
        dedupe.addActionListener(event -> applyResult("已按行去重", lineToolkitService.dedupePreserveOrder(readSource())));

        JButton dedupeSort = new JButton("去重并排序");
        dedupeSort.addActionListener(event -> applyResult("已去重并排序", lineToolkitService.dedupeAndSort(readSource())));

        JButton removeBlanks = new JButton("清理空行");
        removeBlanks.addActionListener(event -> applyResult("已清理空行", lineToolkitService.removeBlankLines(readSource())));

        JButton trimLines = new JButton("逐行裁剪");
        trimLines.addActionListener(event -> applyResult("已逐行裁剪", lineToolkitService.trimEachLine(readSource())));

        JButton commaSplit = new JButton("逗号拆行");
        commaSplit.addActionListener(event -> applyResult("已按逗号拆行", lineToolkitService.commaToLines(readSource())));

        JButton hashSplit = new JButton("井号拆行");
        hashSplit.addActionListener(event -> applyResult("已按井号拆行", lineToolkitService.hashToLines(readSource())));

        JButton semicolonSplit = new JButton("分号拆行");
        semicolonSplit.addActionListener(event -> applyResult("已按分号拆行", lineToolkitService.semicolonToLines(readSource())));

        JButton customSplit = new JButton("自定义拆行");
        customSplit.addActionListener(event -> applyAction("已按自定义分隔符拆行",
                new ToolAction()
                {
                    @Override
                    public String run()
                    {
                        return lineToolkitService.splitByLiteral(readSource(), delimiterField.getText());
                    }
                }));

        JButton swap = new JButton("交换");
        swap.addActionListener(event -> {
            String previous = sourceArea.getText();
            sourceArea.setText(resultArea.getText());
            resultArea.setText(previous);
            statusLabel.setText("已交换输入与输出");
        });

        JButton clear = new JButton("清空");
        clear.addActionListener(event -> {
            sourceArea.setText("");
            resultArea.setText("");
            statusLabel.setText("已清空");
        });

        JButton copyResult = new JButton("复制结果");
        copyResult.addActionListener(event -> applyAction("已复制结果到剪贴板",
                new ToolAction()
                {
                    @Override
                    public String run()
                    {
                        String output = resultArea.getText();
                        clipboardService.copyText(output);
                        return output;
                    }
                }));

        JButton exportResult = new JButton("导出结果");
        exportResult.addActionListener(event -> {
            try
            {
                java.io.File file = textExportService.exportText(this, "dictionary-output.txt", resultArea.getText());
                if (file != null)
                {
                    statusLabel.setText("已导出到 " + file.getName());
                }
            }
            catch (RuntimeException exception)
            {
                resultArea.setText(exception.getMessage());
                resultArea.setCaretPosition(0);
                statusLabel.setText("导出失败");
            }
        });

        toolbar.add(importText);
        toolbar.add(dedupe);
        toolbar.add(dedupeSort);
        toolbar.add(removeBlanks);
        toolbar.add(trimLines);
        toolbar.add(commaSplit);
        toolbar.add(hashSplit);
        toolbar.add(semicolonSplit);
        toolbar.add(new JLabel("分隔符"));
        toolbar.add(delimiterField);
        toolbar.add(customSplit);
        toolbar.add(swap);
        toolbar.add(clear);
        toolbar.add(copyResult);
        toolbar.add(exportResult);

        return toolbar;
    }

    private JSplitPane createEditors()
    {
        sourceArea.setBorder(BorderFactory.createTitledBorder("字典输入"));
        resultArea.setBorder(BorderFactory.createTitledBorder("处理结果"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(sourceArea),
                new JScrollPane(resultArea));
        splitPane.setResizeWeight(0.5d);
        return splitPane;
    }

    private String readSource()
    {
        return sourceArea.getText();
    }

    private void applyResult(String status, String output)
    {
        resultArea.setText(output);
        resultArea.setCaretPosition(0);
        statusLabel.setText(status + "，共 " + lineToolkitService.countNonEmptyLines(output) + " 行");
    }

    private void applyAction(String successStatus, ToolAction action)
    {
        try
        {
            applyResult(successStatus, action.run());
        }
        catch (RuntimeException exception)
        {
            resultArea.setText(exception.getMessage());
            resultArea.setCaretPosition(0);
            statusLabel.setText("操作失败");
        }
    }

    private interface ToolAction
    {
        String run();
    }
}
