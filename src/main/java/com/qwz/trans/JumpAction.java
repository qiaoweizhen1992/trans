package com.qwz.trans;

import com.intellij.codeInsight.TargetElementUtil;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.PlatformDataKeys;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiMethod;
import com.intellij.psi.PsiType;

public class JumpAction extends AnAction {

    @Override
    public void actionPerformed(AnActionEvent e) {
        Project project = e.getProject();
        Editor editor = e.getData(PlatformDataKeys.EDITOR);
        if (project == null || editor == null) return;

        // 获取当前鼠标所在的位置
        int offset = editor.getCaretModel().getOffset();

        // 获取该位置对应的 PSI 元素
        PsiElement element = TargetElementUtil.findTargetElement(editor, TargetElementUtil.ELEMENT_NAME_ACCEPTED | TargetElementUtil.REFERENCED_ELEMENT_ACCEPTED);
        if (element instanceof PsiMethod) {
            PsiMethod method = (PsiMethod) element;

            // 获取方法的返回类型
            PsiType returnType = method.getReturnType();
            String returnTypeString = returnType != null ? returnType.getCanonicalText() : "void";

            // 输出方法名和返回类型
            System.out.println();
            System.out.println("Return Type: " + returnTypeString);
        } else {
            System.out.println("Cursor is not on a method.");
        }
    }
}
