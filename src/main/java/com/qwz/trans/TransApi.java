package com.qwz.trans;


import cn.hutool.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class TransApi {
    private static final String TRANS_API_HOST = "https://fanyi-api.baidu.com/api/trans/vip/translate";
    //private static final String appid="20240511002048188";
    //private static final String securityKey="iQN3cCaewqu93RFKzcrI";

    public  static JSONObject getTransResult(String query, String from, String to) {
        Map<String, String> params = buildParams(query, from, to);
        return HttpGet.get(TRANS_API_HOST, params);
    }

    private static Map<String, String> buildParams(String query, String from, String to) {
        Map<String, String> params = new HashMap<String, String>();
        params.put("q", query);
        params.put("from", from);
        params.put("to", to);
        params.put("appid", CacheUtil.getValue("appid"));
        // 随机数
        String salt = String.valueOf(System.currentTimeMillis());
        params.put("salt", salt);
        // 签名
        String src = CacheUtil.getValue("appid") + query + salt + CacheUtil.getValue("securityKey"); // 加密前的原文
        params.put("sign", MD5.md5(src));
        return params;
    }

}
