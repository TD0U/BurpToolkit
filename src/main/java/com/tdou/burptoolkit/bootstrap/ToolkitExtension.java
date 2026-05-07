package com.tdou.burptoolkit.bootstrap;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.core.Registration;
import com.tdou.burptoolkit.integration.BurpContextMenuProvider;
import com.tdou.burptoolkit.integration.editor.ToolkitRequestEditorProvider;
import com.tdou.burptoolkit.integration.editor.ToolkitResponseEditorProvider;
import com.tdou.burptoolkit.service.MessageRenderService;
import com.tdou.burptoolkit.ui.ToolkitApp;

import java.util.ArrayList;
import java.util.List;

public final class ToolkitExtension
{
    private static final String EXTENSION_NAME = "BurpToolkit";

    private final List<Registration> registrations = new ArrayList<>();

    public void initialize(MontoyaApi api)
    {
        ToolkitContext context = new ToolkitContext(api);
        MessageRenderService messageRenderService = new MessageRenderService();
        ToolkitApp app = new ToolkitApp(context);

        api.extension().setName(EXTENSION_NAME);
        registrations.add(api.userInterface().registerSuiteTab(EXTENSION_NAME, app));
        registrations.add(api.userInterface().registerContextMenuItemsProvider(new BurpContextMenuProvider(app)));
        registrations.add(api.userInterface().registerHttpRequestEditorProvider(new ToolkitRequestEditorProvider(context, messageRenderService)));
        registrations.add(api.userInterface().registerHttpResponseEditorProvider(new ToolkitResponseEditorProvider(context, messageRenderService)));
        registrations.add(api.extension().registerUnloadingHandler(() -> registrations.clear()));

        context.logInfo(EXTENSION_NAME + " loaded");
    }
}
