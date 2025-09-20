import subprocess
import time
import os
import tempfile
import platform


class CodeRunner:
    def __init__(self, timeout=5):
        self.timeout = timeout

    def try_read_file(self, file_path):
        """
        尝试使用不同编码读取文件
        """
        encodings = ['utf-8', 'gbk', 'gb2312', 'gb18030']
        last_error = None
        
        for encoding in encodings:
            try:
                with open(file_path, 'r', encoding=encoding) as f:
                    return f.read(), encoding
            except UnicodeDecodeError as e:
                last_error = e
                continue
        
        raise last_error or UnicodeDecodeError('utf-8', b'', 0, 0, '无法解码文件')

    def run_code(self, file_path):
        """
        在安全的环境中运行Python代码文件

        Args:
            file_path: Python文件路径

        Returns:
            dict: 包含输出、错误和执行时间的字典
        """
        start_time = time.time()
        result = {
            'output': '',
            'error': '',
            'execution_time': 0
        }

        try:
            # 创建临时目录用于代码执行
            with tempfile.TemporaryDirectory() as temp_dir:
                # 复制文件到临时目录
                temp_file = os.path.join(temp_dir, os.path.basename(file_path))
                try:
                    # 尝试读取文件内容
                    content, _ = self.try_read_file(file_path)
                    # 以UTF-8编码写入临时文件
                    with open(temp_file, 'w', encoding='utf-8') as dst:
                        dst.write(content)
                except UnicodeDecodeError as e:
                    result['error'] = f"文件编码错误: {str(e)}"
                    return result

                # 使用subprocess运行代码
                process = subprocess.Popen(
                    ['python', '-X', 'utf8', temp_file],
                    stdout=subprocess.PIPE,
                    stderr=subprocess.PIPE,
                    cwd=temp_dir,
                    text=True,
                    encoding='utf-8'
                )

                try:
                    stdout, stderr = process.communicate(timeout=self.timeout)
                    result['output'] = stdout
                    result['error'] = stderr
                except subprocess.TimeoutExpired:
                    process.kill()
                    result['error'] = f"代码执行超时（{self.timeout}秒限制）"

        except Exception as e:
            result['error'] = f"执行出错: {str(e)}"

        result['execution_time'] = round(time.time() - start_time, 3)
        return result