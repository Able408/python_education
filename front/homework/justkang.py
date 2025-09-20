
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
from flask import Flask, request, render_template, jsonify, redirect, url_for, session, send_file
import os
import uuid
import json
from code_runner import CodeRunner
from plagiarism_detector import PlagiarismDetector
import zipfile
from io import BytesIO
from datetime import datetime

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


# 新增：与前端接口匹配的上传接口
@app.route('/python/uploadCode', methods=['POST'])
def upload_code():
    # 获取作业ID
    homework_id = request.form.get('homeworkId')
    if not homework_id:
        return jsonify({"success": False, "message": "未提供作业ID"})
    
    # 获取上传的文件
    if 'file' not in request.files:
        return jsonify({"success": False, "message": "未找到上传文件"})
    
    file = request.files['file']
    if file.filename == '':
        return jsonify({"success": False, "message": "未选择文件"})
    
    if file and file.filename.endswith('.py'):
        try:
            # 创建作业ID目录(如果不存在)
            homework_dir = os.path.join(app.config['UPLOAD_FOLDER'], homework_id)
            os.makedirs(homework_dir, exist_ok=True)
            
            # 生成带时间戳的文件名
            timestamp = datetime.now().strftime("%Y%m%d%H%M%S")
            unique_filename = f"{timestamp}_{file.filename}"
            file_path = os.path.join(homework_dir, unique_filename)
            
            # 保存文件
            file.save(file_path)
            
            return jsonify({
                "success": True, 
                "message": "文件上传成功",
                "fileName": file.filename,
                "path": file_path
            })
            
        except Exception as e:
            return jsonify({"success": False, "message": f"上传失败：{str(e)}"})
    else:
        return jsonify({"success": False, "message": "只支持上传Python文件(.py)"})


# 获取作业文件列表
@app.route('/python/getHomeworkFiles', methods=['GET'])
def get_homework_files():
    homework_id = request.args.get('homeworkId')
    if not homework_id:
        return jsonify({"success": False, "message": "未提供作业ID"})
    
    homework_dir = os.path.join(app.config['UPLOAD_FOLDER'], homework_id)
    
    # 检查作业目录是否存在
    if not os.path.exists(homework_dir):
        return jsonify({"success": True, "files": []})
    
    files = []
    for filename in os.listdir(homework_dir):
        if filename.endswith('.py'):
            file_path = os.path.join(homework_dir, filename)
            # 获取文件信息
            stat_info = os.stat(file_path)
            file_time = datetime.fromtimestamp(stat_info.st_mtime).strftime('%Y-%m-%d %H:%M:%S')
            
            # 提取原始文件名（去掉时间戳前缀）
            original_name = filename.split('_', 1)[1] if '_' in filename else filename
            
            files.append({
                "fileName": filename,
                "originalName": original_name,
                "uploadTime": file_time
            })
    
    return jsonify({"success": True, "files": files})


# 批量下载作业文件（ZIP格式）
@app.route('/python/downloadHomework', methods=['GET'])
def download_homework():
    homework_id = request.args.get('homeworkId')
    if not homework_id:
        return "未提供作业ID", 400
    
    homework_dir = os.path.join(app.config['UPLOAD_FOLDER'], homework_id)
    
    # 检查作业目录是否存在
    if not os.path.exists(homework_dir):
        return "未找到相关作业文件", 404
    
    # 创建内存中的ZIP文件
    memory_file = BytesIO()
    with zipfile.ZipFile(memory_file, 'w') as zf:
        for filename in os.listdir(homework_dir):
            if filename.endswith('.py'):
                file_path = os.path.join(homework_dir, filename)
                with open(file_path, 'rb') as f:
                    # 提取原始文件名（去掉时间戳前缀）
                    original_name = filename.split('_', 1)[1] if '_' in filename else filename
                    zf.writestr(original_name, f.read())
    
    memory_file.seek(0)
    return send_file(
        memory_file,
        mimetype='application/zip',
        as_attachment=True,
        download_name=f'homework_{homework_id}.zip'
    )


# 下载单个作业文件
@app.route('/python/downloadFile', methods=['GET'])
def download_file():
    homework_id = request.args.get('homeworkId')
    file_name = request.args.get('fileName')
    
    if not homework_id or not file_name:
        return "参数不完整", 400
    
    file_path = os.path.join(app.config['UPLOAD_FOLDER'], homework_id, file_name)
    
    # 检查文件是否存在
    if not os.path.exists(file_path):
        return "未找到文件", 404
    
    # 提取原始文件名（去掉时间戳前缀）
    original_name = file_name.split('_', 1)[1] if '_' in file_name else file_name
    
    return send_file(
        file_path, 
        as_attachment=True,
        download_name=original_name
    )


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
    print(code)

    # 将代码保存到临时文件
    temp_file = os.path.join(app.config['UPLOAD_FOLDER'], f"{uuid.uuid4()}.py")
    with open(temp_file, 'w') as f:
        f.write(code)
    print(temp_file)

    # 运行代码
    result = code_runner.run_code(temp_file)
    print(result)
    # 清理临时文件
    os.unlink(temp_file)

    return jsonify(result)


if __name__ == '__main__':
    app.run(debug=True)