package com.qwz.trans;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ResetSetting extends AnAction {
    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        List<VirtualFile> localizationFiles = Common.findLocalizationFiles(e);
        SettingFiles dialog = new SettingFiles(localizationFiles);
        dialog.pack();
        dialog.setVisible(true);
    }
}
