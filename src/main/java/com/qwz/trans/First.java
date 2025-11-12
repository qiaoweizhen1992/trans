package com.qwz.trans;

import cn.hutool.json.JSONObject;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.impl.ProxyShortcutSet;
import com.intellij.openapi.editor.CaretModel;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import org.apache.commons.lang3.StringUtils;

public class First extends AnAction {

    public First() {
        super();
        ParamsUtils.initParams();
    }



    @Override
    public void actionPerformed(AnActionEvent e) {
        Project project = e.getProject();
        if (project == null) return;
        Editor editor = e.getData(CommonDataKeys.EDITOR);
        if (editor == null) return;
        //Object data = e.getData();
        CaretModel caretModel = editor.getCaretModel();
        if (caretModel == null) return;
        String selectedText = editor.getSelectionModel().getSelectedText();
        ProxyShortcutSet shortcutSet    = (ProxyShortcutSet) super.getShortcutSet();
        String actionId = shortcutSet.getActionId();
        //漢譯英
        if ("zhToEn".equals(actionId)) {
            JSONObject transResult = TransApi.getTransResult(selectedText, "zh", "en");
            if (transResult != null) {
                String dst = transResult.getStr("dst");
                StringBuffer sb=new StringBuffer("駝峰命名：");
                StringBuffer dataSb=new StringBuffer("數據庫命名：");
                String[] s = dst.split(" ");
                for (int i = 0; i < s.length; i++) {
                    String s1 = s[i];
                    if (StringUtils.isNoneBlank(s1)) {
                        String lowerCase = s1.toLowerCase();
                        char upperCaseChar = 0;
                        int subIndex = 0;
                        if (i != 0) {
                            char c = s1.charAt(0);
                            upperCaseChar = Character.toUpperCase(c);
                            subIndex = 1;
                        }
                        sb.append(upperCaseChar + lowerCase.substring(subIndex));
                        dataSb.append(lowerCase + "_");
                    }
                }
                dataSb.deleteCharAt(dataSb.length() - 1);
                Messages.showInfoMessage(dst+"\n"+sb.toString()+"\n"+dataSb.toString(),transResult.getStr("src"));
            }
           /* Document document = editor.getDocument();
            SelectionModel selectionModel = editor.getSelectionModel();

            int startOffset = selectionModel.getSelectionStart();
            int endOffset = selectionModel.getSelectionEnd();


            WriteCommandAction.runWriteCommandAction(e.getProject(), () -> {
                document.replaceString(startOffset, endOffset, "dsfsdfdsfsdfdsfsdfsdfsdfdsfdf");
            });*/
        }else{
            JSONObject transResult = TransApi.getTransResult(selectedText, "en", "cht");
            if (transResult != null) {
                String dst = transResult.getStr("dst");
                Messages.showInfoMessage(dst,transResult.getStr("src"));
            }
        }
    }
    @Override
    public void update(AnActionEvent e) {
        e.getPresentation().setEnabled(e.getData(CommonDataKeys.EDITOR) != null &&
                e.getData(CommonDataKeys.EDITOR).getSelectionModel().hasSelection());
    }
}
