# Luxe's Giveaway Mod (Fabric 1.21.11)

Client-side Fabric mod prototype for Twitch/YouTube stream-chat giveaways on DonutSMP.

## Features in this source build
- Client-only Fabric entrypoint; no custom packets and no server-side mod.
- Press **O** to open Luxe's Giveaway Mod.
- Configurable keyword, DonutSMP money prize text, and entry duration.
- Twitch anonymous read-only IRC chat connection (channel name only).
- Best-effort YouTube public live-chat reader using a channel URL or `@handle` (no API key). YouTube changes its undocumented page/Innertube protocol, so this may stop working without a mod update.
- Local winner announcement in your own Minecraft chat. It does **not** send a message to the DonutSMP server and does **not** transfer money.
- Draggable chat and giveaway HUD panels via the Edit HUD screen.
- Config saved to `.minecraft/config/luxes-giveaway.json`.

## Important limitations in this initial prototype
- The giveaway game selector currently chooses a random mode from Classic Draw, Last Entrant, and Lucky Pick. Classic and Lucky Pick use a random winner; Last Entrant chooses the latest entrant. This is a simple starter set, not a minigame framework.
- The GUI is a functional first pass and does not yet reproduce every color/theme control from the screenshot.
- YouTube is unofficial and best-effort. It requires an active public livestream with chat enabled; members-only/private/replay chat may not work.
- Twitch anonymous chat access can be rate-limited by Twitch. The client only reads public chat; it does not send chat messages.
- A prize is a DonutSMP money amount written in the GUI. The mod cannot safely/legitimately automate an in-game economy transfer; pay the winner yourself using the server's allowed command.

## Build
Requires JDK 21. From this folder run:

```bash
./gradlew build
```

The distributable jar will be in `build/libs/` (the jar without `-sources` or `-dev`). Install it in `.minecraft/mods` alongside Fabric API for Minecraft 1.21.11.

## Build without installing Java/Gradle on your PC
1. Upload this project folder to a new GitHub repository.
2. Open the repository and choose **Code → Codespaces → Create codespace on main**. The included `.devcontainer` installs Java 21 and Gradle automatically and builds the project.
3. Alternatively, open the repository's **Actions** tab and run **Build mod**. When it finishes, download the `luxes-giveaway-mod-1.21.11` artifact. This also builds on GitHub's computer, not yours.
