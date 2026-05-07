package com.tdou.burptoolkit.ui;

import com.tdou.burptoolkit.bootstrap.ToolkitContext;
import com.tdou.burptoolkit.service.ReferenceCatalogService;
import com.tdou.burptoolkit.ui.panel.DictionaryToolsPanel;
import com.tdou.burptoolkit.ui.panel.InfoGenerationPanel;
import com.tdou.burptoolkit.ui.panel.MessageToolsPanel;
import com.tdou.burptoolkit.ui.panel.NotesPanel;
import com.tdou.burptoolkit.ui.panel.ReferencePanel;

import javax.swing.JTabbedPane;

public final class ToolkitApp extends JTabbedPane
{
    private final MessageToolsPanel messageToolsPanel;
    private final DictionaryToolsPanel dictionaryToolsPanel;

    public ToolkitApp(ToolkitContext context)
    {
        messageToolsPanel = new MessageToolsPanel();
        dictionaryToolsPanel = new DictionaryToolsPanel();
        InfoGenerationPanel infoGenerationPanel = new InfoGenerationPanel();
        NotesPanel notesPanel = new NotesPanel(context);
        ReferencePanel referencePanel = new ReferencePanel(new ReferenceCatalogService(), new ReferencePanel.ReferenceLoadHandler()
        {
            @Override
            public void load(String text)
            {
                loadDictionarySource(text, "已从参考字典载入内容");
            }
        });

        addTab("信息生成", infoGenerationPanel);
        addTab("消息工具", messageToolsPanel);
        addTab("字典工具", dictionaryToolsPanel);
        addTab("临时笔记", notesPanel);
        addTab("参考字典", referencePanel);

        context.applyTheme(this);
    }

    public void loadRequest(String text)
    {
        setSelectedComponent(messageToolsPanel);
        messageToolsPanel.loadSource(text, "已从 Burp 加载请求");
    }

    public void loadResponse(String text)
    {
        setSelectedComponent(messageToolsPanel);
        messageToolsPanel.loadSource(text, "已从 Burp 加载响应");
    }

    public void loadDictionarySource(String text, String status)
    {
        setSelectedComponent(dictionaryToolsPanel);
        dictionaryToolsPanel.loadSource(text, status);
    }
}
