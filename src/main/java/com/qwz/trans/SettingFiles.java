package com.qwz.trans;

import cn.hutool.json.JSONUtil;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.vfs.VirtualFile;
import com.qwz.trans.domain.KeySetting;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class SettingFiles extends JDialog {
    private JPanel contentPane;
    private JButton buttonOK;
    private JButton buttonCancel;
    private JPanel content_jpanel;
    private JPanel codeSet;
    private List<VirtualFile> localizationFiles;

    private String[] langs = new String[]{"繁體中文", "英文", "簡體中文"};

    private String[] codeTypes = {"HTML", "JavaScript", "JAVA"};

    public SettingFiles(List<VirtualFile> localizationFiles) {
        super();
        this.setTitle("設置國際化文件");
        this.setSize(700, 600);
        this.setLocationRelativeTo(null); // 居中显示
        this.localizationFiles = localizationFiles;
        this.setMinimumSize(new Dimension(700, 500));
        this.setResizable(true);
        setContentPane(contentPane);
        setModal(true);
        getRootPane().setDefaultButton(buttonOK);

        buttonOK.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                onOK();
            }
        });

        buttonCancel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                onCancel();
            }
        });

        // call onCancel() when cross is clicked
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                onCancel();
            }
        });

        // call onCancel() on ESCAPE
        contentPane.registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                onCancel();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        initList();
    }


    private void initList() {
        content_jpanel.setLayout(new GridBagLayout());
        for (int i = 0; i < localizationFiles.size(); i++) {
            GridBagConstraints lableGBC = new GridBagConstraints();
            lableGBC.fill = GridBagConstraints.HORIZONTAL;
            lableGBC.weightx = 0.2;
            GridBagConstraints comboxGBC = new GridBagConstraints();
            comboxGBC.fill = GridBagConstraints.HORIZONTAL;
            comboxGBC.weightx = 0.6;
            GridBagConstraints jbuttonGBC = new GridBagConstraints();
            jbuttonGBC.fill = GridBagConstraints.HORIZONTAL;
            jbuttonGBC.weightx = 0.2;
            VirtualFile file = localizationFiles.get(i);
            String name = file.getName();
            JLabel label = new JLabel(name);
            label.setToolTipText(file.getPath());
            lableGBC.gridy = i;
            content_jpanel.add(label, lableGBC);
            JComboBox comboBox = new ComboBox(langs);//new JComboBox(langs);
            comboxGBC.gridy = i;
            content_jpanel.add(comboBox, comboxGBC);
            JButton button = new JButton("刪除");
            button.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    removeCurrentRowComponents(comboxGBC.gridy);
                }
            });
            jbuttonGBC.gridy = i;
            content_jpanel.add(button, jbuttonGBC);
        }
        codeSet.setLayout(new GridBagLayout());
        GridBagConstraints lableQZGBC = new GridBagConstraints();
        lableQZGBC.fill = GridBagConstraints.HORIZONTAL;
        lableQZGBC.weightx = 0.2;
        GridBagConstraints textQZGBC = new GridBagConstraints();
        textQZGBC.fill = GridBagConstraints.HORIZONTAL;
        textQZGBC.weightx = 0.3;
        JLabel labelQZ = new JLabel("前綴");
        JTextField textQZField = new JTextField(Common.getPrefix());
        JComboBox comboBox = new ComboBox(new String[]{"中文拼音駝峰","中文拼音下劃線","英文駝峰","英文下劃線","自定義"});//new JComboBox(langs);
        GridBagConstraints keySC = new GridBagConstraints();
        keySC.fill = GridBagConstraints.HORIZONTAL;
        keySC.weightx = 0.3;
        lableQZGBC.gridy = 0;
        textQZGBC.gridy = 0;
        keySC.gridy = 0;
        codeSet.add(labelQZ, lableQZGBC);
        codeSet.add(textQZField, textQZGBC);
        codeSet.add(comboBox, keySC);

        for (int i = 0; i < codeTypes.length; i++) {
            GridBagConstraints lableGBC = new GridBagConstraints();
            lableGBC.fill = GridBagConstraints.HORIZONTAL;
            lableGBC.weightx = 0.2;
            GridBagConstraints textGBC = new GridBagConstraints();
            textGBC.fill = GridBagConstraints.HORIZONTAL;
            textGBC.weightx = 0.4;
            GridBagConstraints checkJSGBC = new GridBagConstraints();
            checkJSGBC.fill = GridBagConstraints.HORIZONTAL;
            checkJSGBC.weightx = 0.2;
            JLabel label = new JLabel(codeTypes[i]);
            lableGBC.gridy = i+1;
            textGBC.gridy = i+1;
            checkJSGBC.gridy = i+1;
            codeSet.add(label, lableGBC);
            JTextField textField = new JTextField();
            textField.setText(getDefaultText(codeTypes[i]));
            codeSet.add(textField, textGBC);
            JCheckBox checkBoxJS = new JCheckBox();
            checkBoxJS.setText("JS");
            codeSet.add(checkBoxJS, checkJSGBC);
            JCheckBox checkBoxProp = new JCheckBox();
            checkBoxProp.setText("Properties");
            codeSet.add(checkBoxProp, checkJSGBC);
        }
    }

    private String getDefaultText(String codeType) {
        switch (codeType) {
            case "HTML":
                return "[[#{key}]]";
            case "JavaScript":
                return "i18n(\"key\")";
            case "JAVA":
                return "MessageUtils.message(\"key\")";
        }
        return "";
    }

    private void removeCurrentRowComponents(int gridy) {
        Component[] components = content_jpanel.getComponents();
        GridBagLayout layout = (GridBagLayout) content_jpanel.getLayout();
        for (Component component : components) {
            GridBagConstraints constraints = layout.getConstraints(component);
            if (constraints.gridy == gridy) {
                content_jpanel.remove(component);
            }
        }
        content_jpanel.revalidate();
        content_jpanel.repaint();
    }

    private void onOK() {
        List<String> texts = new ArrayList<String>();
        Component[] components = content_jpanel.getComponents();
        for (Component component : components) {
            if (component instanceof JLabel) {
                JLabel targetComponent = (JLabel) component;
                texts.add(targetComponent.getToolTipText());

            } else if (component instanceof JComboBox) {
                texts.add(((JComboBox) component).getSelectedItem().toString());
            }
        }
        CacheUtil.setListValue("fileName", texts);
        Component[] codeTypes = codeSet.getComponents();
        String text = ((JTextField) codeTypes[1]).getText();
        CacheUtil.setValue("prefix", text);
        String keySc = ((JComboBox) codeTypes[2]).getSelectedItem().toString();
        CacheUtil.setValue("key_sc", keySc);
        int jump = 3;
        List<KeySetting> keySettings = new ArrayList<>();
        for (int i = 0; i < (codeTypes.length - jump) / 4; i++) {
            String labelValue = ((JLabel) codeTypes[i * 4 + jump]).getText();
            String textValue = ((JTextField) codeTypes[i * 4 + jump+1]).getText();
            String jsSelect = ((JCheckBox) codeTypes[i * 4 + jump+2]).isSelected() ? "1" : "0";
            String propertieSelect = ((JCheckBox) codeTypes[i * 4 + jump+3]).isSelected() ? "1" : "0";
            KeySetting keySetting = new KeySetting(labelValue, textValue, jsSelect, propertieSelect);
            keySettings.add(keySetting);

        }
        CacheUtil.setValue("keySetting", JSONUtil.toJsonStr(keySettings));
        dispose();
    }

    private void onCancel() {
        // add your code here if necessary
        dispose();
    }

    private void createUIComponents() {
        // TODO: place custom component creation code here
    }
}
