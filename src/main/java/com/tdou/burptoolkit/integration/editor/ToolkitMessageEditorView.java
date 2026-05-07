package com.tdou.burptoolkit.integration.editor;

import burp.api.montoya.core.ByteArray;
import burp.api.montoya.ui.Selection;
import com.tdou.burptoolkit.bootstrap.ToolkitContext;
import com.tdou.burptoolkit.service.CommonCharsets;
import com.tdou.burptoolkit.service.MessageRenderService;
import com.tdou.burptoolkit.service.MessageRenderService.RenderMode;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.nio.charset.Charset;

final class ToolkitMessageEditorView
{
    private final JPanel panel = new JPanel(new BorderLayout(8, 8));
    private final JTextArea textArea = new JTextArea();
    private final JComboBox<String> charsetSelector = new JComboBox<String>(CommonCharsets.TOOLKIT_CHARSETS);
    private final JComboBox<RenderMode> modeSelector = new JComboBox<RenderMode>(RenderMode.values());
    private final JLabel statusLabel = new JLabel("就绪");
    private final MessageRenderService messageRenderService;

    private byte[] currentMessageBytes;
    private String currentContentType;
    private Charset currentCharset = Charset.forName("UTF-8");
    private String currentRenderedText = "";

    ToolkitMessageEditorView(ToolkitContext context, MessageRenderService messageRenderService)
    {
        this.messageRenderService = messageRenderService;
        textArea.setEditable(false);
        textArea.setLineWrap(false);
        textArea.setWrapStyleWord(false);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(new JLabel("字符集"));
        toolbar.add(charsetSelector);
        toolbar.add(new JLabel("模式"));
        toolbar.add(modeSelector);
        toolbar.add(statusLabel);
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);

        charsetSelector.addActionListener(event -> rerender());
        modeSelector.setSelectedItem(RenderMode.AUTO_DECODE);
        modeSelector.addActionListener(event -> rerender());
        context.applyTheme(panel);
    }

    void setMessage(ByteArray messageBytes, String contentType)
    {
        this.currentMessageBytes = messageBytes == null ? null : messageBytes.getBytes();
        this.currentContentType = contentType;
        rerender();
    }

    Component uiComponent()
    {
        return panel;
    }

    Selection selectedData()
    {
        int selectionStart = textArea.getSelectionStart();
        int selectionEnd = textArea.getSelectionEnd();
        if (selectionEnd <= selectionStart)
        {
            return null;
        }

        String selectedText = textArea.getSelectedText();
        if (selectedText == null)
        {
            return null;
        }

        int startOffset = currentRenderedText.substring(0, selectionStart).getBytes(currentCharset).length;
        byte[] selectedBytes = selectedText.getBytes(currentCharset);
        return Selection.selection(ByteArray.byteArray(selectedBytes), startOffset, startOffset + selectedBytes.length);
    }

    private void rerender()
    {
        if (currentMessageBytes == null)
        {
            currentRenderedText = "";
            textArea.setText("");
            statusLabel.setText("就绪");
            return;
        }

        String selectedCharset = (String) charsetSelector.getSelectedItem();
        currentCharset = Charset.forName(selectedCharset == null ? "UTF-8" : selectedCharset);
        RenderMode renderMode = (RenderMode) modeSelector.getSelectedItem();
        if (renderMode == null)
        {
            renderMode = RenderMode.AUTO_DECODE;
        }

        currentRenderedText = messageRenderService.render(currentMessageBytes, currentContentType, currentCharset, renderMode);
        textArea.setText(currentRenderedText);
        textArea.setCaretPosition(0);
        statusLabel.setText("已使用 " + currentCharset.name() + " / " + renderMode.displayName() + " 渲染");
    }
}
