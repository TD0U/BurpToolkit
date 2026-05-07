package com.tdou.burptoolkit.integration;

import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.ui.contextmenu.ContextMenuEvent;
import burp.api.montoya.ui.contextmenu.ContextMenuItemsProvider;
import burp.api.montoya.ui.contextmenu.MessageEditorHttpRequestResponse;
import com.tdou.burptoolkit.ui.ToolkitApp;

import javax.swing.JMenuItem;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class BurpContextMenuProvider implements ContextMenuItemsProvider
{
    private final ToolkitApp app;

    public BurpContextMenuProvider(ToolkitApp app)
    {
        this.app = app;
    }

    @Override
    public List<Component> provideMenuItems(ContextMenuEvent event)
    {
        HttpRequestResponse requestResponse = resolveRequestResponse(event);
        if (requestResponse == null)
        {
            return new ArrayList<Component>();
        }

        List<Component> menuItems = new ArrayList<>();

        JMenuItem loadRequest = new JMenuItem("发送请求到 BurpToolkit");
        loadRequest.addActionListener(actionEvent -> app.loadRequest(requestResponse.request().toString()));
        menuItems.add(loadRequest);

        if (requestResponse.hasResponse() && requestResponse.response() != null)
        {
            JMenuItem loadResponse = new JMenuItem("发送响应到 BurpToolkit");
            loadResponse.addActionListener(actionEvent -> app.loadResponse(requestResponse.response().toString()));
            menuItems.add(loadResponse);
        }

        return menuItems;
    }

    private HttpRequestResponse resolveRequestResponse(ContextMenuEvent event)
    {
        Optional<MessageEditorHttpRequestResponse> editorRequestResponse = event.messageEditorRequestResponse();
        if (editorRequestResponse.isPresent())
        {
            return editorRequestResponse.get().requestResponse();
        }

        List<HttpRequestResponse> selected = event.selectedRequestResponses();
        return selected.isEmpty() ? null : selected.get(0);
    }
}
