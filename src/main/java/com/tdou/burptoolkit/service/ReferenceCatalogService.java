package com.tdou.burptoolkit.service;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ReferenceCatalogService
{
    public Map<String, String> catalogs()
    {
        Map<String, String> catalogs = new LinkedHashMap<>();
        catalogs.put("跨目录字典", crossDirectoryReference());
        catalogs.put("Linux 常用路径", linuxCommonPaths());
        catalogs.put("Linux 配置路径", linuxConfigPaths());
        catalogs.put("Linux 日志路径", linuxLogPaths());
        catalogs.put("数据库表名字典", databaseTableNames());
        catalogs.put("数据库字段字典", databaseColumnNames());
        return catalogs;
    }

    private String crossDirectoryReference()
    {
        StringBuilder builder = new StringBuilder();
        String current = "";
        for (int i = 0; i < 20; i++)
        {
            current += "../";
            builder.append(current).append('\n');
        }
        return builder.toString().trim();
    }

    private String linuxCommonPaths()
    {
        return String.join("\n",
                "/etc/passwd",
                "/etc/shadow",
                "/etc/hosts",
                "/etc/fstab",
                "/etc/httpd/conf/httpd.conf",
                "/etc/apache2/apache2.conf",
                "/etc/nginx/nginx.conf",
                "/etc/mysql/my.cnf",
                "/etc/php.ini",
                "/var/www/html/index.php",
                "/var/www/html/index.html",
                "/usr/local/apache/conf/httpd.conf",
                "/usr/local/nginx/conf/nginx.conf",
                "/usr/local/php/etc/php.ini",
                "/opt/xampp/etc/php.ini",
                "/var/log/apache2/access.log",
                "/var/log/apache2/error.log",
                "/var/log/nginx/access.log",
                "/var/log/nginx/error.log",
                "/var/log/mysql/error.log");
    }

    private String linuxConfigPaths()
    {
        return String.join("\n",
                "/etc/apache/conf/httpd.conf",
                "/etc/apache2/httpd.conf",
                "/etc/httpd/httpd.conf",
                "/etc/nginx/nginx.conf",
                "/etc/php.ini",
                "/etc/php/apache2/php.ini",
                "/etc/php/cgi/php.ini",
                "/etc/php-fpm.conf",
                "/etc/mysql/my.cnf",
                "/etc/my.cnf",
                "/usr/local/apache2/conf/httpd.conf",
                "/usr/local/nginx/conf/nginx.conf",
                "/usr/local/etc/php.ini",
                "/usr/local/php/lib/php.ini",
                "/opt/xampp/etc/php.ini");
    }

    private String linuxLogPaths()
    {
        return String.join("\n",
                "/var/log/access.log",
                "/var/log/error.log",
                "/var/log/apache/access.log",
                "/var/log/apache/error.log",
                "/var/log/apache2/access.log",
                "/var/log/apache2/error.log",
                "/var/log/httpd/access_log",
                "/var/log/httpd/error_log",
                "/var/log/nginx/access.log",
                "/var/log/nginx/error.log",
                "/var/log/mysql.log",
                "/var/log/mysql/error.log",
                "/var/log/mysql/mysql-slow.log",
                "/usr/local/apache/logs/access_log",
                "/usr/local/apache/logs/error_log");
    }

    private String databaseTableNames()
    {
        return String.join("\n",
                "users",
                "user",
                "accounts",
                "account",
                "admins",
                "admin",
                "roles",
                "permissions",
                "user_role",
                "sessions",
                "tokens",
                "logs",
                "config",
                "settings",
                "orders",
                "order_items",
                "products",
                "customers",
                "employees",
                "departments",
                "messages",
                "comments",
                "files",
                "attachments",
                "payments",
                "invoices",
                "audit_log",
                "api_keys",
                "oauth_clients",
                "password_resets");
    }

    private String databaseColumnNames()
    {
        return String.join("\n",
                "id",
                "user_id",
                "username",
                "name",
                "nickname",
                "email",
                "phone",
                "mobile",
                "password",
                "passwd",
                "pwd",
                "token",
                "access_token",
                "refresh_token",
                "secret",
                "secret_key",
                "api_key",
                "created_at",
                "updated_at",
                "deleted_at",
                "last_login",
                "status",
                "role",
                "address",
                "ip",
                "domain",
                "host",
                "url",
                "title",
                "content");
    }
}
