package com.tdou.burptoolkit.integration.editor;

import burp.api.montoya.core.ByteArray;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.ui.Selection;
import burp.api.montoya.ui.editor.extension.ExtensionProvidedHttpRequestEditor;
import com.tdou.burptoolkit.bootstrap.ToolkitContext;
import com.tdou.burptoolkit.service.MessageRenderService;

import java.awt.Component;

public final class ToolkitRequestEditor implements ExtensionProvidedHttpRequestEditor
{
    private final ToolkitMessageEditorView view;
    private final MessageRenderService messageRenderService;
    private HttpRequest currentRequest;

    public ToolkitRequestEditor(ToolkitContext context, MessageRenderService messageRenderService)
    {
        this.messageRenderService = messageRenderService;
        this.view = new ToolkitMessageEditorView(context, messageRenderService);
    }

    @Override
    public HttpRequest getRequest()
    {
        return currentRequest;
    }

    @Override
    public void setRequestResponse(HttpRequestResponse requestResponse)
    {
        currentRequest = requestResponse == null ? null : requestResponse.request();
        if (currentRequest == null)
        {
            view.setMessage(ByteArray.byteArray(""), null);
            return;
        }

        ByteArray messageBytes = currentRequest.toByteArray();
        view.setMessage(messageBytes, messageRenderService.extractContentType(messageBytes.getBytes()));
    }

    @Override
    public boolean isEnabledFor(HttpRequestResponse requestResponse)
    {
        if (requestResponse == null || requestResponse.request() == null)
        {
            return false;
        }

        try
        {
            ByteArray messageBytes = requestResponse.request().toByteArray();
            return messageBytes != null
                    && messageBytes.length() > 0
                    && messageRenderService.isLikelyTextual(messageRenderService.extractContentType(messageBytes.getBytes()));
        }
        catch (RuntimeException exception)
        {
            return false;
        }
    }

    @Override
    public String caption()
    {
        return "工具箱视图";
    }

    @Override
    public Component uiComponent()
    {
        return view.uiComponent();
    }

    @Override
    public Selection selectedData()
    {
        return view.selectedData();
    }

    @Override
    public boolean isModified()
    {
        return false;
    }
}
