package com.qwz.trans;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.file.FileAppender;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.github.houbb.opencc4j.core.impl.ZhConvertBootstrap;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.SelectionModel;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.util.io.FileUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.qwz.trans.domain.KeySetting;
import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

public class Internationalization extends AnAction {

    public static List<VirtualFile> localizationFiles;
    public VirtualFile mainVirtualFile;//繁體中文
    public Map<String, List<VirtualFile>> other = new HashMap<>();
    public Map<String, String> mainKeysAndValue = new HashMap<>();
    public static Map<String, String> langWithKey = new HashMap<String, String>();
    public static ZhConvertBootstrap zhConvertBootstrap = ZhConvertBootstrap.newInstance();
    public String changeJSOrJavaOrAll = "ALL";

    public Internationalization() {
        super();
        ParamsUtils.initParams();
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        List<String> fileNames = CacheUtil.getListValue("fileName");
        Project project = e.getProject();
        if (project == null) return;
        localizationFiles = Common.findLocalizationFiles(e);
        if (fileNames.isEmpty()) {
            toSetting();
            return;
        } else {
            //checkKeyExist(null);
            for (int i = 0; i < fileNames.size(); i = i + 2) {
                String fileName = fileNames.get(i);
                String lang = fileNames.get(i + 1);
                langWithKey.put(fileName, lang);
            }
        }
        if (!langWithKey.isEmpty()) {
            Editor editor = e.getRequiredData(CommonDataKeys.EDITOR);
            Document document = editor.getDocument();
            SelectionModel selectionModel = editor.getSelectionModel();
            int startOffset = selectionModel.getSelectionStart();
            int endOffset = selectionModel.getSelectionEnd();
            PsiFile psiFile = PsiDocumentManager.getInstance(project).getPsiFile(editor.getDocument());
            if (startOffset != endOffset) { // 确保有选中的文本
                PsiElement elementAtStart = psiFile.findElementAt(startOffset);
                PsiElement elementAtEnd = psiFile.findElementAt(endOffset - 1);
                if (elementAtStart != null && elementAtEnd != null) {
                    String language = detectLanguage(elementAtStart, elementAtEnd);
                    String selectedText = document.getText(new TextRange(startOffset, endOffset));
                    String fanti;
                    String jianti;
                    if (zhConvertBootstrap.isTraditional(selectedText)) {//判斷是否是繁體
                        fanti = selectedText;
                        jianti = zhConvertBootstrap.toSimple(selectedText);
                    } else {//判斷是否是簡體
                        jianti = selectedText;
                        fanti = zhConvertBootstrap.toTraditional(selectedText);
                    }
                    String english = getEnglish(jianti);
                    String i18nKey = getI18nKey(jianti, english);
                    if (i18nKey == null) {
                        return;
                    }
                    boolean b = checkKeyExist(i18nKey, language, project);
                    toReplace(e, i18nKey, startOffset, endOffset, language, document);
                    if (!b) {
                        //mainVirtualFile.
                        toWriteText(e, mainVirtualFile, i18nKey, fanti);
                        other.forEach((key, value) -> {
                            switch (key) {
                                case "繁體中文" -> {
                                    value.forEach(item -> {
                                        toWriteText(e, item, i18nKey, fanti);
                                    });
                                    break;
                                }
                                case "簡體中文" -> {
                                    value.forEach(item -> {
                                        toWriteText(e, item, i18nKey, jianti);
                                    });
                                    break;
                                }
                                case "英文" -> {
                                    value.forEach(item -> {
                                        toWriteText(e, item, i18nKey, english);
                                    });
                                    break;
                                }
                            }
                        });
                    }
                }
            }
        }
    }

