# GDStash 可搜索下拉框增强版

基于 GDStash v182g 修改，核心功能：**所有下拉框支持输入过滤**。

## 修改内容

### 新增：SearchableComboBox
`org/gdstash/ui/util/SearchableComboBox.java`

- 下拉框可直接输入文字，弹出列表实时过滤（忽略大小写、模糊包含匹配）
- 键盘：↑/↓ 在过滤结果中移动，回车确认，ESC 还原
- 输入文字只用于过滤显示，不会污染选中值（自定义 ComboBoxEditor，`getItem()` 返回最近 setItem 的对象）
- 不动下拉框数据模型 → 原程序 `getSelectedIndex()` / `getSelectedItem()` 语义完全不变
- 过滤结果为空时自动关闭弹出层（避免 JDK 8 空列表高度计算越界）
- 兼容 JTattoo 皮肤（反射 `BasicComboBoxUI.popup` 字段，JDK 8 无 `getPopup()` 方法）

### 替换范围
全部 58 处 `new JComboBox` / `new WideComboBox` → `new SearchableComboBox`
（16 个文件：配置页、制作页、角色编辑、物品/词缀/技能选择、仓库等）

### 其他修复（反编译产物可编译化）
- 修复 CFR 反编译产生的 60 余处类型错误（泛型推断、变量重名、缺失符号等）
- `GDMsgFormatter.setGDLocale()` 重构为规范的 try-with-resources
- `GDCharStash.pages` 字段类型修正为 `List<GDCharStashPage>`

## 构建

```bat
rem 需要 JDK 8
javac -encoding UTF-8 -cp "lib/*" -d build (dir /s /b src\*.java)
jar uf GDStash.jar -C build org
```

或直接运行 `build.bat`（输出到 `GDStash.jar.new`）。

## 使用

备份原 `GDStash.jar` 后，用构建产物替换 `GDStash.jar`（`GDStash.exe` 只是启动器，无需改动）。
