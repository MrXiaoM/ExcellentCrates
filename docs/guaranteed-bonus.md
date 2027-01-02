# 周期保底

在对应抽奖箱的 YAML 配置中添加 `draw_rules.guaranteed_bonus`，填入该箱子的奖励 ID。例如：

```yaml
draw_rules:
  guaranteed_bonus:
    threshold: 10
    weights:
      rare_reward: 4
      epic_reward: 1
```

达到阈值时，该次抽奖使用独立奖池，不额外增加抽数。未配置箱子默认关闭。保底奖池仍受奖励的可用性限制；若当次没有可用的保底奖品，则继续使用普通池并保留待触发的进度。配置适用于随机开箱，不适用于手选奖励。`guaranteed-bonus-progress.yml` 保存玩家的进度，不要作配置模板覆盖。

箱子占位符：`%crate_guaranteed_bonus_threshold%`、`%crate_guaranteed_bonus_progress%`、`%crate_guaranteed_bonus_remaining%`。后两者需要玩家上下文。PlaceholderAPI 中可写成 `%excellentcrates_crate_guaranteed_bonus_progress:example%`，其中 `example` 是箱子 ID。

## 示例：每十次开箱切换奖池

以下片段合并到对应箱子的定义文件，例如 `plugins/ExcellentCrates/objects/crate/example.yml`。如果已存在 `draw_rules`，请合并其子项，不要重复定义父键。

```yaml
draw_rules:
  guaranteed_bonus:
    threshold: 10  # 每完成 10 次开箱，最后一次改用保底池
    weights:
      rare_reward: 4  # 奖品 ID，不是显示名称；这里是相对权重
      epic_reward: 1  # 两项均可用且每次只发一个奖品时，两者比例为 4:1
```

例如当前进度为 8，正常完成接下来两次开箱时，第一抽使用普通池，第二抽使用保底池，随后进度归零。普通池权重不写在这里。
