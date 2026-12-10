# my-code-helper

一个基于 **Spring Boot 4.2.0 + LangChain4j** 的编程学习与面试问答助手。项目通过通义千问（DashScope）提供对话与流式回答能力，结合聊天记忆、RAG 知识库、输入守卫、可观测性监听与 SSE 流式输出，并附带一个可直接使用的静态前端页面。

## 功能特性

- **AI Service 对话**：使用 `dev.langchain4j.service.AiServices` 构建声明式 AI 服务，系统提示词来自 `src/main/resources/system-prompt.txt`。
- **同步与流式调用**：配置 `QwenChatModel` 与 `QwenStreamingChatModel`，支持普通问答和 SSE 流式输出。
- **会话记忆**：按 `memoryId` 隔离会话，每个会话使用 `MessageWindowChatMemory`，最多保留 10 条消息。
- **RAG 知识库检索**：启动时加载 `src/main/resources/docs` 下的文档，切分后写入向量库；查询时通过 `EmbeddingStoreContentRetriever` 检索最多 5 条、相似度不低于 0.75 的片段。
- **输入 Guardrail**：`SafeInputGuardrail` 在调用模型前检查简单敏感词。
- **可观测性**：`ChatModelListener` 记录模型请求、响应和错误信息，并显式注入到同步/流式 Qwen 模型中。
- **工具调用（代码保留，默认未启用）**：`InterviewQuestionTool` 可从面试鸭检索面试题；当前在 `AiCodeHelperServiceFactory` 中相关注册代码被注释。
- **MCP（代码保留，默认未启用）**：`McpConfig` 使用 `StreamableHttpMcpTransport` 对接智谱 MCP 搜索服务；当前 `@Configuration` 被注释，未作为 Bean 加载。
- **静态前端页面**：`src/main/resources/static` 下提供零构建前端，支持新建对话、消息展示、自动滚动、多行输入、Enter 发送、流式渲染、加载状态与错误处理。
- **Vue + Vite 前端脚手架**：`aicodehelper/` 目录下保留了一个独立的 Vue 3 + TypeScript + Vite 项目模板，当前未与后端页面集成。

## 技术栈

| 类别 | 技术 |
| --- | --- |
| 后端 | Spring Boot 4.2.0、Spring MVC |
| 语言 | Java 21 |
| AI 框架 | LangChain4j 1.24.1（BOM）、langchain4j-community-dashscope 1.24.1-beta34 |
| 模型 | DashScope Qwen（同步 / 流式）、OpenAI 兼容 Embedding 模型 |
| 响应式 | Project Reactor、`Flux<ServerSentEvent<String>>` |
| 前端（内置） | 原生 HTML、CSS、JavaScript |
| 前端（脚手架） | Vue 3、TypeScript、Vite |
| 构建 | Maven Wrapper、npm |

## 目录结构

```text
.
├── aicodehelper/                         # Vue 3 + Vite 前端脚手架（模板）
├── src/main/java/com/zeng/mycodehelper
│   ├── controller/AiController.java      # /ai/chat SSE 接口
│   ├── embedding/                        # Embedding 模型配置
│   ├── factory/                          # AI Service 装配（模型、记忆、RAG、Guardrail）
│   ├── guardrail/                        # 输入守卫
│   ├── listener/                         # ChatModelListener 日志监听
│   ├── mcp/                              # MCP 配置示例（默认关闭）
│   ├── model/                            # Qwen 同步/流式模型配置
│   ├── rag/                              # 文档加载、切分、向量化与检索
│   ├── service/                          # AI Service 接口与普通 Chat 服务
│   └── tools/                            # 面试题搜索工具（默认未注册）
├── src/main/resources
│   ├── docs/                             # RAG 知识库文档
│   ├── static/                           # 内置静态前端页面
│   ├── application.yaml                  # 默认激活 local profile
│   ├── application-dev.yaml              # dev profile 配置模板（使用环境变量）
│   └── system-prompt.txt                 # 系统提示词
└── pom.xml
```

