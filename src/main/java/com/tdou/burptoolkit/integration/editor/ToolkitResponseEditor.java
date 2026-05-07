package com.tdou.burptoolkit.integration.editor;

import burp.api.montoya.core.ByteArray;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.ui.Selection;
import burp.api.montoya.ui.editor.extension.ExtensionProvidedHttpResponseEditor;
import com.tdou.burptoolkit.bootstrap.ToolkitContext;
import com.tdou.burptoolkit.service.MessageRenderService;

import java.awt.Component;

public final class ToolkitResponseEditor implements ExtensionProvidedHttpResponseEditor
{
    private final ToolkitMessageEditorView view;
    private final MessageRenderService messageRenderService;
    private HttpResponse currentResponse;

    public ToolkitResponseEditor(ToolkitContext context, MessageRenderService messageRenderService)
    {
        this.messageRenderService = messageRenderService;
        this.view = new ToolkitMessageEditorView(context, messageRenderService);
    }

    @Override
    public HttpResponse getResponse()
    {
        return currentResponse;
    }

    @Override
    public void setRequestResponse(HttpRequestResponse requestResponse)
    {
        currentResponse = requestResponse == null ? null : requestResponse.response();
        if (currentResponse == null)
        {
            view.setMessage(ByteArray.byteArray(""), null);
            return;
        }

        ByteArray messageBytes = currentResponse.toByteArray();
        view.setMessage(messageBytes, messageRenderService.extractContentType(messageBytes.getBytes()));
    }

    @Override
    public boolean isEnabledFor(HttpRequestResponse requestResponse)
    {
        if (requestResponse == null || !requestResponse.hasResponse() || requestResponse.response() == null)
        {
            return false;
        }

        try
        {
            ByteArray messageBytes = requestResponse.response().toByteArray();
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
