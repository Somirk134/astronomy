# 部署说明

## 前端结构决策

当前保持一个 Vue 工程，不拆成两个独立工程：

```text
frontend/src/views/portal  前台官网页面
frontend/src/views/admin   后台管理页面
```

部署结果仍然是一个 `frontend/dist`，访问入口分开：

```text
/              前台官网
/admin         后台管理
/admin/login   后台登录
```

这样部署更简单，也不会出现前台和后台静态资源路径互相打架的问题。

## 本地启动

后端：

```powershell
cd backend
mvn spring-boot:run
```

前端：

```powershell
cd frontend
npm run dev
```

启动后终端会额外输出：

```text
Tianwen Astronomy Club
Portal: http://localhost:5173/
Admin:  http://localhost:5173/admin
Login:  http://localhost:5173/admin/login
```

如果 `5173` 被占用，Vite 会自动换到下一个端口，额外输出会显示实际端口。

## 生产构建

```powershell
cd frontend
npm run build
```

构建产物：

```text
frontend/dist
```

## Nginx 示例

```nginx
server {
    listen 80;
    server_name example.com;

    root /opt/tianwen/frontend/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }

    location /uploads/ {
        proxy_pass http://127.0.0.1:8080/uploads/;
        proxy_set_header Host $host;
    }
}
```

## 数据初始化

首次部署导入表结构：

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -proot < docs/sql/schema.sql
```

需要演示数据时再导入：

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -proot < docs/sql/seed_demo.sql
```

