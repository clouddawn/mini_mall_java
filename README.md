# Mini Mall（Java 版）

使用 Vue 3 + Spring Boot + MySQL 对 `mini_mall`（Next.js + Prisma + SQLite）的全功能复刻。

## 项目结构

```text
mini_mall_java/
├── backend/        # Spring Boot 3.5 + MyBatis-Plus + MySQL 后端
├── frontend/       # Vue 3 + Vite + Pinia + Vue Router + Tailwind + Element Plus 前端
├── scripts/        # 数据库初始化脚本
└── README.md
```

## 环境要求

- JDK 21+（本机使用 IntelliJ 自带 JBR 25）
- Maven 3.9+（已配置 Maven Wrapper，直接使用 `backend/mvnw.cmd` 即可）
- Node.js 20+ 与 npm
- MySQL 8+（本机为 MySQL 9.7，端口 3306）

## 快速启动

1. 初始化数据库（需要 MySQL root 密码，会创建 `mini_mall`、`mini_mall_test` 两个库与专用账号）：

   ```powershell
   powershell -ExecutionPolicy Bypass -File scripts/init-db.ps1 -RootPassword "你的root密码"
   ```

2. 启动后端（默认 8080 端口，首次构建需联网下载依赖）：

   ```powershell
   $env:JAVA_HOME = "D:\software\IntelliJ IDEA 2026.2.0.1\jbr"
   & backend\mvnw.cmd -f backend/pom.xml spring-boot:run
   ```

3. 启动前端（默认 5173 端口，开发服务器会把 `/api` 代理到 8080）：

   ```powershell
   cd frontend
   npm install
   npm run dev
   ```

4. 打开 http://localhost:5173 即可使用。

## 种子账号

| 账号 | 密码 | 角色 |
| --- | --- | --- |
| admin@minimall.dev | admin123 | 管理员 |
| user@minimall.dev | user123 | 演示用户（含示例订单与购物车，心悦 1 会员） |

## 功能清单

- 注册/登录（邮箱或昵称）、退出、修改昵称，JWT httpOnly Cookie 认证
- 商城首页、商品列表（搜索/分类筛选/分页）、商品详情与同类推荐
- 购物车（增删改、库存上限）、结算下单、订单列表/详情、模拟支付/取消
- 心悦会员体系（3 个等级、下单折扣、累计消费、升级/降级）
- 管理后台：仪表盘、商品/分类/用户 CRUD、订单状态管理（自动同步库存与累计金额）
- 种子数据：4 个分类、16 件商品、管理员与演示用户

## 图片上传说明

- 商品管理支持上传本地图片（jpg/jpeg/png/webp/gif，最大 5 MB），文件保存到 `backend/uploads/`，通过 `/uploads/**` 访问。
- 开发环境 Vite 已把 `/uploads` 代理到后端 8080；生产部署时需将 `/uploads` 反向代理到 Spring Boot 服务。
- `backend/uploads/` 已在 `.gitignore` 中忽略，不会提交到仓库。

## 常用命令

```powershell
# 后端测试（需先运行 init-db.ps1，使用 mini_mall_test 库）
& backend\mvnw.cmd -f backend/pom.xml test

# 前端构建
cd frontend
npm run build
```
