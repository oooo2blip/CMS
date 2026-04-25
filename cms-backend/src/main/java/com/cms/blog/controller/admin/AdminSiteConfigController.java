package com.cms.blog.controller.admin;

import com.cms.blog.common.Result;
import com.cms.blog.service.SiteConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/site-config")
@RequiredArgsConstructor
public class AdminSiteConfigController {

    private final SiteConfigService siteConfigService;

    @GetMapping
    public Result<Map<String, String>> getAll() {
        Map<String, String> configs = siteConfigService.getAllConfigs();
        return Result.success(configs);
    }

    @GetMapping("/{key}")
    public Result<String> getByKey(@PathVariable String key) {
        String value = siteConfigService.getConfigValue(key);
        return Result.success(value);
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Map<String, String> configs) {
        siteConfigService.setConfigValues(configs);
        return Result.success("保存成功", true);
    }

    @PutMapping("/{key}")
    public Result<Boolean> updateByKey(@PathVariable String key, @RequestBody Map<String, String> body) {
        String value = body.get("value");
        if (value == null) {
            value = body.get("configValue");
        }
        siteConfigService.setConfigValue(key, value);
        return Result.success("保存成功", true);
    }

    @GetMapping("/basic")
    public Result<Map<String, Object>> getBasicSettings() {
        Map<String, Object> settings = new HashMap<>();
        settings.put("siteName", siteConfigService.getConfigValue("siteName", "CMS博客系统"));
        settings.put("siteDescription", siteConfigService.getConfigValue("siteDescription", ""));
        settings.put("siteLogo", siteConfigService.getConfigValue("siteLogo", ""));
        settings.put("icp", siteConfigService.getConfigValue("icp", ""));
        settings.put("copyright", siteConfigService.getConfigValue("copyright", ""));
        settings.put("pageSize", Integer.parseInt(siteConfigService.getConfigValue("pageSize", "10")));
        settings.put("enableComment", Boolean.parseBoolean(siteConfigService.getConfigValue("enableComment", "true")));
        return Result.success(settings);
    }

    @PutMapping("/basic")
    public Result<Boolean> saveBasicSettings(@RequestBody Map<String, Object> settings) {
        Map<String, String> configs = new HashMap<>();
        
        if (settings.containsKey("siteName")) {
            configs.put("siteName", String.valueOf(settings.get("siteName")));
        }
        if (settings.containsKey("siteDescription")) {
            configs.put("siteDescription", String.valueOf(settings.get("siteDescription")));
        }
        if (settings.containsKey("siteLogo")) {
            configs.put("siteLogo", String.valueOf(settings.get("siteLogo")));
        }
        if (settings.containsKey("icp")) {
            configs.put("icp", String.valueOf(settings.get("icp")));
        }
        if (settings.containsKey("copyright")) {
            configs.put("copyright", String.valueOf(settings.get("copyright")));
        }
        if (settings.containsKey("pageSize")) {
            configs.put("pageSize", String.valueOf(settings.get("pageSize")));
        }
        if (settings.containsKey("enableComment")) {
            configs.put("enableComment", String.valueOf(settings.get("enableComment")));
        }
        
        siteConfigService.setConfigValues(configs);
        return Result.success("保存成功", true);
    }
}
