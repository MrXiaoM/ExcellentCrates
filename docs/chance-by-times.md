# Chance By Times

在对应抽奖箱的 YAML 中设置 `draw_rules.chance_by_times`。序号从 1 开始，逗号分隔的多个序号可以共用一组覆写：

```yaml
draw_rules:
  chance_by_times:
    '10,20':
      rare_reward: 4
    '50':
      common_reward: 0
      rare_reward: 10
```

序号按单服、按箱子配置统计。批量抽取时逐次应用；一次开箱若配置了多个奖励，同一次开箱的这些奖励共用一个序号。未配置的奖励沿用原权重，权重 `0` 表示这次不参与抽取。周期保底触发时优先使用保底池。手选箱不使用这项随机规则。

## 示例：一次全服开箱活动

在 `plugins/ExcellentCrates/objects/crate/event.yml` 的现有 `draw_rules` 中合并：

```yaml
draw_rules:
  chance_by_times:
    '10,20':                   # 此服此箱的第 10、20 次开箱共用设置
      event_token: 8           # 相对权重，不代表 8%
    '50':
      common_reward: 0         # 第 50 次关闭此奖品的抽取资格
      event_token: 20          # 其他未列出的奖品保留原权重
```

当前累计 8 次时，如果一笔批量开箱正常完成 3 次，三次分别使用第 9、10、11 次的配置。第 10 次的覆写不锁定某个玩家；谁开到该序号谁使用它。不要把该序号的所有候选权重都设为 0。
