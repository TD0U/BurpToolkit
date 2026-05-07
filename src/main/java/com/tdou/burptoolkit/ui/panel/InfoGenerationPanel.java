package com.tdou.burptoolkit.ui.panel;

import com.tdou.burptoolkit.service.ClipboardService;
import com.tdou.burptoolkit.service.InfoGenerationService;
import com.tdou.burptoolkit.service.TextExportService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public final class InfoGenerationPanel extends JPanel
{
    private final ClipboardService clipboardService = new ClipboardService();
    private final InfoGenerationService infoGenerationService = new InfoGenerationService();
    private final TextExportService textExportService = new TextExportService();

    private final JTextField nameField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField idCardField = new JTextField();
    private final JTextField socialCreditCodeField = new JTextField();
    private final JTextField organizationCodeField = new JTextField();
    private final JTextField bankCardField = new JTextField();
    private final JTextArea detailArea = new JTextArea();
    private final JTextArea helloWorldArea = new JTextArea();
    private final JLabel statusLabel = new JLabel("就绪");

    public InfoGenerationPanel()
    {
        setLayout(new BorderLayout(8, 8));

        add(createToolbar(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        setupField(nameField);
        setupField(phoneField);
        setupField(idCardField);
        setupField(socialCreditCodeField);
        setupField(organizationCodeField);
        setupField(bankCardField);

        detailArea.setEditable(false);
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        helloWorldArea.setEditable(false);

        generateAll();
        applyHelloWorldTemplate(infoGenerationService.helloWorldTemplates()[0]);
    }

    private JPanel createToolbar()
    {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton generate = new JButton("重新生成");
        generate.addActionListener(event -> generateAll());

        JButton copy = new JButton("复制全部");
        copy.addActionListener(event -> {
            clipboardService.copyText(currentText());
            statusLabel.setText("已复制全部信息");
        });

        JButton export = new JButton("导出结果");
        export.addActionListener(event -> {
            try
            {
                java.io.File file = textExportService.exportText(this, "info-generation-output.txt", currentText());
                if (file != null)
                {
                    statusLabel.setText("已导出到 " + file.getName());
                }
            }
            catch (RuntimeException exception)
            {
                detailArea.setText(exception.getMessage());
                detailArea.setCaretPosition(0);
                statusLabel.setText("导出失败");
            }
        });

        JButton clear = new JButton("清空");
        clear.addActionListener(event -> {
            nameField.setText("");
            phoneField.setText("");
            idCardField.setText("");
            socialCreditCodeField.setText("");
            organizationCodeField.setText("");
            bankCardField.setText("");
            detailArea.setText("");
            helloWorldArea.setText("");
            statusLabel.setText("已清空");
        });

        toolbar.add(generate);
        toolbar.add(copy);
        toolbar.add(export);
        toolbar.add(clear);
        return toolbar;
    }

    private JPanel createContent()
    {
        JPanel content = new JPanel(new BorderLayout(8, 8));
        JPanel valuesPanel = new JPanel(new GridBagLayout());
        valuesPanel.setBorder(BorderFactory.createTitledBorder("生成结果"));

        addRow(valuesPanel, 0, "姓名", nameField);
        addRow(valuesPanel, 1, "手机号", phoneField);
        addRow(valuesPanel, 2, "身份证号", idCardField);
        addRow(valuesPanel, 3, "统一社会信用代码", socialCreditCodeField);
        addRow(valuesPanel, 4, "组织机构代码", organizationCodeField);
        addRow(valuesPanel, 5, "银行卡号", bankCardField);

        detailArea.setBorder(BorderFactory.createTitledBorder("详情"));
        content.add(valuesPanel, BorderLayout.NORTH);
        content.add(createLowerSplit(), BorderLayout.CENTER);
        return content;
    }

    private JSplitPane createLowerSplit()
    {
        JPanel snippetPanel = new JPanel(new BorderLayout(8, 8));
        snippetPanel.setBorder(BorderFactory.createTitledBorder("Hello World 模板"));
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (InfoGenerationService.TemplateSnippet template : infoGenerationService.helloWorldTemplates())
        {
            JButton templateButton = new JButton(template.label());
            templateButton.addActionListener(event -> applyHelloWorldTemplate(template));
            toolbar.add(templateButton);
        }

        JButton copyTemplate = new JButton("复制模板");
        copyTemplate.addActionListener(event -> {
            clipboardService.copyText(helloWorldArea.getText());
            statusLabel.setText("已复制 Hello World 模板");
        });
        toolbar.add(copyTemplate);

        snippetPanel.add(toolbar, BorderLayout.NORTH);
        snippetPanel.add(new JScrollPane(helloWorldArea), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(detailArea),
                snippetPanel);
        splitPane.setResizeWeight(0.58d);
        return splitPane;
    }

    private void addRow(JPanel panel, int row, String label, JTextField field)
    {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(4, 8, 4, 8);
        panel.add(new JLabel(label), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1.0d;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(4, 0, 4, 8);
        panel.add(field, fieldConstraints);
    }

    private void setupField(JTextField field)
    {
        field.setEditable(false);
        field.setColumns(36);
    }

    private void generateAll()
    {
        InfoGenerationService.GeneratedInfo generatedInfo = infoGenerationService.generateAll();
        nameField.setText(generatedInfo.name().value());
        phoneField.setText(generatedInfo.phone().value());
        idCardField.setText(generatedInfo.idCard().value());
        socialCreditCodeField.setText(generatedInfo.socialCreditCode().value());
        organizationCodeField.setText(generatedInfo.organizationCode().value());
        bankCardField.setText(generatedInfo.bankCard().value());
        detailArea.setText(generatedInfo.formatBlock());
        detailArea.setCaretPosition(0);
        statusLabel.setText("已生成测试信息");
    }

    private void applyHelloWorldTemplate(InfoGenerationService.TemplateSnippet template)
    {
        helloWorldArea.setText(template.content());
        helloWorldArea.setCaretPosition(0);
        statusLabel.setText("已切换到 " + template.label() + " 模板");
    }

    private String currentText()
    {
        if (!detailArea.getText().isEmpty() && !helloWorldArea.getText().isEmpty())
        {
            return detailArea.getText() + "\nHello World 模板:\n" + helloWorldArea.getText() + '\n';
        }

        if (!detailArea.getText().isEmpty())
        {
            return detailArea.getText();
        }

        if (!helloWorldArea.getText().isEmpty())
        {
            return "Hello World 模板:\n" + helloWorldArea.getText() + '\n';
        }

        StringBuilder builder = new StringBuilder();
        appendValue(builder, "姓名", nameField);
        appendValue(builder, "手机号", phoneField);
        appendValue(builder, "身份证号", idCardField);
        appendValue(builder, "统一社会信用代码", socialCreditCodeField);
        appendValue(builder, "组织机构代码", organizationCodeField);
        appendValue(builder, "银行卡号", bankCardField);
        if (!helloWorldArea.getText().isEmpty())
        {
            builder.append('\n').append("Hello World 模板:\n").append(helloWorldArea.getText()).append('\n');
        }
        return builder.toString();
    }

    private void appendValue(StringBuilder builder, String label, JTextField field)
    {
        builder.append(label).append(": ").append(field.getText()).append('\n');
    }
}
