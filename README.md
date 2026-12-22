# Ashen Moth Cycle

Raise a larva, feed it leaves and protect its cocoon for two in-game days before the moth emerges.

[Download the Forge JAR](https://github.com/softlys/ashen-moth-cycle/releases/download/v1.1.0/ashen_moth-1.1.0.jar) · [Java source and tests](src/main/java/dev/softlys/ashen_moth/AshenMoth.java)

![Ashen Moth Cycle art](art/items.gif)

[Technical audit](docs/AUDIT.md) · [Design case](docs/CASE_STUDY.md) · [Test record](QA_REPORT.md) · [Release notes](CHANGELOG.md)

## What's new in 1.1

Only the breeder can feed leaves and pollinate a cocoon. Bring one poppy, one dandelion and one cornflower in any order. Each distinct flower advances development by 16,000 ticks. With all three, hatching is possible at the next one-second check if the adult has room.

## Play

Use **Minecraft Java 1.20.1**, **Forge 47.4.20** and Java 17. Copy the JAR into the mods directory of your Forge profile. For multiplayer install the same version on the server and clients. Try it in a new test world first. This mod runs independently and requires no other gameplay mods. Replace any previous version before launching.

Use a Larval Husk on the ground, then feed the named larva any three leaf blocks by right-clicking it. It becomes a stationary cocoon. After 48,000 world ticks the cocoon turns into a flying adult. The timer uses game time, so sleeping does not skip it. The moth glows at night. Every fifth hatch for a nearby breeder is a rare variant.

The larva and cocoon use a stationary silverfish body. Adults use a bat body. Larvae and cocoons require non-Peaceful difficulty. They have no attack AI. The server stores growth, feed count and breeder on each creature. Killing a larva yields flint, a cocoon drops string and adults drop a Moth Wing. Use a wing for 30 seconds of Slow Falling. Rare adults also drop glowstone dust. Try sky-lit enclosures away from predators. This mod does not change ordinary bats or silverfish.

## Crafting

Use a shapeless recipe on a crafting table. Each line makes one item.

- **Larval Husk** — spider eye + string + oak leaves. Test with `/give @s ashen_moth:larval_husk`.

## Build and verification

Install JDK 17 and Gradle 8.8. From the repository root run

```sh
gradle build
gradle runGameTestServer
```

The first build downloads Forge and the official mappings. The reobfuscated mod is in `build/libs/ashen_moth-1.1.0.jar`. The GameTest server uses the included 5 × 5 fixture. See the QA report for coverage and outstanding playtests.

## Art and sound

The preview above uses the shipped pixel artwork. The editable palette, layer coordinates and three-note score are in [art/source](art/source). The mod loads its finished resources from [src/main/resources](src/main/resources). See the [contribution guide](CONTRIBUTING.md) to regenerate them.
