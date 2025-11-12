package com.qwz.trans;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.intellij.openapi.ui.Messages;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.Closeable;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URLEncoder;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Map;

public class HttpGet {
    protected static final int SOCKET_TIMEOUT = 5000;

    public static JSONObject get(String host, Map<String, String> params) {
        String sendUrl = getUrlWithQueryString(host, params);
        HttpRequest httpRequest = HttpUtil.createGet(sendUrl);
        final Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(CacheUtil.getValue("proxyIp"), Integer.parseInt(CacheUtil.getValue("proxyPort"))));
        httpRequest.setProxy(proxy);
        httpRequest.setConnectionTimeout(SOCKET_TIMEOUT);
        try {
            HttpResponse execute = httpRequest.execute();
            if (execute.isOk()) {
                JSONObject jsonObject = JSONUtil.parseObj(execute.body());
                return jsonObject.getJSONArray("trans_result").getJSONObject(0);
            }
        }catch (Exception e) {
            Messages.showErrorDialog(e.getMessage(), "請求失敗");
        }
        return null;
    }

    public static String getUrlWithQueryString(String url, Map<String, String> params) {
        if (params == null) {
            return url;
        }

        StringBuilder builder = new StringBuilder(url);
        if (url.contains("?")) {
            builder.append("&");
        } else {
            builder.append("?");
        }

        int i = 0;
        for (String key : params.keySet()) {
            String value = params.get(key);
            if (value == null) { // 过滤空的key
                continue;
            }

            if (i != 0) {
                builder.append('&');
            }

            builder.append(key);
            builder.append('=');
            builder.append(encode(value));

            i++;
        }

        return builder.toString();
    }

    protected static void close(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 对输入的字符串进行URL编码, 即转换为%20这种形式
     *
     * @param input 原文
     * @return URL编码. 如果编码失败, 则返回原文
     */
    public static String encode(String input) {
        if (input == null) {
            return "";
        }

        try {
            return URLEncoder.encode(input, "utf-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        return input;
    }

    private static TrustManager myX509TrustManager = new X509TrustManager() {

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return null;
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        }
    };

}
