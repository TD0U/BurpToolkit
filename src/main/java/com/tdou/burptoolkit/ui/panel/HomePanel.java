package com.tdou.burptoolkit.ui.panel;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;

public final class HomePanel extends JPanel
{
    public HomePanel()
    {
        setLayout(new BorderLayout());

        JTextArea summary = new JTextArea();
        summary.setEditable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        summary.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        summary.setText(
                "BurpToolkit 是一个基于 Montoya API 的实用型工作台插件。\n\n"
                        + "当前能力：\n"
                        + "- 消息工具页支持 Unicode 解码、JSON 格式化、表单与 JSON 互转\n"
                        + "- 请求与响应编辑器内置工具箱视图，支持原文、自动转码、JSON 格式化三种模式\n"
                        + "- 支持 URL 与 Base64 编解码\n"
                        + "- 信息生成页支持姓名、手机号、身份证号、统一社会信用代码、组织机构代码、银行卡号，以及 ASP/ASPX/PHP/JSP Hello World 模板\n"
                        + "- 字典工具页支持去重、排序、清理空行与分隔符拆行\n"
                        + "- 提供可持久化的临时笔记\n"
                        + "- 提供从 xia_liao 迁移过来的安全参考字典和测试信息生成\n\n"
                        + "当前结构：\n"
                        + "- burp.BurpExtender 仅负责插件入口\n"
                        + "- bootstrap 负责 Burp 接线\n"
                        + "- service 负责纯文本与字典逻辑\n"
                        + "- ui 负责工作台标签页\n"
                        + "- integration 负责右键菜单与编辑器扩展\n\n"
                        + "迁移原则：\n"
                        + "- 保持工具工作流导向，而不是扫描器导向\n"
                        + "- 保持 Burp 接入层轻量，功能模块独立\n"
                        + "- 不引入高滥用风险的模块\n");

        add(new JScrollPane(summary), BorderLayout.CENTER);
    }
}