    private void toWriteText(@NotNull AnActionEvent e, VirtualFile mainVirtualFile, String i18nKey, String fanti) {
        if (changeJSOrJavaOrAll.equals("JS") && mainVirtualFile.getName().toUpperCase().endsWith("PROPERTIES")) {
            return;
        }
        if (changeJSOrJavaOrAll.equals("JAVA") && mainVirtualFile.getName().toUpperCase().endsWith(".JS")) {
            return;
        }

        WriteCommandAction.runWriteCommandAction(e.getProject(), () -> {
            Document target = FileDocumentManager.getInstance().getDocument(mainVirtualFile);
            String appendString = "\n" + i18nKey + " = " + fanti;
            if (mainVirtualFile.getName().toUpperCase().endsWith(".JS")) {
                appendString = "\nvar " + i18nKey + " = '" + fanti + "'";
            }
            if (target != null) {
                // 如果文件已经被打开，直接在文档中追加
                FileAppender appender = new FileAppender(new File(mainVirtualFile.getPath()), 1, false);
                appender.append(appendString);
                appender.flush();
                mainVirtualFile.refresh(true, false);
            } else {
                // 如果文件没有被打开，则通过读写操作追加
                try {
                    String path = mainVirtualFile.getPath();
                    File file = new File(path);
                    FileUtil.appendToFile(file, appendString);
                } catch (Exception exe) {
                    throw new RuntimeException("Error writing to file", exe);
                }
            }
        });
    }

    private void toReplace(@NotNull AnActionEvent e, String i18nKey, int startOffset, int endOffset, String language, Document document) {
        if (startOffset > 0) {
            String startText = document.getText(new TextRange(startOffset - 1, startOffset));
            if (StringUtils.equals(startText, "'") || StringUtils.equals(startText, "\"")) {
                startOffset--;
            }
            String endText = document.getText(new TextRange(endOffset, endOffset + 1));
            if (StringUtils.equals(endText, "'") || StringUtils.equals(endText, "\"")) {
                endOffset++;
            }
        }
        List<KeySetting> keySettings=JSONUtil.toList(JSONUtil.parseArray(CacheUtil.getValue("keySetting")),KeySetting.class);
        Optional<KeySetting> first = keySettings.stream().filter(item -> item.getName().equals(language)).findFirst();
        if (first.isPresent()) {
            String code = first.get().getValue().replace("key", i18nKey);
            int finalEndOffset = endOffset;
            int finalStartOffset = startOffset;
            WriteCommandAction.runWriteCommandAction(e.getProject(), () -> {
                document.replaceString(finalStartOffset, finalEndOffset, code);
            });
        }
    }

