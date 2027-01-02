# Unique Price List

在对应抽奖箱的 YAML 中开启整箱去重并指定币种及阶梯价格：

```yaml
draw_rules:
  unique: true
  unique_price_list:
    currency: 'playerpoints'
    prices:
      '1': 10
      '2': 20
      '3': 30
```

可使用 `key:<虚拟钥匙ID>`、`playerpoints`、`vault`、`excellenteconomy_<币种ID>`，或 NightCore 的 `EconomyBridge` 已登记的其他货币 ID。第 1 档必填，未设的档位使用第 1 档价格。仅对随机去重箱生效，启用后取代原费用选择；免费开箱不扣费。批量开箱在扣款前会显示合计金额，币种不支持小数时必须配置整数。

下一次价格：`%crate_unique_price%`，PlaceholderAPI 示例：`%excellentcrates_crate_unique_price:example%`。

## 示例：用虚拟钥匙或经济币结算

在 `plugins/ExcellentCrates/objects/crate/collection.yml` 合并以下片段。一个箱子的价格表只选择一个币种：

```yaml
draw_rules:
  unique: true
  unique_price_list:
    currency: 'key:collection_key'  # 已创建且标记为虚拟的钥匙 ID
    # 其他可选值：'playerpoints'、'vault'、'excellenteconomy_gems'
    prices:
      '1': 1  # 已收集 0 件时的费用，也是未配置档位的回退值
      '2': 2  # 已收集 1 件时的费用
      '3': 4  # 已收集 2 件时的费用
```

假设每次只发一个奖品，玩家已经收集 1 件且还有至少 2 件可抽，批量开 2 次会显示 `2 + 4 = 6` 把钥匙的总价。换成经济货币时，把 `gems` 替换为实际币种 ID；若提供器不存在，交易不会自动换其他币种。确认前可以用 `%excellentcrates_crate_unique_price:collection%` 展示下一次的单独价格。
