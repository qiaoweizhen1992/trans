package com.qwz.trans;


import cn.hutool.json.JSONObject;
import org.apache.commons.lang3.StringUtils;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FYJPanel {
    public JPanel panel1;
    private JTextArea textTop;
    private JButton h_e;
    private JButton e_h;
    private JTextArea textDown;

    public FYJPanel() {
        h_e.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String text = textTop.getText();
                if(StringUtils.isNotBlank(text)) {
                    JSONObject transResult = TransApi.getTransResult(text, "zh", "en");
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
                        textDown.setText(dst+"\n"+sb.toString()+"\n"+dataSb.toString());
                    }
                }
            }
        });
        e_h.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String text = textTop.getText();
                if (StringUtils.isNotBlank(text)) {
                    JSONObject transResult = TransApi.getTransResult(text, "en", "cht");
                    if (transResult != null) {
                        String dst = transResult.getStr("dst");
                        textDown.setText(dst);
                    }
                }
            }
        });
    }


}
