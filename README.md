# mzmine-zh-cn · 简体中文显示补丁

[KNOWN · HIGH] 适用版本为 **mzmine 4.12.1 Windows 便携版**。这是独立制作的非官方中文显示辅助工具，需使用原软件及其正常账号权限。补丁提供中英文切换和内置术语搜索。

[COMPUTED · HIGH] 当前版本收录 **837 条中英术语**，涉及数据导入、寻峰、拆峰、保留时间对齐、库检索和定量。词条数反映词表规模，界面覆盖程度取决于实际控件和版本。

![中文界面预览](preview.png)

## [KNOWN · HIGH] 三步使用

1. 下载并解压 [mzmine 4.12.1 官方 Windows 便携版](https://github.com/mzmine/mzmine/releases/download/v4.12.1/mzmine_Windows_portable_4.12.1.zip)。确认目标文件夹里直接能看到 `mzmine.exe`、`app` 和 `runtime`。
2. 在此仓库点击 **Code → Download ZIP**，将补丁解压到单独的文件夹。关闭正在运行的程序，**把官方便携版文件夹拖到补丁的 `Install.cmd` 上**。也可以把 `Install.cmd` 和 `zh-ui.jar` 放在 `mzmine.exe` 旁，双击 `Install.cmd`。
3. 在便携版文件夹内双击 **`mzmine-ZH.exe`**。原英文入口 `mzmine.exe` 保留。

| [KNOWN · HIGH] 快捷键 | 功能 |
| --- | --- |
| Ctrl + Alt + L | 当前窗口获得焦点时，切换显示语言 |
| Ctrl + Alt + G | 打开术语表，可按中文或英文搜索 |

[KNOWN · HIGH] [直接查看中英词表](zh.tsv) · [项目菜单截图](project-menu.png) · [官方版本说明](https://github.com/mzmine/mzmine/releases/tag/v4.12.1)

## [KNOWN · HIGH] 原理和范围

[KNOWN · HIGH] 安装程序先核对原版启动文件和配置的 SHA-256，再从本机原版生成独立的启动入口。遇到版本不符或已有同名目标时，程序停止并提示。补丁使用原软件的运行时及用户设置，不包含原版程序或账号。

[KNOWN · HIGH] 中文入口启动原应用并匹配 JavaFX 标签的显示文字。输入框、表格数据单元格、列表、组合框选项等保留原始内容。图标、日志、窗口标题及部分功能仍可能显示英文。遇到误译或操作不明确时，可切回英文确认。搜索模块、配置批处理时请沿用原英文名称。

[COMPUTED · HIGH] 已查看真实主窗口和项目菜单，并通过 7 项独立控件检查，覆盖语言切换、下拉菜单、控件内部文字、输入值保护、标签复用和术语窗口。未对登录后的全部功能、方法保存或样品处理进行完整验证。

## [KNOWN · HIGH] 还原与排查

- 只想回到英文时，直接运行 `mzmine.exe`。
- 如需移除，关闭中文入口，只移除**这次安装生成**的 `mzmine-ZH.exe`、`app/mzmine-ZH.cfg`、`zh-Hans/zh-ui.jar`。其他已有文件请保留。
- 安装失败时核对是否选中了正确版本的便携版根目录。已有同名文件时先核对来源，不要直接覆盖。
- 反馈翻译问题时请提供英文原文、菜单位置和建议译文。截图请遮挡账号、样品名和未公开数据。

## [KNOWN · HIGH] 从源码构建

[KNOWN · HIGH] 源码包括 [界面显示](ZhView.java)、[安装程序](Install.java)、[控件测试](Probe.java) 和 [构建脚本](build.py)。使用 Python 3.10+、官方 4.12.1 Windows 便携版和 JDK 26，或使用 Eclipse 编译器 3.46.0。运行前将路径替换为本机位置。脚本会在当前项目内重新生成 `zh-ui.jar`。

```powershell
python build.py "D:\mzmine-4.12.1" --test
```

[COMPUTED · HIGH] 本次测试使用下列编译器选项。

```powershell
python build.py "D:\mzmine-4.12.1" --ecj "D:\tools\ecj-3.46.0.jar" --test
```

[COMPUTED · HIGH] 当前发布文件 `zh-ui.jar` 的 SHA-256 为 `4344a72f7921d354bd21e9cb2ad9b2ce61d1b242a975b5a1356697bd0914878f`。
