package com.tdou.burptoolkit.ui.panel;

import com.tdou.burptoolkit.service.ClipboardService;
import com.tdou.burptoolkit.service.ReferenceCatalogService;
import com.tdou.burptoolkit.service.TextExportService;

import javax.swing.JLabel;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ReferencePanel extends JPanel
{
    public interface ReferenceLoadHandler
    {
        void load(String text);
    }

    private final ClipboardService clipboardService = new ClipboardService();
    private final Map<String, String> catalogs;
    private final JTextArea contentArea = new JTextArea();
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> selector;
    private final ReferenceLoadHandler referenceLoadHandler;
    private final JLabel statusLabel = new JLabel("就绪");
    private final TextExportService textExportService = new TextExportService();

    public ReferencePanel(ReferenceCatalogService referenceCatalogService, ReferenceLoadHandler referenceLoadHandler)
    {
        setLayout(new BorderLayout(8, 8));
        this.catalogs = new LinkedHashMap<>(referenceCatalogService.catalogs());
        this.referenceLoadHandler = referenceLoadHandler;

        selector = new JComboBox<String>(catalogs.keySet().toArray(new String[0]));
        selector.addActionListener(event -> updateContent((String) selector.getSelectedItem()));

        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);

        add(createToolbar(), BorderLayout.NORTH);
        add(new JScrollPane(contentArea), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        if (selector.getItemCount() > 0)
        {
            selector.setSelectedIndex(0);
            updateContent((String) selector.getSelectedItem());
        }
    }

    private JPanel createToolbar()
    {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(new JLabel("分类"));
        toolbar.add(selector);
        toolbar.add(new JLabel("搜索"));
        toolbar.add(searchField);

        javax.swing.JButton sendToDictionary = new javax.swing.JButton("载入字典工具");
        sendToDictionary.addActionListener(event -> referenceLoadHandler.load(contentArea.getText()));
        toolbar.add(sendToDictionary);

        javax.swing.JButton copyCurrent = new javax.swing.JButton("复制当前内容");
        copyCurrent.addActionListener(event -> {
            clipboardService.copyText(contentArea.getText());
            statusLabel.setText("已复制当前内容");
        });
        toolbar.add(copyCurrent);

        javax.swing.JButton exportCurrent = new javax.swing.JButton("导出当前内容");
        exportCurrent.addActionListener(event -> {
            try
            {
                java.io.File file = textExportService.exportText(this, "reference-catalog.txt", contentArea.getText());
                if (file != null)
                {
                    statusLabel.setText("已导出到 " + file.getName());
                }
            }
            catch (RuntimeException exception)
            {
                contentArea.setText(exception.getMessage());
                contentArea.setCaretPosition(0);
                statusLabel.setText("导出失败");
            }
        });
        toolbar.add(exportCurrent);

        Timer filterTimer = new Timer(200, event -> updateContent((String) selector.getSelectedItem()));
        filterTimer.setRepeats(false);
        searchField.getDocument().addDocumentListener(new DocumentListener()
        {
            @Override
            public void insertUpdate(DocumentEvent e)
            {
                filterTimer.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e)
            {
                filterTimer.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e)
            {
                filterTimer.restart();
            }
        });

        return toolbar;
    }

    private void updateContent(String key)
    {
        String content = catalogs.getOrDefault(key, "");
        String search = searchField.getText();
        if (search != null && !search.trim().isEmpty())
        {
            StringBuilder filtered = new StringBuilder();
            String needle = search.trim().toLowerCase();
            String[] lines = content.split("\\r?\\n");
            for (int i = 0; i < lines.length; i++)
            {
                String line = lines[i];
                if (line.toLowerCase().contains(needle))
                {
                    if (filtered.length() > 0)
                    {
                        filtered.append('\n');
                    }
                    filtered.append(line);
                }
            }
            content = filtered.toString();
        }

        contentArea.setText(content);
        contentArea.setCaretPosition(0);
        statusLabel.setText("当前显示 " + countLines(content) + " 行");
    }

    private int countLines(String content)
    {
        if (content == null || content.trim().isEmpty())
        {
            return 0;
        }
        String[] lines = content.split("\\r?\\n");
        return lines.length;
    }
}
