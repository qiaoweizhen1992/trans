package com.qwz.trans;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.roots.ProjectRootManager;
import com.intellij.openapi.vfs.VirtualFile;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class Common {

    public static String defaultPrefix = "i18_";
    public static int maxLengh = 30;

    public static String getPrefix() {
        String prefix1 = CacheUtil.getValue("prefix");
        if (StringUtils.isBlank(prefix1)) {
            CacheUtil.setValue("prefix", defaultPrefix);
            return defaultPrefix;
        }
        return prefix1;
    }

    public static List<VirtualFile> findLocalizationFiles(@NotNull AnActionEvent e) {
        VirtualFile[] roots = ProjectRootManager.getInstance(e.getProject()).getContentRoots();
        List<VirtualFile> localizationFiles = new ArrayList<>();
        for (VirtualFile root : roots) {
            findLocalizationFilesRecursively(root, localizationFiles);
        }
        return localizationFiles.stream().collect(
                Collectors.collectingAndThen(Collectors.toCollection(
                        () -> new TreeSet<>(Comparator.comparing(p -> p.getPath()))), ArrayList::new)
        );
    }

    private static void findLocalizationFilesRecursively(VirtualFile fileOrDir, List<VirtualFile> localizationFiles) {
        if (fileOrDir.isDirectory()) {
            VirtualFile[] children = fileOrDir.getChildren();
            for (VirtualFile child : children) {
                findLocalizationFilesRecursively(child, localizationFiles);
            }
        } else if (fileOrDir.getFileType().getName().toUpperCase().equals("PROPERTIES")||fileOrDir.getName().toUpperCase().startsWith("LANG_")) {
            localizationFiles.add(fileOrDir);
        }
    }
}
