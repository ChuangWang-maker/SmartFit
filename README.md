# SmartFit：AI 驱动的简历智能诊断系统

SmartFit 是基于大语言模型构建的智能职业匹配分析工具，以"严苛面试官"视角对简历与职位描述（JD）进行语义级深度批判，输出可直接落地的改进建议。

## 技术栈

- **后端：** Java 17 · Spring Boot 3.2
- **AI 接入：** OpenAI Chat Completions 兼容接口（支持 Claude / GPT-4o / DeepSeek / Gemini）
- **文件解析：** Apache Tika（支持 PDF · DOCX · DOC · TXT · RTF · ODT · MD）
- **前端：** Bootstrap 5.3 响应式单页面应用

## 快速开始

**前置要求：** JDK 17+、Maven 3.6+

**1. 配置 API**

编辑 `src/main/resources/application.properties`，填入你的 API Key 和模型地址：

```properties
ai.api.key=你的-api-key
ai.api.url=https://api.aipaibox.com/v1/chat/completions
ai.model=claude-sonnet-4-6
```

**2. 启动服务**

```bash
mvn spring-boot:run
```

**3. 访问页面**

打开浏览器访问：[http://localhost:8080/index.html](http://localhost:8080/index.html)

## 支持的模型

所有模型均通过 OpenAI Chat Completions 兼容接口接入，只需修改 `ai.api.url` 和 `ai.model` 即可切换：

| 模型 | ai.api.url | ai.model |
|------|-----------|----------|
| Claude Sonnet（当前） | `https://api.aipaibox.com/v1/chat/completions` | `claude-sonnet-4-6` |
| GPT-4o | `https://api.openai.com/v1/chat/completions` | `gpt-4o` |
| DeepSeek Chat | `https://api.deepseek.com/v1/chat/completions` | `deepseek-chat` |
| Gemini 2.0 Flash | `https://generativelanguage.googleapis.com/v1beta/openai/chat/completions` | `gemini-2.0-flash` |

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/analyze` | 分析简历与 JD 匹配度，Body: `{"resume":"...", "jd":"..."}` |
| POST | `/api/upload-resume` | 上传简历文件解析为文本，参数: `file` |

## 分析结果字段说明

| 字段 | 说明 |
|------|------|
| `score` | 当前匹配得分（0-100） |
| `delta` | 按建议修改后预计提升分数 |
| `critique` | 面试官视角的批判性评价 |
| `missingSkills` | 与 JD 对比缺失的技能列表 |
| `improvementPatch` | 具体的简历改写建议 |
| `reasoning` | 模型推理依据 |
| `confidenceScore` | 模型置信度（0.0-1.0） |
