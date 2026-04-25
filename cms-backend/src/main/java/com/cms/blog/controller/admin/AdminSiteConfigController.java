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

    @GetMapping("/email")
    public Result<Map<String, Object>> getEmailSettings() {
        Map<String, Object> settings = new HashMap<>();
        settings.put("smtpHost", siteConfigService.getConfigValue("email.smtpHost", ""));
        settings.put("smtpPort", Integer.parseInt(siteConfigService.getConfigValue("email.smtpPort", "587")));
        settings.put("fromEmail", siteConfigService.getConfigValue("email.fromEmail", ""));
        settings.put("fromName", siteConfigService.getConfigValue("email.fromName", ""));
        settings.put("username", siteConfigService.getConfigValue("email.username", ""));
        settings.put("password", siteConfigService.getConfigValue("email.password", ""));
        settings.put("smtpAuth", Boolean.parseBoolean(siteConfigService.getConfigValue("email.smtpAuth", "true")));
        settings.put("starttlsEnable", Boolean.parseBoolean(siteConfigService.getConfigValue("email.starttlsEnable", "true")));
        return Result.success(settings);
    }

    @PutMapping("/email")
    public Result<Boolean> saveEmailSettings(@RequestBody Map<String, Object> settings) {
        Map<String, String> configs = new HashMap<>();
        
        if (settings.containsKey("smtpHost")) {
            configs.put("email.smtpHost", String.valueOf(settings.get("smtpHost")));
        }
        if (settings.containsKey("smtpPort")) {
            configs.put("email.smtpPort", String.valueOf(settings.get("smtpPort")));
        }
        if (settings.containsKey("fromEmail")) {
            configs.put("email.fromEmail", String.valueOf(settings.get("fromEmail")));
        }
        if (settings.containsKey("fromName")) {
            configs.put("email.fromName", String.valueOf(settings.get("fromName")));
        }
        if (settings.containsKey("username")) {
            configs.put("email.username", String.valueOf(settings.get("username")));
        }
        if (settings.containsKey("password")) {
            configs.put("email.password", String.valueOf(settings.get("password")));
        }
        if (settings.containsKey("smtpAuth")) {
            configs.put("email.smtpAuth", String.valueOf(settings.get("smtpAuth")));
        }
        if (settings.containsKey("starttlsEnable")) {
            configs.put("email.starttlsEnable", String.valueOf(settings.get("starttlsEnable")));
        }
        
        siteConfigService.setConfigValues(configs);
        return Result.success("保存成功", true);
    }

    @GetMapping("/security")
    public Result<Map<String, Object>> getSecuritySettings() {
        Map<String, Object> settings = new HashMap<>();
        settings.put("enableRegister", Boolean.parseBoolean(siteConfigService.getConfigValue("security.enableRegister", "true")));
        settings.put("enableCommentAudit", Boolean.parseBoolean(siteConfigService.getConfigValue("security.enableCommentAudit", "false")));
        settings.put("jwtSecret", siteConfigService.getConfigValue("security.jwtSecret", ""));
        settings.put("tokenExpire", Integer.parseInt(siteConfigService.getConfigValue("security.tokenExpire", "24")));
        settings.put("loginFailLimit", Integer.parseInt(siteConfigService.getConfigValue("security.loginFailLimit", "5")));
        settings.put("ipWhiteList", siteConfigService.getConfigValue("security.ipWhiteList", ""));
        return Result.success(settings);
    }

    @PutMapping("/security")
    public Result<Boolean> saveSecuritySettings(@RequestBody Map<String, Object> settings) {
        Map<String, String> configs = new HashMap<>();
        
        if (settings.containsKey("enableRegister")) {
            configs.put("security.enableRegister", String.valueOf(settings.get("enableRegister")));
        }
        if (settings.containsKey("enableCommentAudit")) {
            configs.put("security.enableCommentAudit", String.valueOf(settings.get("enableCommentAudit")));
        }
        if (settings.containsKey("jwtSecret")) {
            configs.put("security.jwtSecret", String.valueOf(settings.get("jwtSecret")));
        }
        if (settings.containsKey("tokenExpire")) {
            configs.put("security.tokenExpire", String.valueOf(settings.get("tokenExpire")));
        }
        if (settings.containsKey("loginFailLimit")) {
            configs.put("security.loginFailLimit", String.valueOf(settings.get("loginFailLimit")));
        }
        if (settings.containsKey("ipWhiteList")) {
            configs.put("security.ipWhiteList", String.valueOf(settings.get("ipWhiteList")));
        }
        
        siteConfigService.setConfigValues(configs);
        return Result.success("保存成功", true);
    }
}
