package com.cms.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.blog.entity.SiteConfig;
import com.cms.blog.mapper.SiteConfigMapper;
import com.cms.blog.service.SiteConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SiteConfigServiceImpl extends ServiceImpl<SiteConfigMapper, SiteConfig> implements SiteConfigService {

    @Override
    public Map<String, String> getAllConfigs() {
        List<SiteConfig> configs = this.list();
        Map<String, String> result = new HashMap<>();
        for (SiteConfig config : configs) {
            result.put(config.getConfigKey(), config.getConfigValue());
        }
        return result;
    }

    @Override
    public String getConfigValue(String key) {
        SiteConfig config = this.lambdaQuery()
                .eq(SiteConfig::getConfigKey, key)
                .one();
        return config != null ? config.getConfigValue() : null;
    }

    @Override
    public String getConfigValue(String key, String defaultValue) {
        String value = getConfigValue(key);
        return value != null ? value : defaultValue;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setConfigValue(String key, String value) {
        SiteConfig config = this.lambdaQuery()
                .eq(SiteConfig::getConfigKey, key)
                .one();
        
        if (config == null) {
            config = new SiteConfig();
            config.setConfigKey(key);
            config.setConfigValue(value);
            this.save(config);
        } else {
            config.setConfigValue(value);
            this.updateById(config);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setConfigValues(Map<String, String> configs) {
        for (Map.Entry<String, String> entry : configs.entrySet()) {
            setConfigValue(entry.getKey(), entry.getValue());
        }
    }
}
