# Python代码查重系统

这是一个基于Python的代码查重系统，用于检测学生提交的Python代码之间的相似度。

## 功能特点

- 支持多文件代码相似度分析
- 生成相似度热力图
- 忽略注释、导入语句等无关代码
- 支持中文编码
- 提供Web界面

## 技术栈

- Python 3.8+
- Flask
- Matplotlib
- difflib

## 安装说明

1. 克隆仓库：
```bash
git clone [你的仓库地址]
```

2. 安装依赖：
```bash
pip install -r requirements.txt
```

3. 运行应用：
```bash
python front/homework/app.py
```

## 使用说明

1. 访问 http://localhost:5000
2. 上传需要比较的Python代码文件
3. 点击"分析"按钮
4. 查看相似度分析结果和热力图

## 项目结构

```
.
├── front/
│   └── homework/
│       ├── app.py              # Flask应用主文件
│       ├── code_runner.py      # 代码运行器
│       └── plagiarism_detector.py  # 查重核心逻辑
├── static/                     # 静态文件目录
├── templates/                  # HTML模板
├── requirements.txt           # 项目依赖
└── README.md                  # 项目说明
```

## 注意事项

- 确保上传的代码文件使用UTF-8或GBK编码
- 建议使用现代浏览器访问Web界面
- 代码运行有超时限制，请避免提交过于复杂的代码

## 许可证

MIT License 