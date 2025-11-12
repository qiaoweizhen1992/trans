package com.qwz.trans;

import org.apache.commons.lang3.StringUtils;

import javax.swing.*;

public class GuiSetting {
    public JTextField api;
    public JTextField key;
    public JTextField proxyIp;
    public JTextField proxyPort;
    public JPanel mainPanel;
    public JPanel main;

    public GuiSetting() {
        this.api.setText(CacheUtil.getValue("appid"));
        this.key.setText(CacheUtil.getValue("securityKey"));
        this.proxyIp.setText(CacheUtil.getValue("proxyIp"));
        this.proxyPort.setText(CacheUtil.getValue("proxyPort"));
    }
}
