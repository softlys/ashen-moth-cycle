# Working on Ashen Moth Cycle

Build with Java 17 and Gradle 8.8. The development environment targets Forge 47.4.20 and Minecraft Java 1.20.1. Run these commands from the repository root in a disposable development world.

```sh
gradle build
gradle runGameTestServer
```

Add a regression test next to the existing GameTests when changing a gameplay rule. Keep authoritative state on the server. Check both players' perspectives when ownership, rewards or combat can affect someone else. The release checklist is in [QA_REPORT.md](QA_REPORT.md).

## Editing the art

Install Python 3.10 or later, Pillow and an FFmpeg build with libvorbis. Use the FFMPEG environment variable for a custom executable path. The Python and media tools are optional for playing and for building with the checked-in assets.

Edit the palette and ordered drawing commands in [score.json](art/source/score.json). Coordinates use a 16 by 16 grid. The first number after a shape selects a palette entry. The letters p, l, r and o draw a polygon, line, rectangle and ellipse. Notes are frequencies in hertz.

```sh
python art/source/render.py
python tests/check_assets.py
```

Review the badge and preview, then check item rendering, sounds and subtitles in the client. Include the editable sources with any generated assets. Submit a minimal reproduction, expected behavior, observed behavior and test results. Remove player information and local paths from logs.
