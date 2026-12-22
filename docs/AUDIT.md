# Ashen Moth Cycle technical audit

## Gameplay and balance

The original two-day wait had no active alternative. A three-bit pollen record on the cocoon prevents repeat flower payments. Guarding missing or mismatched owner records prevents invalid UUID reads and feeding another player's creature.

## Performance and compatibility

The server checks maturity once per second while loaded. A vanilla silverfish and bat supply the bodies, movement and existing animations. Custom particles and item art identify the lifecycle. No separate mob skin is bundled.

## Presentation

Each of the 2 registered item models has a four-frame 16 × 16 texture strip with its own local resource path. A synthesized Vorbis cue has an English subtitle. Existing Minecraft animations, particle types and entity or block renderers are retained where applicable. There is no custom screen, entity model or replacement block skin. Gameplay feedback uses Minecraft's existing display and effects.

## Remaining risk

Offer a duplicate flower, then have a second player try another type. Verify neither consumes the item. Complete the set under a low ceiling, clear space and check that one adult emerges.

See the [verification record](../QA_REPORT.md) before treating the release as playtested. No frame-rate, tick-time or large-server benchmarks have been collected.
