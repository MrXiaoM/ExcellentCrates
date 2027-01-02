# 整箱去重

在对应抽奖箱的 YAML 配置中为随机开箱启用去重：

```yaml
draw_rules:
  unique: true
```

已发放的奖品按玩家及箱子记录。批量开箱不足时只结算可用部分；没有奖品可发放时停止，不扣费。若替代奖励与已发放奖品冲突，本次开箱会在扣费前取消。手选箱不使用此模式。

可用占位符：`%crate_can_win%`；PlaceholderAPI 示例：`%excellentcrates_crate_can_win:example%`。

## 示例：两件奖品收集箱

在 `plugins/ExcellentCrates/objects/crate/collection.yml` 对应的现有配置中合并：

```yaml
draw_rules:
  unique: true  # 仅启用此箱子的随机抽奖去重
```

假设箱子只有 `bronze` 和 `silver`，每次开箱发一个奖品。玩家已经领到 `bronze` 时，剩余候选只有 `silver`；请求批量开 5 次也只结算 1 次。领完 `silver` 后再次开箱不会扣费；菜单可用 `%excellentcrates_crate_can_win:collection%` 显示是否还有候选。其他玩家拥有自己的收集记录。
