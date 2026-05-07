package com.tdou.burptoolkit.integration.editor;

import burp.api.montoya.ui.editor.extension.EditorCreationContext;
import burp.api.montoya.ui.editor.extension.ExtensionProvidedHttpResponseEditor;
import burp.api.montoya.ui.editor.extension.HttpResponseEditorProvider;
import com.tdou.burptoolkit.bootstrap.ToolkitContext;
import com.tdou.burptoolkit.service.MessageRenderService;

public final class ToolkitResponseEditorProvider implements HttpResponseEditorProvider
{
    private final ToolkitContext context;
    private final MessageRenderService messageRenderService;

    public ToolkitResponseEditorProvider(ToolkitContext context, MessageRenderService messageRenderService)
    {
        this.context = context;
        this.messageRenderService = messageRenderService;
    }

    @Override
    public ExtensionProvidedHttpResponseEditor provideHttpResponseEditor(EditorCreationContext creationContext)
    {
        return new ToolkitResponseEditor(context, messageRenderService);
    }
}
