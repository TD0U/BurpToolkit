package com.tdou.burptoolkit.ui.panel;

import com.tdou.burptoolkit.service.ClipboardService;
import com.tdou.burptoolkit.service.FormJsonConverterService;
import com.tdou.burptoolkit.service.JsonFormatService;
import com.tdou.burptoolkit.service.CommonCharsets;
import com.tdou.burptoolkit.service.TextExportService;
import com.tdou.burptoolkit.service.TextImportService;
import com.tdou.burptoolkit.service.TextTransformService;
import com.tdou.burptoolkit.service.UnicodeCodecService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.charset.Charset;

public final class MessageToolsPanel extends JPanel
{
    private final ClipboardService clipboardService = new ClipboardService();
    private final TextExportService textExportService = new TextExportService();
    private final TextImportService textImportService = new TextImportService();
    private final UnicodeCodecService unicodeCodecService = new UnicodeCodecService();
    private final JsonFormatService jsonFormatService = new JsonFormatService();
    private final FormJsonConverterService formJsonConverterService = new FormJsonConverterService();
    private final TextTransformService textTransformService = new TextTransformService();

    private final JTextArea sourceArea = new JTextArea();
    private final JTextArea resultArea = new JTextArea();
    private final JComboBox<String> charsetSelector = new JComboBox<String>(CommonCharsets.TOOLKIT_CHARSETS);
    private final JLabel statusLabel = new JLabel("就绪");

    public MessageToolsPanel()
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
                TextImportService.ImportedText importedText = textImportService.importText(this, selectedCharset());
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

        JButton decodeUnicode = new JButton("Unicode 解码");
        decodeUnicode.addActionListener(event -> applyUnaryTool("已完成 Unicode 解码", unicodeCodecService.decodeRepeatedly(readSource())));

        JButton prettyJson = new JButton("格式化 JSON");
        prettyJson.addActionListener(event -> applyAction(() -> jsonFormatService.prettyPrint(readSource(), false), "已完成 JSON 格式化"));

        JButton prettyJsonWithUnicode = new JButton("JSON 解码格式化");
        prettyJsonWithUnicode.addActionListener(event -> applyAction(() -> jsonFormatService.prettyPrint(readSource(), true), "已完成 JSON 解码与格式化"));

        JButton convertForm = new JButton("表单/JSON 互转");
        convertForm.addActionListener(event -> applyAction(() -> formJsonConverterService.convert(readSource()), "已完成表单与 JSON 转换"));

        JButton urlEncode = new JButton("URL 编码");
        urlEncode.addActionListener(event -> applyAction(() -> textTransformService.urlEncode(readSource(), selectedCharset()), "已完成 URL 编码"));

        JButton urlDecode = new JButton("URL 解码");
        urlDecode.addActionListener(event -> applyAction(() -> textTransformService.urlDecode(readSource(), selectedCharset()), "已完成 URL 解码"));

        JButton base64Encode = new JButton("Base64 编码");
        base64Encode.addActionListener(event -> applyAction(() -> textTransformService.base64Encode(readSource(), selectedCharset()), "已完成 Base64 编码"));

        JButton base64Decode = new JButton("Base64 解码");
        base64Decode.addActionListener(event -> applyAction(() -> textTransformService.base64Decode(readSource(), selectedCharset()), "已完成 Base64 解码"));

        JButton transcode = new JButton("字符集预览");
        transcode.addActionListener(event -> applyAction(this::previewCharset, "已更新字符集预览"));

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

        JButton copyOutput = new JButton("复制输出");
        copyOutput.addActionListener(event -> {
            clipboardService.copyText(resultArea.getText());
            statusLabel.setText("已复制输出");
        });

        JButton exportOutput = new JButton("导出输出");
        exportOutput.addActionListener(event -> {
            try
            {
                java.io.File file = textExportService.exportText(this, "message-tools-output.txt", resultArea.getText());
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
        toolbar.add(new JLabel("字符集"));
        toolbar.add(charsetSelector);
        toolbar.add(decodeUnicode);
        toolbar.add(prettyJson);
        toolbar.add(prettyJsonWithUnicode);
        toolbar.add(convertForm);
        toolbar.add(urlEncode);
        toolbar.add(urlDecode);
        toolbar.add(base64Encode);
        toolbar.add(base64Decode);
        toolbar.add(transcode);
        toolbar.add(swap);
        toolbar.add(clear);
        toolbar.add(copyOutput);
        toolbar.add(exportOutput);

        return toolbar;
    }

    private JSplitPane createEditors()
    {
        sourceArea.setBorder(BorderFactory.createTitledBorder("输入"));
        resultArea.setBorder(BorderFactory.createTitledBorder("输出"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(sourceArea),
                new JScrollPane(resultArea));
        splitPane.setResizeWeight(0.5d);
        return splitPane;
    }

    private String previewCharset()
    {
        Charset charset = selectedCharset();
        byte[] bytes = readSource().getBytes(charset);
        return new String(bytes, charset);
    }

    private Charset selectedCharset()
    {
        String selectedCharset = (String) charsetSelector.getSelectedItem();
        if (selectedCharset == null)
        {
            return Charset.forName("UTF-8");
        }
        return Charset.forName(selectedCharset);
    }

    private String readSource()
    {
        return sourceArea.getText();
    }

    private void applyUnaryTool(String status, String output)
    {
        resultArea.setText(output);
        resultArea.setCaretPosition(0);
        statusLabel.setText(status);
    }

    private void applyAction(ToolAction action, String successStatus)
    {
        try
        {
            applyUnaryTool(successStatus, action.run());
        }
        catch (RuntimeException exception)
        {
            resultArea.setText(exception.getMessage());
            resultArea.setCaretPosition(0);
            statusLabel.setText("操作失败");
        }
    }

    @FunctionalInterface
    private interface ToolAction
    {
        String run();
    }
}
