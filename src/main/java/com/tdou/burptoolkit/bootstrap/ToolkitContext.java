package com.tdou.burptoolkit.bootstrap;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.persistence.Preferences;

import java.awt.Component;

public final class ToolkitContext
{
    public static final String NOTES_KEY = "burp-toolkit.notes";

    private final MontoyaApi api;
    private final Preferences preferences;

    public ToolkitContext(MontoyaApi api)
    {
        this.api = api;
        this.preferences = api.persistence().preferences();
    }

    public MontoyaApi api()
    {
        return api;
    }

    public String getPreference(String key, String fallback)
    {
        String value = preferences.getString(key);
        return value == null ? fallback : value;
    }

    public void setPreference(String key, String value)
    {
        preferences.setString(key, value);
    }

    public void applyTheme(Component component)
    {
        api.userInterface().applyThemeToComponent(component);
    }

    public void logInfo(String message)
    {
        api.logging().logToOutput(message);
    }

    public void logError(String message)
    {
        api.logging().logToError(message);
    }
}
