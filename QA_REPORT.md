# Ashen Moth Cycle verification record

Version 1.1.0 targets Minecraft Java 1.20.1, Forge 47.4.20, Java 17 and Gradle 8.8. The automated checks use a disposable GameTest world.

| Check | Result |
| --- | --- |
| Java compilation against the mapped Forge classpath | Passed |
| Gradle build | Passed |
| Forge GameTest server | 3 of 3 required tests passed |
| Resource validation | Passed JSON parsing, badge size, sound registration metadata, subtitle and Vorbis decode, plus 2 model and animation reference pairs |
| JAR contents | Passed ZIP integrity, version and byte comparison of all packaged assets |
| Client rendering, audio playback and survival balance | Unverified |
| Live multiplayer, persistence after restart and external mod combinations | Unverified |

## Automated scenarios

- `metamorphosis`
- `unchangedHost`
- `pollination`

Reproduce with `gradle build`, `gradle runGameTestServer` and `python tests/check_assets.py`. See [CONTRIBUTING.md](CONTRIBUTING.md) for the optional asset tools. These checks cover selected events and rule boundaries. They do not measure server throughput or validate a full playthrough.

## Manual test still required

Offer a duplicate flower, then have a second player try another type. Verify neither consumes the item. Complete the set under a low ceiling, clear space and check that one adult emerges.

Use a fresh world and record the actual client, server and mod versions. Repeat after reconnecting, and preserve a private backup before testing a save migration.
