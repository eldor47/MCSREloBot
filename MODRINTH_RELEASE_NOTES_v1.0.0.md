# MCSREloBot v1.0.0

Initial release! MCSR Ranked stats in your Minecraft server chat — no API key required.

## Commands

- **`/elo [username]`** or **`+elo`** in chat - Elo, season peak, rank + division (e.g. Emerald II), leaderboard rank, W/L + win rate, matches, pb, average completion, forfeit rate
- **`/pb [username]`** or **`+pb`** - Season, all-time, and casual personal bests
- **`/today [username]`** or **`+today`** - Today's ranked session: W/L, net elo change, matches, best completion
- **`/mcsrelo reload`** - Reload config (admin)

Username defaults to the sender's Minecraft name. Online players tab-complete.

```
Player: +elo Feinberg
[MCSR] Feinberg Elo: 2294 (Peak 2319) • Netherite (#13) • W/L 224/126 (64.0%) • 354 Matches • 6:08 pb (9:24.0 avg) • 1.1% FF Rate
```

## Highlights

- **Twitch-bot style** - `+elo` works in normal chat and the response is broadcast to everyone (both configurable: `chat-prefix`, `chat-aliases-enabled`, `broadcast`)
- **API-friendly** - Per-player cooldown (`cooldown-seconds`) plus response caching (`cache-seconds`) keep usage far below the MCSR Ranked limit of 500 requests / 10 minutes; all HTTP runs off the main thread
- **Configurable everything** - All message templates, colors, and the `/today` timezone are editable in `config.yml`
- **LuckPerms-ready** - Permission tree with per-command nodes (`mcsrelobot.elo` / `.pb` / `.today`, default on), `mcsrelobot.bypass.cooldown`, and `mcsrelobot.admin`

## Compatibility

- Java 21+
- Paper/Spigot/Purpur, Minecraft **1.20 → 26.2** (single jar, `api-version: '1.20'`)
