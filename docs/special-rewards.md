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
