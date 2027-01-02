# MMOItems 展示预览

安装兼容的 MMOItems、MythicLib 和 NightCore 后，在 ExcellentCrates 的奖励编辑器中选中一个奖励：

1. 例如准备一个 `SWORD:FROST_BLADE` 模板，在 MMOItems 中给该模板配置随机攻击力。这里的 `SWORD` 是类型，`FROST_BLADE` 是模板 ID，替换成你服上的值。
2. 把该物品设为奖励预览图标，并选择 MMOItems 提供器（不要保存为原版物品快照）。开启从图标继承名称和描述，才能看到 MMOItems 自己生成的词条范围。如果使用自定义描述，则显示你填写的说明。
3. 在奖励的发放物品中另行添加同一 MMOItems 模板。预览图标不等于发放配置：预览用 `build(true)`，玩家实际领到的是正常随机生成的物品。

没有安装 MMOItems 时不启用此适配。其他物品库可用 `RewardPreviewAPI.registerItemDisplayProvider` 注册自己的展示构建逻辑：

```java
// providerId 必须与 ItemBridge 为该物品保存的提供器 ID 一致。
rewardPreview.registerItemDisplayProvider(providerId, item -> {
    // 使用此物品库自己的展示构建入口；不要返回实际发奖用的物品。
    return libraryPreview.createDisplayItem(item.getData());
    // 无法解析时返回 null，ExcellentCrates 将回退到原有图标构建。
});
```
