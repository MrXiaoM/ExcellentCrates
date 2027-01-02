# 简体中文语言包

此语言包基于 ExcellentCrates 7.4.0 在 Paper 26.3、NightCore 2.17.2 和 PacketEvents 2.15.1 下生成的四份默认语言文件，保留配置键、占位符、音效和交互链接。它不覆盖英文文件，也不修改插件的默认语言。

## 安装与切换

1. 停服。将本目录中的 `lang/` 和 `locale/` 复制到 `plugins/ExcellentCrates/`。如果已安装自定义中文译文，请先备份同名文件。
2. 在 `plugins/ExcellentCrates/engine.yml` 的现有 `Plugin` 段设置下列选项，保留该段其他设置：

   ```yaml
   Plugin:
     # 使用独立简体中文语言；不需要修改或删除英文文件。
     Language: zh_cn
   ```

3. 重启服务器。若要切回英文，将 `Plugin.Language` 改为 `en` 并重启。

## 文件

- `lang/lang_zh_cn.yml`：命令、消息、菜单及编辑界面。
- `locale/zh_cn/enums.yml`：独立本地化模块的枚举显示名称。
- `locale/zh_cn/messages.yml`：独立本地化模块的消息。
- `locale/zh_cn/ui.yml`：独立本地化模块的菜单和对话框。

这些文件覆盖默认模块设置下生成的可本地化文字。管理员自行填写的箱子与奖品文案，以及其他插件的显示内容，仍由各自的配置管理。编辑译文时请保留 `%player_name%` 等占位符，以及颜色、音效和交互标签。
