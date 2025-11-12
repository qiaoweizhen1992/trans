package com.qwz.trans;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public class MySettingsConfigurable implements Configurable {

    private GuiSetting guiSetting;

    @Nls(capitalization = Nls.Capitalization.Title)
    @Override
    public String getDisplayName() {
        return "翻譯設置";
    }

    @Nullable
    @Override
    public JComponent createComponent() {
        if (guiSetting == null) {
            ParamsUtils.initParams();
            guiSetting = new GuiSetting();
            // 添加事件监听等逻辑
        }
        return this.guiSetting.main;
    }

    @Override
    public boolean isModified() {
        return  !(StringUtils.equals(this.guiSetting.api.getText(),CacheUtil.getValue("appid")) &&
                StringUtils.equals(this.guiSetting.key.getText(),CacheUtil.getValue("securityKey")) &&
                StringUtils.equals(this.guiSetting.proxyPort.getText(),CacheUtil.getValue("proxyPort")) &&
                StringUtils.equals(this.guiSetting.proxyIp.getText(),CacheUtil.getValue("proxyIp")));
    }

    @Override
    public void apply(){
        CacheUtil.setValue("appid", guiSetting.api.getText());
        CacheUtil.setValue("securityKey", guiSetting.key.getText());
        CacheUtil.setValue("proxyIp", guiSetting.proxyIp.getText());
        CacheUtil.setValue("proxyPort", guiSetting.proxyPort.getText());
    }

    @Override
    public void reset() {
        // 重置设置到默认值
    }

}