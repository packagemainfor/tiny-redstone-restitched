# Tiny Redstone Restitched

A **Fabric** port of [Tiny Redstone](https://github.com/dannydjdk/Tiny-Redstone) by Danny (`dannydjdk`).

Tiny Redstone adds tiny redstone components that can be placed in the world or assembled on Redstone Panels to build extremely compact redstone circuits. Circuits can be copied to blueprints, shared as JSON, dyed, picked up and rotated.

## Credits

- Original mod and all original game logic: [dannydjdk/Tiny-Redstone](https://github.com/dannydjdk/Tiny-Redstone) (GPL-3.0).
- Fabric port and maintenance: TimoTNTman (`packagemainfor`).

Licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE).

## Versions

| Minecraft | Loader | Build |
|---|---|---|
| 1.21.1 | Fabric 0.16.10 + Fabric API | `1.21.1-6.1.6` |

The 26.2 port is in progress and will be published as a separate release when it builds.

## Building

Requires JDK 21 for the 1.21.1 branch.

```sh
./gradlew build
```

The remapped Fabric jar is written to `build/libs/`.

## Playing

1. Craft tiny redstone components and, optionally, a Redstone Panel.
2. Right-click with a component to place it on a panel or in the world.
3. Left-click with a component or the Redstone Wrench to remove it.
4. Right-click with the Redstone Wrench to rotate a circuit; sneak-right-click to pick the whole panel up.
5. Use a Blueprint to save and copy circuits.

For full documentation of the original mod, see the [upstream README](https://github.com/dannydjdk/Tiny-Redstone#readme).
