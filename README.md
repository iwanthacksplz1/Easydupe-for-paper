# EasyDupe Paper 1.21.11

A native Paper plugin port targeting Java 21 and the Paper 1.21.11 API.

## Intended trigger

When a piston extends and pushes an End Rod toward a shulker box directly in front of that End Rod, the plugin copies the shulker box's inventory into two dropped shulker-box items and removes the original block.

The plugin uses the piston-extension event rather than scanning dropped items every tick.

## Important compatibility note

Minecraft/Paper may reject a piston extension before firing `BlockPistonExtendEvent` if the shulker box itself makes the piston movement invalid. This implementation can only react when Paper fires the event and includes the End Rod in the moved-block list. Test it on a backup world first. If the server rejects the piston move before the event, a lower-level NMS or packet/physics integration would be needed to reproduce the Fabric mod's exact collision hook.

## Build

Run the included GitHub Actions workflow (`Actions` -> `Build EasyDupe Paper` -> `Run workflow`). Download the generated artifact and place the JAR in `plugins/`.

## Config

`plugins/EasyDupe/config.yml`:

```yaml
enabled: true
```
