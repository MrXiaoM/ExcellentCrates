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
