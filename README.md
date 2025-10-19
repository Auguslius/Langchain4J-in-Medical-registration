# 项目技术概览

本文件给出本仓库（langchain4j 医疗挂号系统）的整体架构、主要模块与使用的技术栈说明。目的是让新成员快速理解项目的关键设计、RAG（检索增强生成）工作流、知识库实现、数据库选择与数据流。

## 一、项目概览

- 项目名称：langchain4j 医疗挂号系统
- 主要用途：通过 LLM + 检索系统为用户提供医疗挂号相关的对话式助手和业务管理（预约管理、信息检索等）。
- 技术栈：
  - 后端：Java、Spring Boot
  - LLM / RAG：langchain4j（或自研 wrapper）、检索器 + 向量数据库/文档存储
  - 存储：MySQL/SQL（关系型数据，例如预约信息）、MongoDB（聊天记忆/非结构化内容）、文件系统/对象存储（静态资源）
  - 测试：JUnit

## 二、代码结构（高层）

仓库中主要目录及关键文件：

- `src/main/java/org/lyxtest/langchainforjava/`
  - `LangchainforJavaApplication.java` - Spring Boot 启动类
  - `controller/ChatController.java` - 与前端/模板的对接，处理聊天请求
  - `assistant/ChatAssistant.java` - 封装对 LLM 的调用和对话管理逻辑
  - `bean/` - DTO/表单类，例如 `ChatForm.java`, `ChatMessages.java`, `ContentRetrieverConfig.java`
  - `config/` - Spring 配置类（数据库、内存、Mongo 等）
    - `DataSourceConfig.java`
    - `MemoryChatAssistantConfig.java`
    - `MongoConfig.java`
    - `SeparateChatAssistantConfig.java`
  - `Entity/Appointment.java` - 预约实体
  - `mapper/AppointmentMapper.java` - MyBatis 或类似框架的 Mapper
  - `service/` - 业务层（`AppointmentService.java` 与实现）
  - `store/MongoChatMemoryStore.java` - 将聊天记忆持久化到 MongoDB 的实现
  - `tools/AppointmentTools.java` - 与预约相关的工具方法
  - `listener/AiServiceRegisteredEventListener.java` - AI 服务注册或事件监听

- `src/main/resources/`
  - `application.yml` - Spring 配置
  - `prompt.txt` - 对话/提示模板
  - `templates/chat.html` - 前端对话页面
  - `templates/mapper/appointment.xml` - MyBatis SQL 映射文件

项目示意图：

![项目快捷方式示意图](pics/shortcut.jpg)

上图为仓库中的 `pics/shortcut.jpg`，可做为项目结构或快速入口的示意图（根据实际图片内容调整描述）。

## 三、RAG（检索增强生成）工作流

RAG（Retrieval-Augmented Generation）是一种将检索到的外部文档与 LLM 生成结合的模式，适合需要可靠事实和上下文的对话系统。本项目中 RAG 的核心要点：

1. 检索器（Retriever）
   - 负责将用户查询转换为向量或关键字并检索知识库中相关文档/片段。
   - 实现可能包含：基于关键词的数据库查询、向量相似度检索（需向量数据库）或混合检索策略。

2. 重排/筛选（Reranker / Filter）
   - 对检索结果进行打分排序和去噪，保证传入 LLM 的信息高相关且简洁。

3. 生成器（LLM）
   - 使用检索到的片段作为额外上下文（或提示模板的一部分）来生成回答。
   - 需要在 `assistant/ChatAssistant.java` 中封装 LLM 调用逻辑（提示构建、温度、token 限制等）。

4. 回写/记忆（Optional）
   - 对话结果、用户确认或新的知识片段可选择写回知识库或聊天记忆以支持长期上下文。

数据流示例：
用户问题 -> 控制器接收 -> 调用检索器（查向量/关键词/SQL） -> 对结果重排/裁剪 -> 将筛选结果注入 prompt -> LLM 生成回答 -> 返回给用户；必要时将对话写入 `MongoChatMemoryStore`。

## 四、知识库设计

知识库用于存放外部文档、FAQ、政策、医疗挂号相关的说明等。常见实现：

- 文档存储（原始文本/分片） + 向量索引
  - 处理流程：文档导入 -> 文本切分（chunk）-> 文本编码为向量 -> 存入向量数据库（或自建向量索引）并记录元数据（来源、段落、时间）。
  - 在本仓库中，测试样例与工具类（如 `DocumentSplitter`）可能位于 `test/` 目录用于演示文档切分。

- 后端检索策略：
  - 关键词检索（SQL/Elasticsearch）用于结构化查询或初筛。
  - 向量检索用于语义相似度比对（需要向量数据库，如 Milvus、Weaviate、Pinecone 或基于 PostgreSQL 的向量扩展）

- 元数据与权限：每个文档/片段需保存来源、更新时间、可见性（是否公开）等用于过滤不相关或过期信息。

## 五、主要数据库与用途

- 关系型数据库（MySQL / PostgreSQL）
  - 存储核心业务数据，如预约（Appointment）表、用户信息、系统配置等。
  - 在项目中由 `mapper/appointment.xml` 与 `AppointmentMapper`、`AppointmentService` 等组件访问。

- MongoDB
  - 存储聊天记忆、会话历史、非结构化日志或临时缓存。
  - 本项目提供 `MongoChatMemoryStore.java` 用于持久化聊天记忆并在会话间恢复上下文。

- 向量数据库（外部组件）
  - 如果要做到高质量语义检索，需要接入一个向量数据库；项目中目前没有内置，但可扩展为使用 Milvus、Weaviate、Pinecone 或 PostgreSQL 向量列。

## 六、关键类/文件映射（快速索引）

