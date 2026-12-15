<p align="center">
  <img src="docs/images/banner.jpg" alt="uxmMOTD: your server, at its best in the list" width="100%">
</p>

<p align="center">
  <a href="https://github.com/UXPLIMA/uxm-motd/releases/latest"><img alt="Release" src="https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2FUXPLIMA%2Fuxm-motd%2Fmain%2F.release-please-manifest.json&query=%24%5B%27.%27%5D&label=release&prefix=v&color=4c9a2a"></a>
  <a href="https://github.com/UXPLIMA/uxm-motd/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/UXPLIMA/uxm-motd/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Paper | Folia 26.3+ | Velocity" src="https://img.shields.io/badge/Paper%20%7C%20Folia-26.3%2B%20%7C%20Velocity-62b47a">
  <img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue">
</p>

**uxmMOTD** is the server list entry of a Paper server or a Velocity proxy: the two description lines, the
hover list on the player count, the icon, the numbers and the version text, plus a maintenance switch that
closes the server. Lines are MiniMessage with colour roles from one theme, and every message is a plain file in
seven languages.

One jar per platform, nothing else required.

**[Download](https://github.com/UXPLIMA/uxm-motd/releases/latest)** ·
**[Manual](https://docs.uxplima.com/minecraft/plugins/uxmmotd)** ·
**[Report a bug](https://github.com/UXPLIMA/uxm-motd/issues)**

## What it does

### The entry

<img src="docs/images/list.jpg" alt="A server list entry with two centred gradient lines, an icon, and the hover list on the player count" width="100%">

Write as many entries as you like and let them rotate in order or at random, each with its own icon.
`<center>` measures a line in font pixels and puts it in the middle of the box, because counting characters
looks wrong in a font where `i` is two pixels and `M` is six. The hover list shows when the cursor rests on the
player count, and `<online>` and `<max>` fill in the numbers. The count can be real, fixed, or always one
short of full.

### Maintenance

<img src="docs/images/maintenance.jpg" alt="The same entry in maintenance: UXM Network, Maintenance, Back shortly" width="100%">

`/uxmmotd maintenance on` switches the list to its own entry, hover and icon, and turns away every player who
is not exempt by UUID or name. The switch survives a restart.

### Paper or Velocity

On one server, put the Paper jar on it. On a network, put the Velocity jar on the proxy: the proxy answers the
ping, so the servers behind it need nothing.

## Install

Download `uxmMOTD-paper-<version>.jar` or `uxmMOTD-velocity-<version>.jar` from the
[latest release](https://github.com/UXPLIMA/uxm-motd/releases/latest), check it against `SHA256SUMS`, put it in
`plugins/` and start the server or the proxy. Paper or Folia 26.3 or later, or Velocity; Java 25.
More in [the manual](https://docs.uxplima.com/minecraft/plugins/uxmmotd).

## Build

```sh
./gradlew build                      # format check, static analysis, both shaded jars and their check
./gradlew :uxmMOTD-paper:runServer   # a local Paper server with the plugin
```

More in [docs/README.md](docs/README.md). Every picture on this page was taken in game on a test server.

By [UXPLIMA](https://github.com/UXPLIMA) · GPL-3.0
