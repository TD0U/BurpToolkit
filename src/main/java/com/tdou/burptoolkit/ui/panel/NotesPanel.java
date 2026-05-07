package com.tdou.burptoolkit.ui.panel;

import com.tdou.burptoolkit.bootstrap.ToolkitContext;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;

public final class NotesPanel extends JPanel
{
    public NotesPanel(ToolkitContext context)
    {
        setLayout(new BorderLayout());

        JTextArea notesArea = new JTextArea();
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setText(context.getPreference(ToolkitContext.NOTES_KEY, ""));

        Timer saveTimer = new Timer(500, event -> context.setPreference(ToolkitContext.NOTES_KEY, notesArea.getText()));
        saveTimer.setRepeats(false);

        notesArea.getDocument().addDocumentListener(new DocumentListener()
        {
            @Override
            public void insertUpdate(DocumentEvent e)
            {
                saveTimer.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e)
            {
                saveTimer.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e)
            {
                saveTimer.restart();
            }
        });

        add(new JScrollPane(notesArea), BorderLayout.CENTER);
    }
}