- 启动与配置
  - `LangchainforJavaApplication.java` - 应用入口
  - `application.yml` - 配置（数据库连接、Mongo、端口）
- 对话与助手
  - `controller/ChatController.java`
  - `assistant/ChatAssistant.java`
  - `prompt.txt` - 提示模板
- 存储层
  - `mapper/AppointmentMapper.java`, `templates/mapper/appointment.xml`
  - `store/MongoChatMemoryStore.java`
- 配置
  - `config/DataSourceConfig.java`, `config/MongoConfig.java`, `config/MemoryChatAssistantConfig.java`

## 七、运行与本地开发

- 依赖：JDK 11+（或项目 pom.xml 指定的版本）、Maven
- 常见命令（Windows PowerShell）：

```powershell
mvn clean package
mvn spring-boot:run
```

- 本地数据库：准备好 MySQL 与 MongoDB，配置 `src/main/resources/application.yml` 中的连接信息。

## 八、扩展建议

- 接入向量数据库并在文档导入时完成向量化（使用开源嵌入模型或第三方 Embedding API）。
- 添加检索重排序（Reranker）以提高上下文相关性。
- 加强对话隐私与访问控制，文档的权限策略与审计。
- 将 prompt 模板与对话策略抽象为可配置的策略模块，方便 A/B 测试。

## 九、参考测试文件

- `test/` 目录下包含若干演示或单元测试：
  - `DocumentSplitter.java` - 文档切分示例
  - `FileloaderTest.java`, `RAGTest.java`, `LLMTest.java` 等用于验证 RAG 与 LLM 的集成思路。


---

文件生成自仓库源码结构的高层次阅读。如需更详细的设计图、ER 图、或把 RAG 工作流里的类实现补充到文档中，我可以把它们加入文档并更新 `项目技术概览.md`。

## 十、RAG / 知识库实现详解（补充）

下面给出一个更具体的实现建议/样例，方便把现有代码与 RAG 流程对接。

1) 文档导入流程示例

   - 文档来源：政策文档、帮助文档、FAQ、医院科室信息、门诊时间表等。
   - 处理步骤：
     1. 文档读取（文件系统 / 对象存储 / API）
     2. 文本清洗（去除多余空白、HTML 标签、噪声）
     3. 文本切分（chunk）—— 每段 200-1000 字，保留上下文 overlap，方便检索时命中完整句子。
     4. 向量化（Embedding）—— 使用通用嵌入模型生成向量（可本地模型或云 API）。
     5. 存储：向量 + 元数据 写入向量数据库；原文或片段写入 MongoDB 或对象存储，元数据记录来源与段落 id。

   - 示例伪代码（Java 风格）：

     - DocumentSplitter 将原始文本分片保存在临时对象，供 Embedding 使用。

2) 检索与重排

   - 检索器（Retriever）实现建议：
     - 第一阶段：关键词或布隆过滤器快速筛选（基于元数据或 SQL），以限制候选集合大小。
     - 第二阶段：对候选集合进行向量相似度排序（余弦相似度）。
     - 第三阶段：可选重排器（基于交叉编码器或轻量模型）对 top-k 结果进一步打分。

   - 返回内容需包含：片段文本、来源 id、相似度分数、时间戳、可展示摘要。

3) Prompt 组装（在 `ChatAssistant` 中）

   - 把检索到的若干高相关片段按优先级注入 `prompt.txt` 模板的占位符中，示例占位符：
     - <<CONTEXT_SNIPPETS>>
     - <<USER_QUESTION>>

   - 控制 token 使用：在组装 prompt 时，按 token 预算裁剪片段（按相似度优先）。

4) 会话记忆与 MongoDB

   - 会话上下文存储：将对话历史分段写入 `MongoChatMemoryStore`，每条记录包含：sessionId、userMessage、assistantMessage、timestamp、相关片段 id 列表。
   - 恢复上下文：加载最近 N 条消息并将其注入 prompt（或作为独立上下文块），注意控制 token 长度。

5) 错误处理与监控

   - 检索失败时回退策略：返回空检索集则使用 LLM 的通用回答或触发人工接入。
   - 日志记录：检索查询、命中结果、LLM 输入/输出（敏感数据脱敏）应记录在可审计的日志中（Logback + 日志切割）。

6) 与现有类的对接建议

   - `controller/ChatController.java`：新增检索器注入与调用流程（或把现有 ChatAssistant 扩展为处理 RAG）。
   - `assistant/ChatAssistant.java`：实现以下方法或扩展：
     - `retrieveContext(userQuestion) : List<ContextSnippet>`
     - `buildPrompt(userQuestion, contextSnippets, sessionHistory) : String`
     - `callLLM(prompt) : String`
     - `persistMemory(sessionId, userMessage, assistantMessage, relatedDocIds)`

7) 示例数据模型（MongoDB 文档）

   - chat_memory 集合样例：

```json
{
  "_id": "uuid",
  "sessionId": "session-123",
  "role": "user",
  "content": "我想预约心内科专家",
  "timestamp": 1690000000,
  "relatedDocs": ["doc-1", "doc-3"]
}
```

  - `kb_chunks` 集合（原文片段与元数据）：

```json
{
  "chunkId": "doc-1-para-3",
  "source": "hospital/guide.pdf",
  "text": "门诊时间：周一至周五 8:30-17:00",
  "embeddingId": "vec-xxxx",
  "createdAt": 1690000000
}
```

8. 小结

将 RAG 与现有项目对接的关键在于把检索器、重排器、向量存储与 `ChatAssistant` 中的提示构建流程清晰分层，并利用 `MongoChatMemoryStore` 做会话持久化。完成以上步骤后，可在 `test/` 中添加集成测试（模拟文档导入 -> 检索 -> LLM 调用）。
