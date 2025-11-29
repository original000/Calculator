# Formula Editor for Calculator

## JLaTeXMath Library Installation

为了使用公式编辑器功能，您需要下载JLaTeXMath库并将其放入lib目录：

1. 下载jlatexmath-1.0.7.jar：
   - 官方下载地址：[https://mvnrepository.com/artifact/org.scilab.forge/jlatexmath/1.0.7](https://mvnrepository.com/artifact/org.scilab.forge/jlatexmath/1.0.7)
   - 或者通过Maven自动下载（已在pom.xml中配置）

2. 将下载的jar文件放入项目的lib目录中

3. 如果使用Maven，可以直接运行：
   ```
   mvn clean install
   ```
   这将自动下载所有依赖并构建项目。

## Formula编辑器使用说明

### 功能特性

- **实时渲染**：输入LaTeX代码后，公式会在0.3秒内自动渲染
- **历史记录**：左侧显示最近使用的公式，双击可重新加载
- **导出功能**：
  - 复制为图片到剪贴板
  - 发送数值结果到主计算器
  - 保存为PNG图片文件

### 支持的LaTeX语法

- **分数**：`\frac{分子}{分母}` 例如 `\frac{1}{2}`
- **积分**：`\int_{下限}^{上限} 表达式` 例如 `\int_{0}^{1} x^2 dx`
- **求和**：`\sum_{n=1}^{\infty} 表达式` 例如 `\sum_{n=1}^{\infty} \frac{1}{n^2}`
- **根号**：`\sqrt{表达式}` 例如 `\sqrt{2}`
- **矩阵**：`\begin{pmatrix} a & b \\ c & d \end{pmatrix}`
- **上下标**：`x_{下标}^{上标}` 例如 `x_{i}^{2}`
- **希腊字母**：`\alpha`, `\beta`, `\gamma`, `\pi` 等

### 示例

尝试输入以下LaTeX代码查看渲染效果：

```
\int_{-\infty}^{\infty} e^{-x^2} dx = \sqrt{\pi}
```

### 注意事项

- 请确保正确安装了JLaTeXMath库
- 复杂公式可能需要更长的渲染时间
- 如遇到渲染错误，请检查LaTeX语法是否正确