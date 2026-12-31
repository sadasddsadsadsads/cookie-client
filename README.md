# cookie-client

## Paper server markers

This project builds two JARs for Minecraft 1.21.11 and Java 21:

- `cookie-client-1.0.0.jar`: Fabric client mod. Install it, Fabric Loader, and Fabric API on each client that should see markers.
- `cookieclient-paper-1.0.0.jar`: Paper server plugin. Install it in the server's `plugins` folder and restart the server.

The plugin scans only loaded chunks within three chunks of each connected Cookie Client user. It can report underground block entities, storage, redstone, selected custom blocks, portals, beds/respawn anchors, beacons, recent underground edits, player-build estimates, and possible cavities. These are server-authorized signals; the client cannot scan servers that have not installed the plugin.

Sus chunks use a large red cookie marker, Prime chunks use a green square, and redstone chunks use a blue voxel marker. Other signal types have distinct marker shapes and colors. A Sus marker appears when the scan finds an underground block entity, redstone, or a selected custom block. Scores and base signals are heuristics, not probabilities: natural caves can trigger cavity signals, and structures can trigger other signals. Player-build and recent-activity estimates are based on underground block place/break events observed since the plugin started and expire after the configured activity window; they do not identify a builder or persist across restarts. Custom targets are selected per client through the Block ESP settings; selecting a block sends that target to the Paper plugin. Markers appear in the client HUD and world view.

Press **Right Shift** to open the dashboard. Choose a category on the left and click a module to toggle it. Use **Search** to filter modules across categories by name or description. The client also includes dropped-item labels, saved local-world waypoint pins, HUD readouts, and informational PvP practice coaches. Totem Status only reports carried totems, and Vanilla Target Distance reports the current vanilla crosshair target distance; neither changes combat behavior. The coaches do not automate attacks or item placement. For custom blocks, open **Find**, right-click **Block ESP**, then choose **Configure block list → Browse all blocks**.

The server scan interval, radius, depth below the surface, Sus/Prime thresholds, marker limit, player-build threshold, cavity threshold, and recent-activity window are configurable in `plugins/CookieClientBridge/config.yml`. Defaults are 60 ticks, 3 chunks, 128 blocks, 1 Sus block entity, 20 Prime block entities, 64 markers per player, 24 net underground edits for a player-build estimate, 128 underground air blocks for a cavity heuristic, and 600 seconds for activity. Install the Paper plugin on the server and the matching Fabric mod on clients; both must use protocol version 3.
