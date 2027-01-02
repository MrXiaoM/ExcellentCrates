# Force Mass Open

管理员使用 `/crate force-mass-open <箱子ID> <数量> <在线玩家>`。控制台可直接执行；玩家需要箱子根命令权限以及 `excellentcrates.crates.command.force-mass-open`。如果修改过主命令别名，请替换示例中的 `crate`。

```text
# 控制台：为在线玩家 Alex 免费批量开启 example 箱子 5 次。
crate force-mass-open example 5 Alex
# 游戏内：相同操作，跳过开箱动画。
/crate force-mass-open example 5 Alex
```

数量参数允许 1 至 100，实际批量结算仍受当前插件批量上限及奖励规则约束。反馈显示成功发放的奖励条数，不保证与请求的开箱次数相同，例如每次开箱发两份奖励时可能得到更多奖励。原有 `open` 命令的行为不变。
