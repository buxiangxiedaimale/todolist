# Todo - 轻量级待办事项管理应用

一个使用 JavaFX 开发的现代化桌面待办事项管理应用，具有美观的界面和强大的功能。

## 功能特性

### 核心功能
- ✅ 添加、编辑、删除待办事项
- ✅ 标记任务完成状态
- ✅ 设置任务优先级（高/中/低）
- ✅ 设置截止日期
- ✅ 任务分类管理
- ✅ 实时搜索和筛选
- ✅ 数据持久化（SQLite）

### 高级功能
- 🔥 桌面浮窗显示今日/本周任务
- ⌨️ 全局快捷键支持（仅Windows）
  - `Ctrl+Alt+T` - 显示/隐藏主窗口
  - `Ctrl+Alt+F` - 显示/隐藏浮窗
- 🎨 现代化扁平设计界面
- 📊 按分类、日期、优先级筛选
- 🔍 实时搜索功能

## 技术栈

- **UI框架**: JavaFX 17
- **数据库**: SQLite + JDBC
- **UI主题**: FlatLaf
- **全局快捷键**: JIntellitype（Windows）
- **构建工具**: Maven
- **Java版本**: 17+

## 项目结构

```
todo/
├── src/main/java/com/todo/
│   ├── Main.java                      # 应用入口
│   ├── models/                        # 数据模型
│   │   ├── TodoItem.java             # 待办事项模型
│   │   ├── Category.java             # 分类模型
│   │   └── Priority.java             # 优先级枚举
│   ├── dao/                           # 数据访问层
│   │   ├── DatabaseManager.java      # 数据库管理
│   │   ├── TodoItemDAO.java          # 待办事项数据操作
│   │   └── CategoryDAO.java          # 分类数据操作
│   ├── controllers/                   # 控制器
│   │   ├── MainController.java       # 主窗口控制器
│   │   └── FloatingController.java   # 浮窗控制器
│   ├── components/                    # 自定义组件
│   │   └── TodoItemCell.java         # 自定义列表单元格
│   └── utils/                         # 工具类
│       ├── DateUtils.java            # 日期工具
│       └── HotkeyManager.java        # 快捷键管理器
├── src/main/resources/
│   ├── views/                         # FXML视图
│   │   ├── MainView.fxml             # 主窗口布局
│   │   └── FloatingView.fxml         # 浮窗布局
│   └── styles/                        # 样式文件
│       └── application.css           # 应用样式
├── pom.xml                            # Maven配置
└── README.md
```

## 快速开始

### 环境要求

- JDK 17 或更高版本
- Maven 3.6+
- Windows 10/11（全局快捷键功能需要）

### 构建和运行

1. 克隆项目

```bash
git clone <repository-url>
cd todo
```

2. 使用 Maven 运行（推荐）

```bash
mvn javafx:run
```

或双击 `run.bat` 文件

3. 打包为可执行 JAR（可选）

```bash
mvn clean package
java -jar target/todo-app-1.0.0.jar
```

或双击 `build.bat` 文件

**重要提示**：
- ✅ **推荐使用** `mvn javafx:run` 运行
- ✅ 打包的 JAR 可以直接用 `java -jar` 运行
- ❌ 不要直接对开发目录使用 `java -jar`，会报错"缺少 JavaFX 运行时组件"

## 使用说明

### 主窗口

1. **添加任务**: 点击右上角"+ 添加待办"按钮
2. **编辑任务**: 点击任务卡片上的"编辑"按钮
3. **删除任务**: 点击任务卡片上的"删除"按钮
4. **完成任务**: 勾选任务卡片左侧的复选框
5. **搜索任务**: 在顶部搜索框输入关键词
6. **筛选任务**: 
   - 左侧面板：按分类筛选（全部/今天/本周/已完成/自定义分类）
   - 顶部下拉框：按优先级筛选

### 浮窗

- 浮窗默认显示今日任务
- 窗口始终置顶，方便随时查看
- 可以直接在浮窗中标记任务完成
- 使用 `Ctrl+Alt+F` 快速显示/隐藏

### 快捷键

- `Ctrl+Alt+T` - 显示/隐藏主窗口
- `Ctrl+Alt+F` - 显示/隐藏浮窗

## 数据存储

应用数据存储在当前目录下的 `todo.db` SQLite 数据库文件中。

## 依赖说明

- **JavaFX**: 跨平台GUI框架
- **SQLite JDBC**: 轻量级数据库驱动
- **FlatLaf**: 现代化Swing主题（用于潜在的Swing组件）
- **JIntellitype**: Windows全局快捷键支持

## 开发说明

### 添加新分类

在首次运行时，数据库会自动创建以下默认分类：
- 工作
- 生活
- 学习

如需添加更多分类，可以修改 `DatabaseManager.java` 中的 `initializeTables()` 方法。

### 自定义样式

修改 `src/main/resources/styles/application.css` 文件可以自定义应用外观。

### 扩展功能

项目采用MVC架构，便于扩展：
- 添加新的模型: `models/` 目录
- 添加数据操作: `dao/` 目录
- 添加视图: `resources/views/` 目录
- 添加控制器: `controllers/` 目录

## 已知问题

1. 全局快捷键功能仅在 Windows 系统上可用
2. 在非Windows系统上，JIntellitype 相关功能会被优雅地跳过

## 未来计划

- [ ] 跨平台全局快捷键支持
- [ ] 任务提醒功能
- [ ] 数据导出/导入
- [ ] 任务标签系统
- [ ] 深色主题支持
- [ ] 任务统计和可视化

## 许可证

MIT License

## 贡献

欢迎提交 Issue 和 Pull Request！

## 作者

Your Name

## 更新日志

### v1.0.0 (2024)
- 初始版本发布
- 实现所有核心功能
- Windows全局快捷键支持
- 桌面浮窗功能

