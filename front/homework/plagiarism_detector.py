import difflib
import os
import matplotlib.pyplot as plt
import numpy as np
import re
from collections import Counter
import matplotlib as mpl
from pathlib import Path


class PlagiarismDetector:
    def __init__(self):
        # 设置忽略的代码模式（如导入语句、注释等）
        self.ignore_patterns = [
            r'^\s*import\s+.*$',
            r'^\s*from\s+.*\s+import\s+.*$',
            r'^\s*#.*$',
            r'^\s*""".*?"""$',
            r'^\s*print\s*\(.*\)$'
        ]
        
        # 设置中文字体
        self._setup_chinese_font()

    def _setup_chinese_font(self):
        """
        设置matplotlib中文字体
        """
        # 尝试设置中文字体
        chinese_fonts = ['Microsoft YaHei', 'SimHei', 'SimSun', 'NSimSun', 'FangSong', 'KaiTi']
        font_found = False
        
        for font in chinese_fonts:
            try:
                plt.rcParams['font.family'] = font
                # 测试字体是否可用
                fig = plt.figure()
                plt.text(0.5, 0.5, '测试', fontsize=12)
                plt.close(fig)
                font_found = True
                break
            except:
                continue
                
        if not font_found:
            # 如果没有找到中文字体，使用系统默认字体
            plt.rcParams['font.family'] = 'sans-serif'
            plt.rcParams['font.sans-serif'] = ['DejaVu Sans']
            
        # 设置其他字体相关参数
        plt.rcParams['axes.unicode_minus'] = False  # 解决负号显示问题

    def preprocess_code(self, code):
        """
        预处理代码，移除注释、空白行和导入语句
        """
        lines = code.split('\n')
        processed_lines = []

        i = 0
        while i < len(lines):
            line = lines[i].strip()

            # 跳过匹配忽略模式的行
            skip = False
            for pattern in self.ignore_patterns:
                if re.match(pattern, line):
                    skip = True
                    break

            # 跳过多行注释
            if '"""' in line or "'''" in line:
                if line.count('"""') == 2 or line.count("'''") == 2:
                    skip = True
                else:
                    # 寻找多行注释的结束
                    quote_type = '"""' if '"""' in line else "'''"
                    i += 1
                    while i < len(lines) and quote_type not in lines[i]:
                        i += 1
                    skip = True

            if not skip and line:  # 只添加非空行
                processed_lines.append(line)

            i += 1

        # 移除空白字符
        processed_code = ' '.join(processed_lines)
        processed_code = re.sub(r'\s+', ' ', processed_code)

        return processed_code

    def calculate_similarity(self, code1, code2):
        """
        计算两段代码之间的相似度
        """
        processed_code1 = self.preprocess_code(code1)
        processed_code2 = self.preprocess_code(code2)

        # 使用SequenceMatcher计算相似度
        matcher = difflib.SequenceMatcher(None, processed_code1, processed_code2)
        similarity = matcher.ratio() * 100  # 转换为百分比

        return round(similarity, 2)

    def detect_plagiarism(self, code_contents, threshold=70):
        """
        检测多个代码文件之间的抄袭情况

        Args:
            code_contents: 包含文件名和代码内容的列表
            threshold: 相似度阈值，超过此值视为可能抄袭

        Returns:
            list: 相似度超过阈值的文件对
        """
        results = []

        for i in range(len(code_contents)):
            for j in range(i + 1, len(code_contents)):
                code1 = code_contents[i]['content']
                code2 = code_contents[j]['content']
                filename1 = code_contents[i]['filename']
                filename2 = code_contents[j]['filename']

                similarity = self.calculate_similarity(code1, code2)

                if similarity >= threshold:
                    results.append({
                        'file1': filename1,
                        'file2': filename2,
                        'similarity': similarity
                    })

        return results

    def generate_similarity_matrix(self, code_contents):
        """
        生成代码相似度矩阵
        """
        num_files = len(code_contents)
        matrix = []

        for i in range(num_files):
            row = []
            for j in range(num_files):
                if i == j:
                    row.append(100.0)  # 相同文件相似度为100%
                else:
                    code1 = code_contents[i]['content']
                    code2 = code_contents[j]['content']
                    similarity = self.calculate_similarity(code1, code2)
                    row.append(similarity)
            matrix.append(row)

        return matrix

    def generate_heatmap(self, similarity_matrix, filenames):
        """
        生成相似度热图
        """
        # 创建图表
        plt.figure(figsize=(10, 8))
        plt.imshow(similarity_matrix, cmap='YlOrRd', vmin=0, vmax=100)

        # 添加颜色条
        plt.colorbar(label='相似度 (%)')

        # 设置坐标轴
        plt.xticks(range(len(filenames)), filenames, rotation=45, ha='right')
        plt.yticks(range(len(filenames)), filenames)

        # 在每个单元格中添加相似度值
        for i in range(len(similarity_matrix)):
            for j in range(len(similarity_matrix[i])):
                plt.text(j, i, f"{similarity_matrix[i][j]}%",
                         ha='center', va='center',
                         color='black' if similarity_matrix[i][j] < 70 else 'white')

        plt.tight_layout()

        # 确保static目录存在
        static_dir = Path('static')
        static_dir.mkdir(exist_ok=True)
        
        # 保存图表
        chart_path = static_dir / 'similarity_heatmap.png'
        plt.savefig(str(chart_path), bbox_inches='tight', dpi=300)
        plt.close()

        return str(chart_path)