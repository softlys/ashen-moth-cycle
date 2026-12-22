# Ashen Moth Cycle

**Creature lifecycle** · Independent portfolio project · [Repository](https://github.com/softlys/ashen-moth-cycle)

Raise a larva, feed it leaves and protect its cocoon for two in-game days before the moth emerges.

![Asset preview](../art/items.gif)

*Preview of the mod artwork. A gameplay capture is still pending.*

## Role and design

Project scope covers gameplay design, server-side implementation, resource production and regression testing. This is a personal project with no employment or production deployment claim.

Only the breeder can feed leaves and pollinate a cocoon. Bring one poppy, one dandelion and one cornflower in any order. Each distinct flower advances development by 16,000 ticks. With all three, hatching is possible at the next one-second check if the adult has room.

## Engineering decision

The original two-day wait had no active alternative. A three-bit pollen record on the cocoon prevents repeat flower payments. Guarding missing or mismatched owner records prevents invalid UUID reads and feeding another player's creature.

The implementation targets Minecraft Java 1.20.1 with Java 17, Forge 47.4.20, Gradle 8.8 and the GameTest framework. See [the implementation and tests](../src/main/java/dev/softlys/ashen_moth/AshenMoth.java) for the exact rules.

## Evidence

The Forge GameTest server passed all three required tests. See [QA_REPORT.md](../QA_REPORT.md) for what was checked, and [the audit](AUDIT.md) for constraints and follow-up work.
