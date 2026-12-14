# Starfleet Tech (Stage 8)

## New in stage 8 (fixes from your test videos)
- Rebreather now cancels the underwater mining slowdown (and the extra slowdown while swimming).
- Suit Up is now the first mission of chapter 5 (before Engage), and any protective suit completes it
  (Environmental Suit or Ad Astra space suit).
- The Warp Console screen warns when the selected world is hazardous or airless and whether you are protected.
- The Replicator menu now includes white wool (for Ad Astra space suits).
- Fabricator: blueprints for Eureka ship parts (Pilot Station, Antigrav Cells, Gravity Coil, Mass Buffer,
  Mag-Lock Anchor, Thruster Core). Locked blueprints are listed as [locked] with what to scan to unlock them.
- When you respawn, a chat message tells you where you died (coordinates and dimension).
- PDA computer knows about ship parts, wool and locked blueprints.

# Starfleet Tech (Stage 7)

Not compiled or tested by the author. If the GitHub build fails, send the first red error.

## New in stage 7
- Screens: right-click the Fabricator, Replicator or Warp Console to open a screen (list on the left, details
  and an action button on the right). Sneak + right-click still does the quick action with your last selection.
- Dive gear (Fabricator, from the start): Rebreather (head), Oxygen Tank (chest), Fins (feet), Depth Gauge,
  Habitat Module (powered block that refills air within 6 blocks).
- Environmental Suit (4 pieces, Fabricator): needed on Vulcan and Qo'noS (heat), Andoria (cold), Cardassia (toxic).
  Ad Astra space suits also protect. Risa, Bajor, Betazed and Ferenginar are safe.
- Warp landing: each planet gets its own offset, and the ship searches nearby for dry land. Warping back to the
  Ocean World lands near your crash site.
- Crash site: if spawn is on land (OceanCore), no sand islet is built, just the wreck, chest and Fabricator.
- Config: config/starfleet_tech-common.toml (reward multiplier, energy costs, carry radius, hazards on/off).
- Removed the flat "Ocean Crash" world type. Use OceanCore for the ocean world.
- Two new missions: Take a Breath, Suit Up.

## Not in this stage
Planet-specific crystals (planned for the next package).

## Updating the repo
Upload this zip's `src` folder (and gradle.properties) next to build.gradle on GitHub, commit, build.
Delete the old starfleet_tech jar before adding starfleet_tech-0.7.0.jar. Start a NEW world to see everything.
