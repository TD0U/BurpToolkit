package com.tdou.burptoolkit.service;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;
import java.nio.charset.Charset;
import java.nio.file.Files;

public final class TextImportService
{
    public ImportedText importText(Component parent, Charset charset)
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("导入文本");
        chooser.setFileFilter(new FileNameExtensionFilter("文本文件 (*.txt, *.log, *.json, *.csv)", "txt", "log", "json", "csv"));

        int result = chooser.showOpenDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION)
        {
            return null;
        }

        File file = chooser.getSelectedFile();
        try
        {
            byte[] bytes = Files.readAllBytes(file.toPath());
            return new ImportedText(file.getName(), new String(bytes, charset));
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("导入文本失败: " + exception.getMessage(), exception);
        }
    }

    public static final class ImportedText
    {
        private final String fileName;
        private final String text;

        public ImportedText(String fileName, String text)
        {
            this.fileName = fileName;
            this.text = text;
        }

        public String fileName()
        {
            return fileName;
        }

        public String text()
        {
            return text;
        }
    }
}
