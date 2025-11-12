package com.qwz.trans;

import org.apache.commons.lang3.StringUtils;

public class ParamsUtils {

    public static final String appid = "20240511002048188";
    public static final String securityKey = "iQN3cCaewqu93RFKzcrI";
    public static final String proxyIp = "10.195.225.79";
    public static final String proxyPort = "808";

    public static void initParams() {
        String appid = CacheUtil.getValue("appid");
        if (StringUtils.isAllBlank(appid)) {
            CacheUtil.setValue("appid", ParamsUtils.appid);
        }

        String securityKey = CacheUtil.getValue("securityKey");
        if (StringUtils.isAllBlank(securityKey)) {
            CacheUtil.setValue("securityKey", ParamsUtils.securityKey);
        }
        String proxyIp = CacheUtil.getValue("proxyIp");
        if (StringUtils.isAllBlank(proxyIp)) {
            CacheUtil.setValue("proxyIp", ParamsUtils.proxyIp);
        }
        String proxyPort = CacheUtil.getValue("proxyPort");
        if (StringUtils.isAllBlank(proxyPort)) {
            CacheUtil.setValue("proxyPort", ParamsUtils.proxyPort);
        }
    }
}
