-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    nickname VARCHAR(50),
    avatar VARCHAR(255),
    role VARCHAR(20) DEFAULT 'user',
    status INTEGER DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 分类表
CREATE TABLE IF NOT EXISTS category (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    sort INTEGER DEFAULT 0,
    status INTEGER DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 标签表
CREATE TABLE IF NOT EXISTS tag (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    color VARCHAR(20) DEFAULT '#409EFF',
    status INTEGER DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 文章表
CREATE TABLE IF NOT EXISTS article (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title VARCHAR(200) NOT NULL,
    summary VARCHAR(500),
    content TEXT,
    content_html TEXT,
    cover_image VARCHAR(255),
    category_id INTEGER,
    user_id INTEGER NOT NULL,
    status INTEGER DEFAULT 0,
    is_top INTEGER DEFAULT 0,
    view_count INTEGER DEFAULT 0,
    comment_count INTEGER DEFAULT 0,
    like_count INTEGER DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (category_id) REFERENCES category(id),
    FOREIGN KEY (user_id) REFERENCES user(id)
);

-- 文章标签关联表
CREATE TABLE IF NOT EXISTS article_tag (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    article_id INTEGER NOT NULL,
    tag_id INTEGER NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (article_id) REFERENCES article(id),
    FOREIGN KEY (tag_id) REFERENCES tag(id),
    UNIQUE(article_id, tag_id)
);

-- 评论表（支持树形结构）
CREATE TABLE IF NOT EXISTS comment (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    content TEXT NOT NULL,
    article_id INTEGER NOT NULL,
    user_id INTEGER NOT NULL,
    parent_id INTEGER DEFAULT 0,
    reply_user_id INTEGER,
    status INTEGER DEFAULT 1,
    like_count INTEGER DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (article_id) REFERENCES article(id),
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (reply_user_id) REFERENCES user(id)
);

-- 阅读量去重记录表（基于IP+文章+日期）
CREATE TABLE IF NOT EXISTS view_record (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    article_id INTEGER NOT NULL,
    ip VARCHAR(50) NOT NULL,
    view_date DATE NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (article_id) REFERENCES article(id),
    UNIQUE(article_id, ip, view_date)
);

-- 文章点赞去重表（基于用户+文章）
CREATE TABLE IF NOT EXISTS article_like (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    article_id INTEGER NOT NULL,
    user_id INTEGER NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0,
    FOREIGN KEY (article_id) REFERENCES article(id),
    FOREIGN KEY (user_id) REFERENCES user(id),
    UNIQUE(article_id, user_id)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_article_category ON article(category_id);
CREATE INDEX IF NOT EXISTS idx_article_user ON article(user_id);
CREATE INDEX IF NOT EXISTS idx_article_status ON article(status);
CREATE INDEX IF NOT EXISTS idx_article_created_at ON article(created_at);
CREATE INDEX IF NOT EXISTS idx_comment_article ON comment(article_id);
CREATE INDEX IF NOT EXISTS idx_comment_parent ON comment(parent_id);
CREATE INDEX IF NOT EXISTS idx_article_tag_article ON article_tag(article_id);
CREATE INDEX IF NOT EXISTS idx_article_tag_tag ON article_tag(tag_id);
CREATE INDEX IF NOT EXISTS idx_view_record ON view_record(article_id, ip, view_date);
CREATE INDEX IF NOT EXISTS idx_article_like_article ON article_like(article_id);
CREATE INDEX IF NOT EXISTS idx_article_like_user ON article_like(user_id);
CREATE INDEX IF NOT EXISTS idx_article_like_unique ON article_like(article_id, user_id);

-- 默认管理员用户将通过DatabaseInitializer自动创建（密码：admin123）

-- 插入默认分类
INSERT OR IGNORE INTO category (name, description, sort) VALUES 
('技术', '技术相关文章', 1),
('生活', '生活随笔', 2),
('随笔', '日常随笔', 3);

-- 插入默认标签
INSERT OR IGNORE INTO tag (name, color) VALUES 
('Java', '#409EFF'),
('Spring Boot', '#67C23A'),
('Vue', '#E6A23C'),
('JavaScript', '#F56C6C'),
('Python', '#909399');

-- FTS5全文索引虚拟表
CREATE VIRTUAL TABLE IF NOT EXISTS article_fts USING fts5(
    id UNINDEXED,
    title,
    summary,
    content,
    tokenize='unicode'
);

-- 站点配置表
CREATE TABLE IF NOT EXISTS site_config (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 默认站点配置
INSERT OR IGNORE INTO site_config (config_key, config_value) VALUES 
('siteName', 'CMS博客系统'),
('siteDescription', '一个简洁、现代的博客系统'),
('siteLogo', ''),
('icp', ''),
('copyright', '© 2024 CMS博客系统 - All Rights Reserved'),
('pageSize', '10'),
('enableComment', 'true'),
('enableRegister', 'true'),
('enableCommentAudit', 'false'),
('tokenExpire', '24'),
('loginFailLimit', '5');

-- 触发器：文章插入时自动同步到FTS5
CREATE TRIGGER IF NOT EXISTS article_fts_insert AFTER INSERT ON article
BEGIN
    INSERT INTO article_fts (id, title, summary, content) 
    VALUES (new.id, new.title, new.summary, new.content);
END;

-- 触发器：文章更新时自动同步到FTS5
CREATE TRIGGER IF NOT EXISTS article_fts_update AFTER UPDATE ON article
BEGIN
    UPDATE article_fts 
    SET title = new.title, summary = new.summary, content = new.content
    WHERE id = old.id;
END;

-- 触发器：文章删除时自动同步到FTS5
CREATE TRIGGER IF NOT EXISTS article_fts_delete AFTER DELETE ON article
BEGIN
    DELETE FROM article_fts WHERE id = old.id;
END;
