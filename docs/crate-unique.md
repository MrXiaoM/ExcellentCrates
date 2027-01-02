# 整箱去重

在对应抽奖箱的 YAML 配置中为随机开箱启用去重：

```yaml
draw_rules:
  unique: true
```

已发放的奖品按玩家及箱子记录。批量开箱不足时只结算可用部分；没有奖品可发放时停止，不扣费。若替代奖励与已发放奖品冲突，本次开箱会在扣费前取消。手选箱不使用此模式。

可用占位符：`%crate_can_win%`；PlaceholderAPI 示例：`%excellentcrates_crate_can_win:example%`。
