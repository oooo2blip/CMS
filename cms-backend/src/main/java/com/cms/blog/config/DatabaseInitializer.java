package com.cms.blog.config;

import com.cms.blog.entity.Article;
import com.cms.blog.entity.Category;
import com.cms.blog.entity.Tag;
import com.cms.blog.entity.User;
import com.cms.blog.mapper.ArticleMapper;
import com.cms.blog.mapper.CategoryMapper;
import com.cms.blog.mapper.TagMapper;
import com.cms.blog.mapper.UserMapper;
import com.cms.blog.service.ArticleService;
import com.cms.blog.service.TagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final ArticleMapper articleMapper;
    private final ArticleService articleService;
    private final TagService tagService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            initializeDatabase();
            initializeAdminUser();
            initializeCategories();
            initializeTags();
            initializeSampleArticles();
            log.info("数据库初始化完成");
        } catch (Exception e) {
            log.error("数据库初始化失败: {}", e.getMessage(), e);
        }
    }

    private void initializeDatabase() {
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name='user'",
                    Integer.class
            );
            
            if (count == null || count == 0) {
                log.info("数据库表不存在，开始执行初始化脚本...");
                executeSchemaScript();
                log.info("数据库表创建完成");
            } else {
                log.info("数据库表已存在，跳过表创建");
            }
        } catch (Exception e) {
            log.warn("检查数据库表时出错，尝试执行初始化脚本: {}", e.getMessage());
            executeSchemaScript();
        }
    }

    private void executeSchemaScript() {
        try {
            ClassPathResource resource = new ClassPathResource("schema.sql");
            String sql = FileCopyUtils.copyToString(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)
            );
            
            String[] statements = sql.split(";");
            for (String statement : statements) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    try {
                        jdbcTemplate.execute(trimmed);
                    } catch (Exception e) {
                        log.debug("执行SQL语句时出错（可能已存在）: {}", trimmed);
                    }
                }
            }
        } catch (Exception e) {
            log.error("执行schema.sql失败: {}", e.getMessage(), e);
        }
    }

    private void initializeAdminUser() {
        try {
            Long count = userMapper.selectCount(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                            .eq(User::getUsername, "admin")
            );
            
            if (count == 0) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setEmail("admin@example.com");
                admin.setNickname("管理员");
                admin.setRole("admin");
                admin.setStatus(1);
                admin.setCreatedAt(LocalDateTime.now());
                admin.setUpdatedAt(LocalDateTime.now());
                admin.setDeleted(0);
                
                userMapper.insert(admin);
                log.info("默认管理员用户已创建: admin / admin123");
            } else {
                log.info("管理员用户已存在，跳过创建");
            }
        } catch (Exception e) {
            log.error("创建管理员用户失败: {}", e.getMessage(), e);
        }
    }

    private void initializeCategories() {
        try {
            Long count = categoryMapper.selectCount(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Category>()
            );
            
            if (count == 0) {
                String[] categoryNames = {"技术", "生活", "随笔", "教程", "分享"};
                String[] categoryDescs = {"技术相关文章", "生活随笔", "日常随笔", "技术教程", "经验分享"};
                
                for (int i = 0; i < categoryNames.length; i++) {
                    Category category = new Category();
                    category.setName(categoryNames[i]);
                    category.setDescription(categoryDescs[i]);
                    category.setSort(i + 1);
                    category.setStatus(1);
                    category.setCreatedAt(LocalDateTime.now());
                    category.setUpdatedAt(LocalDateTime.now());
                    category.setDeleted(0);
                    categoryMapper.insert(category);
                }
                log.info("默认分类已创建");
            }
        } catch (Exception e) {
            log.error("创建分类失败: {}", e.getMessage(), e);
        }
    }

    private void initializeTags() {
        try {
            Long count = tagMapper.selectCount(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Tag>()
            );
            
            if (count == 0) {
                String[][] tags = {
                        {"Java", "#409EFF"},
                        {"Spring Boot", "#67C23A"},
                        {"Vue", "#E6A23C"},
                        {"JavaScript", "#F56C6C"},
                        {"Python", "#909399"},
                        {"MySQL", "#409EFF"},
                        {"Redis", "#67C23A"},
                        {"Docker", "#E6A23C"},
                        {"Linux", "#F56C6C"},
                        {"算法", "#909399"}
                };
                
                for (String[] tag : tags) {
                    Tag t = new Tag();
                    t.setName(tag[0]);
                    t.setColor(tag[1]);
                    t.setStatus(1);
                    t.setCreatedAt(LocalDateTime.now());
                    t.setUpdatedAt(LocalDateTime.now());
                    t.setDeleted(0);
                    tagMapper.insert(t);
                }
                log.info("默认标签已创建");
            }
        } catch (Exception e) {
            log.error("创建标签失败: {}", e.getMessage(), e);
        }
    }

    private void initializeSampleArticles() {
        try {
            Long count = articleMapper.selectCount(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Article>()
            );
            
            if (count == 0) {
                User admin = userMapper.selectOne(
                        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                                .eq(User::getUsername, "admin")
                );
                
                Category techCategory = categoryMapper.selectOne(
                        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Category>()
                                .eq(Category::getName, "技术")
                );
                
                if (admin != null && techCategory != null) {
                    createSampleArticle(
                            admin.getId(),
                            techCategory.getId(),
                            Arrays.asList(1L, 2L),
                            "Spring Boot 3 快速入门指南",
                            "本文将带你快速了解Spring Boot 3的新特性和基本使用方法，帮助你快速上手构建现代Java应用。",
                            "# Spring Boot 3 快速入门\n\n" +
                            "## 简介\n\n" +
                            "Spring Boot 3 是Spring框架的最新版本，基于Spring Framework 6，支持Java 17及以上版本。\n\n" +
                            "## 新特性\n\n" +
                            "### 1. 原生GraalVM支持\n\n" +
                            "Spring Boot 3 提供了对GraalVM原生镜像的一流支持，让你的应用启动更快、内存占用更小。\n\n" +
                            "### 2. Jakarta EE 9+ 支持\n\n" +
                            "全面支持Jakarta EE 9+规范，包名从`javax.*`迁移到`jakarta.*`。\n\n" +
                            "### 3. 问题追踪\n\n" +
                            "新增的问题追踪功能让调试变得更加简单。\n\n" +
                            "## 快速开始\n\n" +
                            "```java\n" +
                            "@SpringBootApplication\n" +
                            "public class Application {\n" +
                            "    public static void main(String[] args) {\n" +
                            "        SpringApplication.run(Application.class, args);\n" +
                            "    }\n" +
                            "}\n" +
                            "```\n\n" +
                            "## 总结\n\n" +
                            "Spring Boot 3带来了许多激动人心的新特性，是时候升级你的项目了！",
                            1
                    );

                    createSampleArticle(
                            admin.getId(),
                            techCategory.getId(),
                            Arrays.asList(3L, 4L),
                            "Vue 3 Composition API 最佳实践",
                            "深入探讨Vue 3 Composition API的使用技巧和最佳实践，帮助你写出更优雅的Vue代码。",
                            "# Vue 3 Composition API 最佳实践\n\n" +
                            "## 为什么选择Composition API\n\n" +
                            "Composition API是Vue 3引入的新特性，它提供了一种更灵活的方式来组织组件逻辑。\n\n" +
                            "## 基本概念\n\n" +
                            "### setup函数\n\n" +
                            "```javascript\n" +
                            "import { ref, computed, onMounted } from 'vue'\n\n" +
                            "export default {\n" +
                            "  setup() {\n" +
                            "    const count = ref(0)\n" +
                            "    const double = computed(() => count.value * 2)\n\n" +
                            "    const increment = () => {\n" +
                            "      count.value++\n" +
                            "    }\n\n" +
                            "    onMounted(() => {\n" +
                            "      console.log('Component mounted')\n" +
                            "    })\n\n" +
                            "    return {\n" +
                            "      count,\n" +
                            "      double,\n" +
                            "      increment\n" +
                            "    }\n" +
                            "  }\n" +
                            "}\n" +
                            "```\n\n" +
                            "## 组合式函数\n\n" +
                            "将相关逻辑抽离成可复用的函数：\n\n" +
                            "```javascript\n" +
                            "// useCounter.js\n" +
                            "import { ref } from 'vue'\n\n" +
                            "export function useCounter() {\n" +
                            "  const count = ref(0)\n\n" +
                            "  const increment = () => count.value++\n" +
                            "  const decrement = () => count.value--\n" +
                            "  const reset = () => count.value = 0\n\n" +
                            "  return {\n" +
                            "    count,\n" +
                            "    increment,\n" +
                            "    decrement,\n" +
                            "    reset\n" +
                            "  }\n" +
                            "}\n" +
                            "```\n\n" +
                            "## 最佳实践\n\n" +
                            "1. **保持组合函数小而专注**\n" +
                            "2. **使用清晰的命名**\n" +
                            "3. **充分利用响应式系统**\n" +
                            "4. **考虑类型安全**\n\n" +
                            "## 总结\n\n" +
                            "Composition API让Vue组件的逻辑组织更加灵活，掌握这些最佳实践将帮助你写出更好的Vue代码。",
                            1
                    );

                    createSampleArticle(
                            admin.getId(),
                            techCategory.getId(),
                            Arrays.asList(1L, 6L),
                            "MyBatis-Plus 使用详解",
                            "全面介绍MyBatis-Plus的核心功能和使用方法，让数据库操作变得更加简单高效。",
                            "# MyBatis-Plus 使用详解\n\n" +
                            "## 简介\n\n" +
                            "MyBatis-Plus（简称MP）是一个MyBatis的增强工具，在MyBatis的基础上只做增强不做改变。\n\n" +
                            "## 核心特性\n\n" +
                            "### 1. 无侵入\n\n" +
                            "只做增强不做改变，引入它不会对现有工程产生影响。\n\n" +
                            "### 2. 强大的CRUD操作\n\n" +
                            "内置通用Mapper、通用Service，通过少量配置即可实现单表大部分CRUD操作。\n\n" +
                            "### 3. 支持Lambda表达式\n\n" +
                            "通过Lambda表达式方便编写各类查询条件。\n\n" +
                            "## 快速开始\n\n" +
                            "### 1. 添加依赖\n\n" +
                            "```xml\n" +
                            "<dependency>\n" +
                            "    <groupId>com.baomidou</groupId>\n" +
                            "    <artifactId>mybatis-plus-spring-boot3-starter</artifactId>\n" +
                            "    <version>3.5.5</version>\n" +
                            "</dependency>\n" +
                            "```\n\n" +
                            "### 2. 配置\n\n" +
                            "```java\n" +
                            "@Configuration\n" +
                            "@MapperScan(\"com.example.mapper\")\n" +
                            "public class MyBatisPlusConfig {\n" +
                            "    @Bean\n" +
                            "    public MybatisPlusInterceptor mybatisPlusInterceptor() {\n" +
                            "        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();\n" +
                            "        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));\n" +
                            "        return interceptor;\n" +
                            "    }\n" +
                            "}\n" +
                            "```\n\n" +
                            "### 3. 实体类\n\n" +
                            "```java\n" +
                            "@Data\n" +
                            "@TableName(\"user\")\n" +
                            "public class User {\n" +
                            "    @TableId(type = IdType.AUTO)\n" +
                            "    private Long id;\n" +
                            "    \n" +
                            "    private String name;\n" +
                            "    private Integer age;\n" +
                            "    private String email;\n" +
                            "}\n" +
                            "```\n\n" +
                            "## 常用API\n\n" +
                            "### 查询\n\n" +
                            "```java\n" +
                            "// 根据ID查询\n" +
                            "User user = userMapper.selectById(1);\n\n" +
                            "// 条件查询\n" +
                            "List<User> users = userMapper.selectList(\n" +
                            "    Wrappers.<User>lambdaQuery()\n" +
                            "        .like(User::getName, \"张\")\n" +
                            "        .gt(User::getAge, 18)\n" +
                            "        .orderByAsc(User::getAge)\n" +
                            ");\n" +
                            "```\n\n" +
                            "### 分页查询\n\n" +
                            "```java\n" +
                            "Page<User> page = new Page<>(1, 10);\n" +
                            "Page<User> result = userMapper.selectPage(page, \n" +
                            "    Wrappers.<User>lambdaQuery()\n" +
                            "        .eq(User::getAge, 20)\n" +
                            ");\n" +
                            "```\n\n" +
                            "## 总结\n\n" +
                            "MyBatis-Plus大大简化了数据库操作，让开发者能够更专注于业务逻辑的实现。",
                            1
                    );
                }
                log.info("示例文章已创建");
            }
        } catch (Exception e) {
            log.error("创建示例文章失败: {}", e.getMessage(), e);
        }
    }

    private void createSampleArticle(Long userId, Long categoryId, List<Long> tagIds,
                                      String title, String summary, String content, Integer status) {
        try {
            Article article = new Article();
            article.setTitle(title);
            article.setSummary(summary);
            article.setContent(content);
            article.setCategoryId(categoryId);
            article.setUserId(userId);
            article.setStatus(status);
            article.setIsTop(0);
            article.setViewCount((int) (Math.random() * 1000));
            article.setCommentCount((int) (Math.random() * 50));
            article.setLikeCount((int) (Math.random() * 100));
            article.setCreatedAt(LocalDateTime.now().minusDays((long) (Math.random() * 30)));
            article.setUpdatedAt(LocalDateTime.now());
            article.setDeleted(0);

            articleMapper.insert(article);

            if (tagIds != null && !tagIds.isEmpty()) {
                tagService.saveArticleTags(article.getId(), tagIds);
            }
        } catch (Exception e) {
            log.error("创建文章失败: {}", e.getMessage(), e);
        }
    }
}
