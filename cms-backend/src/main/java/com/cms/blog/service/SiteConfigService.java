package com.cms.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.blog.entity.SiteConfig;

import java.util.Map;

public interface SiteConfigService extends IService<SiteConfig> {

    Map<String, String> getAllConfigs();

    String getConfigValue(String key);

    String getConfigValue(String key, String defaultValue);

    void setConfigValue(String key, String value);

    void setConfigValues(Map<String, String> configs);
}
