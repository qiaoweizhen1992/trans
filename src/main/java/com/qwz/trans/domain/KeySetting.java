package com.qwz.trans.domain;

public class KeySetting {

    public KeySetting(String name, String value, String jsSelect, String propertieSelect) {
        this.name = name;
        this.value = value;
        this.jsSelect = jsSelect;
        this.propertieSelect = propertieSelect;
    }

    private String name;

    private String value;

    private String jsSelect;

    private String propertieSelect;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getJsSelect() {
        return jsSelect;
    }

    public void setJsSelect(String jsSelect) {
        this.jsSelect = jsSelect;
    }

    public String getPropertieSelect() {
        return propertieSelect;
    }

    public void setPropertieSelect(String propertieSelect) {
        this.propertieSelect = propertieSelect;
    }
}
