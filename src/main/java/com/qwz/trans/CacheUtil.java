package com.qwz.trans;


import com.intellij.ide.util.PropertiesComponent;

import java.util.List;

public class CacheUtil {

    public static String getValue(String key) {
        return PropertiesComponent.getInstance().getValue(key);
    }
    public static void setValue(String key,String value) {
        PropertiesComponent.getInstance().setValue(key,value);
    }

    public static void setListValue(String key, List<String> value) {
        PropertiesComponent.getInstance().setList(key,value);
    }
    public static List<String> getListValue(String key) {
        return PropertiesComponent.getInstance().getList(key);
    }

}
