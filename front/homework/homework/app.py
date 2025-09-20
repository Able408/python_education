# 教师批改代码作业系统
# 文件结构:
# - app.py: Flask应用程序入口
# - code_runner.py: 代码运行环境
# - plagiarism_detector.py: 代码查重系统
# - templates/: HTML模板
# - static/: CSS和JavaScript文件

# 安装所需库:
# pip install flask sandboxed-execution difflib matplotlib

# app.py - 主应用程序
from flask import Flask, request, render_template, jsonify, redirect, url_for, session
import os
import uuid
import json
from code_runner import CodeRunner
from plagiarism_detector import PlagiarismDetector

app = Flask(__name__)
app.secret_key = os.urandom(24)
app.config['UPLOAD_FOLDER'] = 'uploads'
app.config['MAX_CONTENT_LENGTH'] = 20 * 1024 * 1024  # 20MB上传限制

# 创建上传目录
os.makedirs(app.config['UPLOAD_FOLDER'], exist_ok=True)

# 初始化代码运行器和查重检测器
code_runner = CodeRunner()
plagiarism_detector = PlagiarismDetector()


@app.route('/')
def index():
    return render_template('index.html')


@app.route('/upload', methods=['POST'])
def upload_files():
    # 获取学生代码文件
    files = request.files.getlist('files')

    # 存储文件路径
    file_paths = []

    for file in files:
        if file and file.filename.endswith('.py'):
            # 生成唯一文件名
            unique_filename = str(uuid.uuid4()) + '_' + file.filename
            file_path = os.path.join(app.config['UPLOAD_FOLDER'], unique_filename)

            # 保存文件
            file.save(file_path)
            file_paths.append({
                'original_name': file.filename,
                'path': file_path
            })

    # 存储文件路径到会话
    session['file_paths'] = file_paths

    return redirect(url_for('results'))


@app.route('/results')
def results():
    file_paths = session.get('file_paths', [])

    if not file_paths:
        return redirect(url_for('index'))

    # 运行代码并获取结果
    execution_results = []
    for file_info in file_paths:
        result = code_runner.run_code(file_info['path'])
        execution_results.append({
            'filename': file_info['original_name'],
            'output': result['output'],
            'error': result['error'],
            'execution_time': result['execution_time']
        })

    # 进行查重分析
    if len(file_paths) > 1:
        code_contents = []
        for file_info in file_paths:
            with open(file_info['path'], 'r') as f:
                code_contents.append({
                    'filename': file_info['original_name'],
                    'content': f.read()
                })

        plagiarism_results = plagiarism_detector.detect_plagiarism(code_contents)
        similarity_matrix = plagiarism_detector.generate_similarity_matrix(code_contents)

        # 生成相似度矩阵图
        chart_path = plagiarism_detector.generate_heatmap(similarity_matrix,
                                                          [item['filename'] for item in code_contents])
    else:
        plagiarism_results = []
        similarity_matrix = []
        chart_path = None

    return render_template('results.html',
                           execution_results=execution_results,
                           plagiarism_results=plagiarism_results,
                           similarity_matrix=similarity_matrix,
                           chart_path=chart_path)


@app.route('/api/run-code', methods=['POST'])
def run_single_code():
    code = request.json.get('code', '')

    # 将代码保存到临时文件
    temp_file = os.path.join(app.config['UPLOAD_FOLDER'], f"{uuid.uuid4()}.py")
    with open(temp_file, 'w') as f:
        f.write(code)

    # 运行代码
    result = code_runner.run_code(temp_file)

    # 清理临时文件
    os.unlink(temp_file)

    return jsonify(result)


@app.route('/analyze-code', methods=['POST'])
def analyze_code():
    if 'files' not in request.files:
        return jsonify({"error": "No files uploaded"}), 400

    files = request.files.getlist('files')
    if len(files) < 2:
        return jsonify({"error": "At least 2 files required for comparison"}), 400

    # 保存上传的文件并检查内容是否有效
    file_infos = []
    for file in files:
        if file and file.filename.endswith('.py'):
            file_content = file.read().decode('utf-8')
            if not file_content.strip():  # 检查文件内容是否为空
                continue

            unique_filename = str(uuid.uuid4()) + '_' + file.filename
            file_path = os.path.join(app.config['UPLOAD_FOLDER'], unique_filename)
            with open(file_path, 'w') as f:
                f.write(file_content)

            file_infos.append({
                'filename': file.filename,
                'path': file_path,
                'content': file_content
            })

    if len(file_infos) < 2:
        return jsonify({"error": "Valid files less than 2"}), 400

    # 运行代码并获取结果
    execution_results = []
    for file_info in file_infos:
        result = code_runner.run_code(file_info['path'])
        execution_results.append({
            'filename': file_info['filename'],
            'output': result['output'],
            'error': result['error'],
            'execution_time': result['execution_time']
        })

    # 进行查重分析
    plagiarism_results = plagiarism_detector.detect_plagiarism(file_infos)
    similarity_matrix = plagiarism_detector.generate_similarity_matrix(file_infos)

    # 生成热图（仅在有效矩阵时）
    chart_path = None
    if similarity_matrix and len(similarity_matrix) > 0:
        chart_path = plagiarism_detector.generate_heatmap(
            similarity_matrix,
            [item['filename'] for item in file_infos]
        )

    # 清理临时文件
    for file_info in file_infos:
        try:
            os.unlink(file_info['path'])
        except:
            pass

    return jsonify({
        'execution_results': execution_results,
        'plagiarism_results': plagiarism_results,
        'chart_path': chart_path  # 可能为None
    })





if __name__ == '__main__':
    app.run(debug=True)