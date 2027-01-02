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
