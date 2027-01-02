# Special 奖励覆写

在对应奖励的 YAML 中配置：

```yaml
special:
  permission: myserver.crates.vip
  commands:
    - 'say %player_name% 抽中了特别奖励'
  messages:
    - '<gold>你抽中了特别奖励！'
```

只有权限匹配时才采用覆写。省略对应字段会沿用原奖励；空列表表示不发送消息或不执行命令。需要覆写物品时，用 `special.items` 添加与常规 `items` 相同格式的物品配置；省略时仍发放原物品。

## 示例：仅替换命令和消息

这是奖励自己的配置片段，不要放到箱子的 `draw_rules`。把它合并到 `plugins/ExcellentCrates/objects/reward/` 下对应奖励文件：

```yaml
special:
  permission: myserver.crates.vip  # 权限插件给中奖玩家授予此节点
  commands:
    - 'say %player_name% 获得了会员奖励'  # 由控制台执行，不加斜杠
  messages:
    - '<gold>会员奖励已发放！'          # 支持 MiniMessage
  # 没有 items，中奖玩家仍领取原物品；需要覆写时复制常规 items 区块到这里。
```

仅想为会员关闭中奖消息时，使用 `messages: []`。不希望改变原命令时，删除 `commands` 字段，而不是写空列表。