## 环境要求

- JDK 21
- Maven（可使用项目自带 `./mvnw` / `.\mvnw.cmd`）
- Node.js `^22.18.0` 或 `>=24.12.0`（仅运行 `aicodehelper/` 脚手架时需要）

## 配置说明

仓库**不会提交** `application-local.yaml`，因为其中通常包含 API Key。使用前请选择以下任一方式配置。

### 方式一：使用 dev profile（推荐）

`application-dev.yaml` 使用环境变量占位符，需要在启动前设置：

| 环境变量 | 用途 |
| --- | --- |
| `DASHSCOPE_API_KEY` | DashScope / 通义千问 API Key |
| `AICODE_API_KEY` | OpenAI 兼容 Embedding 服务 API Key |
| `BIGMODEL_API_KEY` | 智谱 MCP 服务 API Key（MCP 启用时才需要） |

PowerShell 示例：

```powershell
$env:DASHSCOPE_API_KEY="你的 DashScope API Key"
$env:AICODE_API_KEY="你的 Embedding API Key"
$env:BIGMODEL_API_KEY="你的智谱 API Key"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

`dev` profile 端口为 `8090`。

### 方式二：创建本地配置

在项目根目录创建 `src/main/resources/application-local.yaml`（该文件已被 `.gitignore` 忽略），示例：

```yaml
server:
  port: 8090

langchain4j:
  community:
    dashscope:
      chat-model:
        api-key: ${DASHSCOPE_API_KEY}
        model-name: qwen4-max

aicode:
  model:
    embedding:
      api-key: ${AICODE_API_KEY}
      base-url: https://api.siliconflow.cn/v1
      model-name: BAAI/bge-m3
      dimensions: 1024
      timeout-seconds: 30
```

`model-name` 请按你账号实际可用的 DashScope 模型调整。

## 启动与访问

启动后端：

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

如果使用 `dev` profile，则访问：

```text
http://localhost:8090/
```

内置静态前端会直接展示在根路径。

## API 接口

### 流式问答

```http
GET /ai/chat?memoryId={会话ID}&message={问题}
```

响应类型为 `text/event-stream`，每个 SSE 事件的 `data` 字段是一段模型回答文本。

示例：

```bash
curl -N "http://localhost:8090/ai/chat?memoryId=1&message=你好"
```

前端使用 `fetch + ReadableStream` 解析 SSE，并在页面上逐字渲染回答。

## 前端说明

### 内置静态前端

路径：`src/main/resources/static/`

- `index.html`：页面结构
- `styles.css`：响应式布局、消息气泡、深色模式
- `app.js`：SSE 流式请求、会话管理、自动滚动与错误处理

页面功能：

- 右上角“新建对话”：清空消息并生成新的 `memoryId`
- 对话区：按时间顺序展示用户与模型消息
- 底部输入区：多行输入，Enter 发送，Shift + Enter 换行
- 加载状态与错误提示

### Vue 脚手架

路径：`aicodehelper/`

```bash
cd aicodehelper
npm install
npm run dev
```

该目录当前是 Vite 默认模板，尚未与 `/ai/chat` 接口集成。

## 安全提示

- 不要把真实 API Key 提交到仓库。
- `application-local.yaml` 已被 `.gitignore` 忽略，请仅在本地保存密钥。
- 建议使用环境变量注入密钥，并在泄露后立即在服务商控制台轮换。
- `ChatModelListener` 会打印完整请求和响应，生产环境应注意脱敏与日志级别控制。

## 当前限制

- Tool Calling 与 MCP 的代码已保留，但默认未启用。
- RAG 文档在应用启动时从相对路径 `src/main/resources/docs` 加载，建议从项目根目录启动。
- 输入 Guardrail 目前只做简单英文敏感词检查，可根据业务扩展。
- 静态前端使用内存中的 `memoryId` 与 `sessionStorage` 保存会话标识，不提供服务端会话列表管理。
