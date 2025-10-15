# 财经分析门户系统 (Finance Analysis Portal)

<div align="center">

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-brightgreen.svg)
![Vue.js](https://img.shields.io/badge/Vue.js-3.4.37-4FC08D.svg)
![Java](https://img.shields.io/badge/Java-17-orange.svg)
![TypeScript](https://img.shields.io/badge/TypeScript-5.5.4-blue.svg)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

一个基于 Spring Boot + Vue 3 的智能财经分析平台，集成 AI 大模型提供股票分析、新闻分析、决策支持和模拟交易功能。

</div>

---

## 📋 目录

- [系统概述](#系统概述)
- [核心功能](#核心功能)
- [技术架构](#技术架构)
- [系统要求](#系统要求)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [API 文档](#api-文档)
- [部署指南](#部署指南)
- [注意事项](#注意事项)
- [故障排查](#故障排查)
- [开发指南](#开发指南)

---

## 🎯 系统概述

**财经分析门户**是一个企业级全栈 Web 应用，旨在为投资者和分析师提供智能化的财经数据分析工具。系统集成了 Alpha Vantage 股票数据 API、NewsAPI 新闻数据源，并利用 DeepSeek 大语言模型提供深度 AI 分析能力。

### 主要特点

- 🤖 **AI 驱动分析**：集成 DeepSeek 大模型，提供智能化财经分析
- 📊 **多维度股票分析**：结构化分析、综合分析、K 线图可视化、历史记录查询
- 📰 **新闻智能分析**：自动抓取和分析财经新闻，提取关键信息
- 🎯 **决策支持系统**：多场景决策模型（技术分析、基本面、风险评估等）
- 💼 **模拟交易**：完整的纸上交易系统，支持买入/卖出、持仓管理、PnL 计算
- 🔐 **用户认证**：基于 BCrypt 的安全认证系统
- 🎨 **现代化 UI**：基于 Element Plus 的响应式设计，优雅的渐变动画

---

## ✨ 核心功能

### 1. 股票分析模块 (`/stocks`)

#### 1.1 结构化分析 (`/stocks/structured`)
- 输入股票代码，获取 AI 生成的结构化分析报告
- 分析维度：公司基本面、财务状况、市场表现、行业地位、风险因素
- 支持多个交易所股票（NYSE、NASDAQ、港股等）

#### 1.2 综合分析 (`/stocks/comprehensive`)
- 全方位深度分析，包括技术面、基本面、市场情绪
- 提供投资建议和风险评级
- 生成详细的分析报告（Markdown 格式）

#### 1.3 K 线图可视化 (`/stocks/kline`)
- 支持多种时间间隔：1分钟、5分钟、15分钟、30分钟、60分钟、日线、周线、月线
- 基于 ECharts 的交互式图表
- 集成 Alpha Vantage 实时数据

#### 1.4 历史记录 (`/stocks/history`)
- 查看所有股票分析历史
- 支持时间过滤和搜索
- 快速查看历史分析报告

### 2. 新闻分析模块 (`/news`)

- **关键词搜索**：输入关键词（如公司名、行业术语）获取相关新闻
- **AI 新闻分析**：自动分析新闻内容，提取关键信息和市场影响
- **多源数据**：集成 NewsAPI，支持全球财经新闻
- **降级策略**：网络故障时自动切换到 Mock 模式，保证系统可用性

### 3. 决策支持系统 (`/decision-support`)

#### 支持的决策场景：
- 📈 **TECHNICAL_ANALYSIS**：技术分析决策
- 📊 **FUNDAMENTAL_ANALYSIS**：基本面分析决策
- ⚠️ **RISK_ASSESSMENT**：风险评估决策
- 📅 **EARNINGS_PREVIEW**：财报预览决策
- 🔄 **MERGER_ANALYSIS**：并购分析决策
- 🌍 **MARKET_ENTRY**：市场进入决策
- 💰 **DIVIDEND_POLICY**：分红政策决策

每个场景提供：
- 场景描述和关键指标
- AI 辅助决策建议
- 风险评估和应对策略

### 4. 模拟交易系统 (`/paper-trading`)

- **账户管理**：初始资金 100,000 美元，实时追踪余额
- **下单功能**：支持买入/卖出操作，实时价格查询
- **持仓管理**：查看当前持仓、未实现盈亏、持仓成本
- **交易历史**：完整的交易记录和已实现盈亏
- **风控系统**：余额不足、卖空检查等

### 5. 用户认证系统

- 用户注册和登录
- BCrypt 密码加密存储
- Token-based 认证机制
- 用户数据隔离

---

## 🏗️ 技术架构

### 后端技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| **Spring Boot** | 3.5.6 | 核心框架 |
| **Java** | 17 | 编程语言 |
| **MyBatis** | 3.0.3 | ORM 框架 |
| **MySQL** | 8.x | 主数据库 |
| **H2 Database** | - | 测试数据库 |
| **Spring Security Crypto** | - | 密码加密 |
| **Maven** | 3.x | 构建工具 |

### 前端技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| **Vue.js** | 3.4.37 | 前端框架 |
| **TypeScript** | 5.5.4 | 类型安全 |
| **Element Plus** | 2.7.8 | UI 组件库 |
| **Vue Router** | 4.3.2 | 路由管理 |
| **Axios** | 1.7.2 | HTTP 客户端 |
| **ECharts** | 6.0.0 | 数据可视化 |
| **Vite** | 5.4.0 | 构建工具 |

### 外部服务集成

- **Alpha Vantage API**：股票市场数据
- **NewsAPI**：全球新闻数据源
- **DeepSeek LLM**：AI 大语言模型分析

### 系统架构图

```
┌─────────────────────────────────────────────────────────┐
│                      用户浏览器                          │
│              (Vue 3 + TypeScript + Element Plus)        │
└─────────────────────┬───────────────────────────────────┘
                      │ HTTP/HTTPS
                      │
┌─────────────────────▼───────────────────────────────────┐
│                Spring Boot 后端 (Port 8080)             │
├─────────────────────────────────────────────────────────┤
│  Controllers Layer                                      │
│  ├─ AuthController                                      │
│  ├─ StockAnalysisController                            │
│  ├─ NewsAnalysisController                             │
│  ├─ DecisionSupportController                          │
│  └─ PaperTradingController                             │
├─────────────────────────────────────────────────────────┤
│  Service Layer                                          │
│  ├─ StockAnalysisService                               │
│  ├─ NewsAnalysisService                                │
│  ├─ DeepSeekLLMService                                 │
│  └─ PaperTradingService                                │
├─────────────────────────────────────────────────────────┤
│  Data Access Layer (MyBatis)                           │
│  └─ Mappers (XML/Annotation)                           │
└─────────────────────┬───────────────────────────────────┘
                      │
        ┌─────────────┼─────────────┐
        │             │             │
┌───────▼──────┐ ┌───▼────────┐ ┌─▼──────────┐
│   MySQL DB   │ │ Alpha      │ │ NewsAPI    │
│  (Production)│ │ Vantage    │ │            │
└──────────────┘ └────────────┘ └────────────┘
                      │
                ┌─────▼──────┐
                │ DeepSeek   │
                │ LLM API    │
                └────────────┘
```

---

## 💻 系统要求

### 开发环境

- **Java**: JDK 17 或更高版本
- **Node.js**: v18.19.1 或更高版本
- **Maven**: 3.6+ 
- **MySQL**: 8.0+
- **IDE**: IntelliJ IDEA / VS Code (推荐)

### 运行环境

- **服务器**: Linux / Windows / macOS
- **内存**: 最低 2GB RAM（推荐 4GB+）
- **存储**: 最低 1GB 可用空间
- **网络**: 需要访问外部 API（Alpha Vantage、NewsAPI、DeepSeek）

---

## 🚀 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/KevinGamma/finance_analyse.git
cd finance_analyse
```

### 2. 配置数据库

创建 MySQL 数据库（自动创建表结构）：

```sql
CREATE DATABASE finance_analyse CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 配置环境变量

编辑 `src/main/resources/application.properties`：

```properties
# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/finance_analyse?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&useSSL=false
spring.datasource.username=your_username
spring.datasource.password=your_password

# Alpha Vantage API Key (申请地址: https://www.alphavantage.co/support/#api-key)
stock.analysis.alpha-vantage-api-key=YOUR_API_KEY

# NewsAPI Key (申请地址: https://newsapi.org/register)
newsapi.api-key=YOUR_API_KEY

# DeepSeek API Key (申请地址: https://platform.deepseek.com/)
deepseek.api-key=YOUR_API_KEY
```

### 4. 启动后端

```bash
# 仅编译后端
mvn clean install

# 启动 Spring Boot 应用
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动。

### 5. 启动前端（开发模式）

```bash
cd frontend
npm install
npm run dev
```

前端开发服务器将在 `http://localhost:5173` 启动。

### 6. 访问系统

打开浏览器访问：`http://localhost:5173`

默认测试账号（需先注册）：
- 用户名：`test_user`
- 密码：`password123`

---

## ⚙️ 配置说明

### application.properties 详细配置

```properties
# ========== 服务器配置 ==========
server.port=8080
spring.application.name=finance_analysis

# ========== 数据库配置 ==========
spring.datasource.url=jdbc:mysql://localhost:3306/finance_analyse?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&useSSL=false
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:password}

# 自动执行 SQL 脚本
spring.sql.init.mode=always
spring.sql.init.schema-locations=classpath:schema-mysql.sql

# ========== MyBatis 配置 ==========
mybatis.mapper-locations=classpath:mapper/*.xml
mybatis.type-aliases-package=com.finance_analysis.model
mybatis.configuration.map-underscore-to-camel-case=true

# ========== 股票分析配置 ==========
stock.analysis.alpha-vantage-url=${ALPHAVANTAGE_URL:https://www.alphavantage.co/query}
stock.analysis.alpha-vantage-api-key=${ALPHAVANTAGE_API_KEY:YOUR_KEY}
stock.analysis.intraday-output-size=${ALPHAVANTAGE_OUTPUT_SIZE:compact}

# ========== 新闻分析配置 ==========
newsapi.url=${NEWSAPI_URL:https://newsapi.org/v2/everything}
newsapi.api-key=${NEWSAPI_KEY:YOUR_KEY}
newsapi.sort-by=${NEWSAPI_SORT_BY:popularity}
newsapi.page-size=${NEWSAPI_PAGE_SIZE:20}
newsapi.timeout-seconds=${NEWSAPI_TIMEOUT:30}
# Mock 模式（当 NewsAPI 不可用时启用）
newsapi.mock-mode=${NEWSAPI_MOCK_MODE:false}

# ========== DeepSeek LLM 配置 ==========
deepseek.api-url=${DEEPSEEK_API_URL:https://api.deepseek.com/chat/completions}
deepseek.api-key=${DEEPSEEK_API_KEY:YOUR_KEY}
deepseek.model=${DEEPSEEK_MODEL:deepseek-chat}
deepseek.timeout-seconds=${DEEPSEEK_TIMEOUT_SECONDS:120}

# ========== 编码配置 ==========
server.servlet.encoding.charset=UTF-8
server.servlet.encoding.enabled=true
server.servlet.encoding.force=true
```

### 环境变量配置（推荐用于生产环境）

```bash
# 数据库
export DB_USERNAME=your_username
export DB_PASSWORD=your_password

# API Keys
export ALPHAVANTAGE_API_KEY=your_alpha_vantage_key
export NEWSAPI_KEY=your_newsapi_key
export DEEPSEEK_API_KEY=your_deepseek_key

# 可选配置
export NEWSAPI_MOCK_MODE=false
export DEEPSEEK_TIMEOUT_SECONDS=120
```

---

## 📚 API 文档

### 认证相关

#### 用户注册
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "user123",
  "password": "password123"
}
```

#### 用户登录
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "user123",
  "password": "password123"
}
```

### 股票分析相关

#### 获取结构化分析
```http
POST /api/stocks/structured-analysis
Content-Type: application/json

{
  "stockCode": "AAPL"
}
```

#### 获取综合分析
```http
POST /api/stocks/comprehensive-analysis
Content-Type: application/json

{
  "stockCode": "TSLA"
}
```

#### 获取 K 线数据
```http
POST /api/stocks/kline
Content-Type: application/json

{
  "symbol": "AAPL",
  "interval": "1min"
}
```

#### 股票代码搜索
```http
GET /api/stocks/search?keywords=Apple
```

### 新闻分析相关

#### 获取新闻分析
```http
POST /api/news/analysis
Content-Type: application/json

{
  "keyword": "Tesla"
}
```

### 决策支持相关

#### 获取决策支持
```http
POST /api/decision-support/evaluate
Content-Type: application/json

{
  "companyCode": "AAPL",
  "decisionMode": "QUICK",
  "scenarioKey": "TECHNICAL_ANALYSIS"
}
```

#### 获取可用场景
```http
GET /api/decision-support/scenarios
```

### 模拟交易相关

#### 获取账户信息
```http
GET /api/paper-trade/account?userId=1
```

#### 下单（买入/卖出）
```http
POST /api/paper-trade/order
Content-Type: application/json

{
  "userId": 1,
  "symbol": "AAPL",
  "quantity": 10,
  "side": "BUY",
  "orderType": "MARKET"
}
```

#### 获取持仓
```http
GET /api/paper-trade/positions?userId=1
```

#### 获取交易历史
```http
GET /api/paper-trade/trades?userId=1
```

---

## 🏭 部署指南

### 方式 1: 传统部署（前后端分离）

#### 后端部署

1. **打包应用**
   ```bash
   mvn clean package -DskipTests
   ```

2. **运行 JAR**
   ```bash
   java -jar target/finance_analysis-0.0.1-SNAPSHOT.jar
   ```

3. **使用 systemd 托管（Linux）**
   
   创建 `/etc/systemd/system/finance-analysis.service`：
   ```ini
   [Unit]
   Description=Finance Analysis Backend
   After=syslog.target network.target

   [Service]
   User=www-data
   ExecStart=/usr/bin/java -jar /opt/finance-analysis/finance_analysis-0.0.1-SNAPSHOT.jar
   SuccessExitStatus=143
   Restart=always
   RestartSec=10

   [Install]
   WantedBy=multi-user.target
   ```

   启动服务：
   ```bash
   sudo systemctl enable finance-analysis
   sudo systemctl start finance-analysis
   ```

#### 前端部署

1. **构建生产版本**
   ```bash
   cd frontend
   npm run build
   ```

2. **部署到 Nginx**

   Nginx 配置示例 (`/etc/nginx/sites-available/finance-analysis`):
   ```nginx
   server {
       listen 80;
       server_name your-domain.com;
       root /var/www/finance-analysis/dist;
       index index.html;

       location / {
           try_files $uri $uri/ /index.html;
       }

       # 反向代理后端 API
       location /api/ {
           proxy_pass http://localhost:8080;
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
           proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
           proxy_set_header X-Forwarded-Proto $scheme;
       }
   }
   ```

   启动 Nginx：
   ```bash
   sudo ln -s /etc/nginx/sites-available/finance-analysis /etc/nginx/sites-enabled/
   sudo nginx -t
   sudo systemctl reload nginx
   ```

### 方式 2: 前后端一体化部署

使用 Maven Profile 构建包含前端的完整应用：

```bash
# 构建包含前端的 JAR
mvn clean package -Pwith-frontend

# 运行
java -jar target/finance_analysis-0.0.1-SNAPSHOT.jar
```

访问 `http://localhost:8080` 即可使用完整应用。

### 方式 3: Docker 部署（推荐）

创建 `Dockerfile`：

```dockerfile
# 多阶段构建
FROM maven:3.9-eclipse-temurin-17 AS backend-build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM node:18-alpine AS frontend-build
WORKDIR /app
COPY frontend/package*.json ./
RUN npm install
COPY frontend ./
RUN npm run build

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=backend-build /app/target/*.jar app.jar
COPY --from=frontend-build /app/dist ./static
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

构建和运行：
```bash
docker build -t finance-analysis:latest .
docker run -d -p 8080:8080 \
  -e DB_USERNAME=root \
  -e DB_PASSWORD=password \
  -e ALPHAVANTAGE_API_KEY=your_key \
  -e NEWSAPI_KEY=your_key \
  -e DEEPSEEK_API_KEY=your_key \
  --name finance-analysis \
  finance-analysis:latest
```

### Docker Compose 部署

创建 `docker-compose.yml`：

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: finance-mysql
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: finance_analyse
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql

  app:
    build: .
    container_name: finance-app
    ports:
      - "8080:8080"
    environment:
      DB_USERNAME: root
      DB_PASSWORD: rootpassword
      ALPHAVANTAGE_API_KEY: ${ALPHAVANTAGE_API_KEY}
      NEWSAPI_KEY: ${NEWSAPI_KEY}
      DEEPSEEK_API_KEY: ${DEEPSEEK_API_KEY}
    depends_on:
      - mysql

volumes:
  mysql-data:
```

启动：
```bash
docker-compose up -d
```

---

## ⚠️ 注意事项

### 1. API Key 管理

- ⚠️ **切勿将 API Key 提交到版本控制系统**
- 使用环境变量或配置文件管理 API Key
- 生产环境使用密钥管理服务（如 AWS Secrets Manager、Azure Key Vault）

### 2. API 限流

#### Alpha Vantage
- 免费版：5 API calls/分钟，500 calls/天
- 建议实现缓存机制减少 API 调用

#### NewsAPI
- 免费版：100 requests/天
- 建议启用 `newsapi.mock-mode=true` 进行本地测试

#### DeepSeek
- 根据付费计划限流
- 建议设置合理的 timeout（默认 120 秒）

### 3. 数据库配置

- 生产环境使用强密码
- 启用 SSL 连接（`useSSL=true`）
- 定期备份数据库
- 配置连接池参数：
  ```properties
  spring.datasource.hikari.maximum-pool-size=10
  spring.datasource.hikari.minimum-idle=5
  spring.datasource.hikari.connection-timeout=30000
  ```

### 4. 安全建议

- 启用 HTTPS（生产环境必须）
- 实施 CORS 策略
- 添加 Rate Limiting 防止 API 滥用
- 定期更新依赖包
- 实现 JWT Token 认证（当前版本使用简单认证）

### 5. 性能优化

- 启用 Redis 缓存热点数据
- 使用 CDN 分发前端静态资源
- 数据库查询优化和索引配置
- 启用 Gzip 压缩

### 6. Mock 模式使用场景

当遇到以下情况时，可启用 `newsapi.mock-mode=true`：

- NewsAPI 连接超时（防火墙/网络问题）
- 开发测试阶段（避免消耗 API 配额）
- API 配额用尽
- 离线开发环境

启用方法：
```properties
newsapi.mock-mode=true
```

或环境变量：
```bash
export NEWSAPI_MOCK_MODE=true
```

### 7. 跨域配置

如果前后端分离部署，需配置 CORS：

```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173", "https://your-domain.com")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowCredentials(true);
    }
}
```

---

## 🔧 故障排查

### 常见问题

#### 1. 后端启动失败

**问题**: `Cannot determine embedded database driver class for database type NONE`

**解决方案**:
- 检查 MySQL 是否运行
- 验证数据库连接配置
- 确保数据库用户有权限

#### 2. NewsAPI 连接超时

**问题**: `Failed to fetch news from NewsAPI: Connection timed out`

**解决方案**:
- 启用 Mock 模式：`newsapi.mock-mode=true`
- 检查网络/防火墙设置
- 验证 API Key 是否有效

#### 3. 前端无法连接后端

**问题**: `Network Error` 或 `CORS Error`

**解决方案**:
- 检查后端是否启动（`http://localhost:8080`）
- 验证前端 API 配置（`frontend/src/api/client.ts`）
- 检查 CORS 配置

#### 4. LLM 分析失败

**问题**: `LLM analysis failed` 或超时

**解决方案**:
- 验证 DeepSeek API Key
- 增加超时时间：`deepseek.timeout-seconds=180`
- 检查网络连接到 `api.deepseek.com`

#### 5. K 线图不显示

**问题**: 空白或加载失败

**解决方案**:
- 验证股票代码格式（如 `AAPL`）
- 检查 Alpha Vantage API 配额
- 查看浏览器控制台错误

### 日志查看

#### 后端日志
```bash
# Spring Boot 日志（默认输出到控制台）
tail -f /var/log/finance-analysis/application.log

# 启用详细日志
# 在 application.properties 添加：
logging.level.com.finance_analysis=DEBUG
```

#### 前端日志
打开浏览器开发者工具 -> Console

---

## 🛠️ 开发指南

### 项目结构

```
finance_analyse/
├── src/main/java/com/finance_analysis/
│   ├── config/                 # 配置类
│   ├── controller/             # REST 控制器
│   ├── service/                # 业务逻辑
│   ├── mapper/                 # MyBatis Mapper 接口
│   ├── model/                  # 数据模型
│   ├── dto/                    # 数据传输对象
│   ├── exception/              # 异常处理
│   └── FinanceAnalysisApplication.java
├── src/main/resources/
│   ├── application.properties  # 主配置文件
│   ├── schema-mysql.sql        # 数据库脚本
│   └── mapper/                 # MyBatis XML
├── frontend/
│   ├── src/
│   │   ├── api/                # API 客户端
│   │   ├── components/         # Vue 组件
│   │   ├── views/              # 页面视图
│   │   ├── router/             # 路由配置
│   │   ├── services/           # 前端服务
│   │   ├── types/              # TypeScript 类型
│   │   └── utils/              # 工具函数
│   ├── package.json
│   └── vite.config.ts
└── pom.xml
```

### 添加新功能

#### 后端开发流程

1. **创建数据模型** (`model/`)
2. **编写 Mapper** (`mapper/` + XML)
3. **实现 Service** (`service/`)
4. **创建 Controller** (`controller/`)
5. **编写测试** (`src/test/`)

#### 前端开发流程

1. **定义 API 接口** (`api/`)
2. **创建 Vue 视图** (`views/`)
3. **添加路由** (`router/index.ts`)
4. **实现组件** (`components/`)

### 代码规范

- Java: 遵循 Google Java Style Guide
- TypeScript: 使用 ESLint + Prettier
- Commit Message: 遵循 Conventional Commits

### 测试

#### 后端测试
```bash
mvn test
```

#### 前端测试
```bash
cd frontend
npm run test
```

### 贡献指南

1. Fork 项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

---

## 📖 相关文档

- [快速测试指南](QUICK_TEST_GUIDE.md)
- [架构设计文档](ARCHITECTURE_DIAGRAMS.md)
- [N8N 集成文档](N8N_WORKFLOW_INTEGRATION.md)
- [NewsAPI 故障排查](NEWSAPI_TIMEOUT_FIX.md)
- [进度流式传输实现](PROGRESS_STREAMING_IMPLEMENTATION_REPORT.md)

---

## 📄 许可证

本项目采用 MIT 许可证。详见 [LICENSE](LICENSE) 文件。

---

## 👥 联系方式

- **项目维护者**: KevinGamma
- **GitHub**: [https://github.com/KevinGamma/finance_analyse](https://github.com/KevinGamma/finance_analyse)
- **Issues**: [https://github.com/KevinGamma/finance_analyse/issues](https://github.com/KevinGamma/finance_analyse/issues)

---

## 🙏 致谢

感谢以下开源项目和服务：

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Vue.js](https://vuejs.org/)
- [Element Plus](https://element-plus.org/)
- [Alpha Vantage](https://www.alphavantage.co/)
- [NewsAPI](https://newsapi.org/)
- [DeepSeek](https://www.deepseek.com/)
- [ECharts](https://echarts.apache.org/)

---

<div align="center">

**⭐ 如果这个项目对你有帮助，请给一个 Star！⭐**

Made with ❤️ by KevinGamma

</div>