    private boolean checkKeyExist(String i18nKey, String language, Project project) {
        String keySetting = CacheUtil.getValue("keySetting");
        List<KeySetting> keySettings=JSONUtil.toList(JSONUtil.parseArray(keySetting),KeySetting.class);
        Optional<KeySetting> first = keySettings.stream().filter(item -> item.getName().equals(language)).findFirst();
        AtomicReference<String> fantiFileName = new AtomicReference<>();
        if (first.isPresent()) {
            if (first.get().getJsSelect().equals("1") && first.get().getPropertieSelect().equals("0")) {
                langWithKey.forEach((key, value) -> {
                    if (value.equals("繁體中文") && key.toUpperCase().endsWith(".JS")) {
                        changeJSOrJavaOrAll = "JS";
                        fantiFileName.set(key);
                    }
                });
            } else if (first.get().getPropertieSelect().equals("1")) {
                changeJSOrJavaOrAll = first.get().getJsSelect().equals("0") ? "JAVA" : "ALL";
                langWithKey.forEach((key, value) -> {
                    if (value.equals("繁體中文")) {
                        fantiFileName.set(key);
                    }
                });
            }
        }

        mainKeysAndValue.clear();
        other.clear();
        localizationFiles.forEach(item -> {
            if (item.getPath().equals(fantiFileName.get())) {
                String read = null;
                mainVirtualFile = item;
                try {
                    read = IoUtil.read(new FileInputStream(new File(mainVirtualFile.getPath())), Charset.forName("UTF-8"));
                    System.out.println(read);
                    String[] split = read.split("\n|\r|\r\n");
                    Arrays.asList(split).stream().filter(item1 -> StringUtils.isNoneBlank(item1) && !item1.startsWith("#") && !item1.startsWith("//") && item1.contains("=")).forEach(local -> {
                        int index = local.indexOf("=");
                        mainKeysAndValue.put(local.substring(0, index).replace("var ", "").trim(), local.substring(index + 1));
                    });
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            } else {
                String s = langWithKey.get(item.getPath());
                if (s != null) {
                    other.computeIfAbsent(s, k -> new ArrayList<>());
                    other.get(s).add(item);
                }
            }
        });
        System.out.println("i18nKey:=" + i18nKey);
        System.out.println(mainKeysAndValue.size());
        System.out.println(mainKeysAndValue.containsKey(i18nKey));
        return mainKeysAndValue.containsKey(i18nKey);
    }

    private String getI18nKey(String chinese, String english) {
        StringBuilder sb = new StringBuilder(Common.getPrefix());
        String keySc = CacheUtil.getValue("key_sc");
        switch (keySc) {
            case "中文拼音駝峰":
            case "中文拼音下劃線": {
                String[] chineseByHY = getChineseByHY(chinese);
                for (int i = 0; i < chineseByHY.length; i++) {
                    String s = chineseByHY[i].toLowerCase();
                    if (sb.length() > Common.maxLengh) {
                        sb.append(StringUtils.equals(keySc, "中文拼音駝峰") ? (s.substring(0, 1).toUpperCase()) : ("_" + s));
                    } else {
                        sb.append(StringUtils.equals(keySc, "中文拼音駝峰") ? (s.substring(0, 1).toUpperCase() + s.substring(1)) : ((i == 0 ? "" : "_") + s));
                    }
                }
                break;
            }
            case "英文駝峰":
            case "英文下劃線": {
                String[] split = english.split(" ");
                for (int i = 0; i < split.length; i++) {
                    String s = split[i].toLowerCase();
                    if (sb.length() > Common.maxLengh) {
                        sb.append(StringUtils.equals(keySc, "英文駝峰") ? (s.substring(0, 1).toUpperCase()) : ("_" + s));
                    } else {
                        sb.append(StringUtils.equals(keySc, "英文駝峰") ? (s.substring(0, 1).toUpperCase() + s.substring(1)) : ((i == 0 ? "" : "_") + s));
                    }
                }
                break;
            }
            case "自定義": {
                String input = JOptionPane.showInputDialog(
                        null,
                        "请输入您的KEY:",
                        "KEY",
                        JOptionPane.QUESTION_MESSAGE
                );
                if (input == null) {
                    return null;
                }
                sb.append(input);
                break;
            }
        }
        return sb.toString();
    }

    public String[] getChineseByHY(String chinese) {
        HanyuPinyinOutputFormat format = new HanyuPinyinOutputFormat();
        format.setCaseType(HanyuPinyinCaseType.LOWERCASE);
        format.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
        List<String> result = new ArrayList<>();
        char[] chars = chinese.toCharArray();
        for (char c : chars) {
            if (Character.isWhitespace(c)) {
                continue;
            }
            if (c >= '\u4e00' && c <= '\u9fa5') {
                try {
                    String[] pinyin = PinyinHelper.toHanyuPinyinStringArray(c, format);
                    result.add(pinyin[0]);
                } catch (BadHanyuPinyinOutputFormatCombination e) {
                    e.printStackTrace();
                }
            }
        }
        return result.toArray(new String[result.size()]);
    }

    private String getEnglish(String selectedText) {
        JSONObject transResult = TransApi.getTransResult(selectedText, "zh", "en");
        return transResult.getStr("dst");
    }

    private String detectLanguage(PsiElement startElement, PsiElement endElement) {
        if (isJavaScript(startElement, endElement)) {
            return "JavaScript";
        } else if (isHTML(startElement, endElement)) {
            return "HTML";
        } else if (isJAVA(startElement, endElement)) {
            return "JAVA";
        }
        return null;
    }

    private boolean isJavaScript(PsiElement startElement, PsiElement endElement) {
        // 这里可以根据实际情况添加更复杂的逻辑
        return "JavaScript".equals(startElement.getLanguage().getID());
    }

    private boolean isJAVA(PsiElement startElement, PsiElement endElement) {
        // 这里可以根据实际情况添加更复杂的逻辑
        return "JAVA".equals(startElement.getLanguage().getID());
    }

    private boolean isHTML(PsiElement startElement, PsiElement endElement) {
        // 这里可以根据实际情况添加更复杂的逻辑
        return "HTML".equals(startElement.getLanguage().getID()) || "XML".equals(startElement.getLanguage().getID());
    }

    private void toSetting() {
        SettingFiles dialog = new SettingFiles(localizationFiles);
        dialog.pack();
        dialog.setVisible(true);
    }

}
