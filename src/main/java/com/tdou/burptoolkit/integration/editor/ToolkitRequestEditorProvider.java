package com.tdou.burptoolkit.integration.editor;

import burp.api.montoya.ui.editor.extension.EditorCreationContext;
import burp.api.montoya.ui.editor.extension.ExtensionProvidedHttpRequestEditor;
import burp.api.montoya.ui.editor.extension.HttpRequestEditorProvider;
import com.tdou.burptoolkit.bootstrap.ToolkitContext;
import com.tdou.burptoolkit.service.MessageRenderService;

public final class ToolkitRequestEditorProvider implements HttpRequestEditorProvider
{
    private final ToolkitContext context;
    private final MessageRenderService messageRenderService;

    public ToolkitRequestEditorProvider(ToolkitContext context, MessageRenderService messageRenderService)
    {
        this.context = context;
        this.messageRenderService = messageRenderService;
    }

    @Override
    public ExtensionProvidedHttpRequestEditor provideHttpRequestEditor(EditorCreationContext creationContext)
    {
        return new ToolkitRequestEditor(context, messageRenderService);
    }
}
