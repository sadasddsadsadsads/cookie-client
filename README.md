# cookie-client

## Paper server markers

This project builds two JARs for Minecraft 1.21.11 and Java 21:

- `cookie-client-1.0.0.jar`: Fabric client mod. Install it, Fabric Loader, and Fabric API on each client that should see markers.
- `cookieclient-paper-1.0.0.jar`: Paper server plugin. Install it in the server's `plugins` folder and restart the server.

The plugin scans only loaded chunks within three chunks of each connected Cookie Client user. It reports underground block entities, storage, redstone, and custom block targets. Custom targets are selected per client with **Right Shift → Block ESP → right-click → Configure block list → Browse all blocks**; selecting a block sends that target to the Paper plugin. Markers appear in the client HUD and world view.

The server scan interval, radius, depth below the surface, and marker limit are configurable in `plugins/CookieClientBridge/config.yml`. Defaults are 60 ticks, 3 chunks, 128 blocks, and 64 markers per player. The client mod is required for the in-world GUI; the server plugin does not bypass protections on other servers.
