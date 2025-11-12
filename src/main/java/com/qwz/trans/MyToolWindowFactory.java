package com.qwz.trans;

import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import groovyjarjarantlr4.v4.runtime.misc.NotNull;

public class MyToolWindowFactory implements ToolWindowFactory, DumbAware {

    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        // 创建一个简单的面板
        FYJPanel panel = new FYJPanel();
        // 创建 Content 对象
        ContentFactory contentFactory = ContentFactory.getInstance();
        Content content = contentFactory.createContent(panel.panel1, "翻譯", false);
        // 添加到工具窗口
        toolWindow.getContentManager().addContent(content);
    }
}