package com.tdou.burptoolkit.service;

import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;

public final class ClipboardService
{
    public void copyText(String text)
    {
        StringSelection selection = new StringSelection(text == null ? "" : text);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
    }
}
