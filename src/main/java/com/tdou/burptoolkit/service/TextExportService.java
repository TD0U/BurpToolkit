package com.tdou.burptoolkit.service;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class TextExportService
{
    public File exportText(Component parent, String suggestedName, String content)
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("导出文本");
        chooser.setFileFilter(new FileNameExtensionFilter("文本文件 (*.txt)", "txt"));
        chooser.setSelectedFile(new File(suggestedName));

        int result = chooser.showSaveDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION)
        {
            return null;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt"))
        {
            file = new File(file.getParentFile(), file.getName() + ".txt");
        }

        try
        {
            Files.write(file.toPath(), (content == null ? "" : content).getBytes(StandardCharsets.UTF_8));
            return file;
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("导出文本失败: " + exception.getMessage(), exception);
        }
    }
}
