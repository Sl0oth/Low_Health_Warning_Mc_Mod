# 1.3.1

- Adjust the center warning in Title and Both modes from 50% to 300% in 10% steps on Fabric and Forge. Preview shows the new size before you save.
- Existing settings keep the original title size at 100%. Long messages still shrink to fit, and the overlay stays the same size.

# 1.3.0

- Add "% of max health": read the threshold as a percentage of maximum health, for lifesteal servers and modpacks that change it. Off by default.
- Fabric no longer requires Fabric Language Kotlin.
- A malformed config is moved to `lowhealth_config.broken.json` once, instead of adding a new backup on every launch.
- Fabric hover help is now in the language file, so it can be translated.

# 1.2.3

- Explain settings, sliders, sound controls, and preview navigation with hover descriptions.
- Add a searchable, scrollable sound picker with every loaded Minecraft sound, including resource-pack and mod sounds.
- Use a compact dark list with mouse-wheel scrolling, a draggable scrollbar, and fixed search and preview controls.
- Apply the same dark panels, flat controls, and blue highlights across settings, sound selection, and warning preview.
- Display readable sound names such as Bee Sting and Cave Ambience, with search by name or sound ID.
- Preview and stop the selected sound, then apply it to the settings draft.
- Save the selected sound for warning playback; retain the original pling for old settings or unavailable sounds.

# 1.2.2

- Stable release packaging with consistent 1.2.2 version metadata.
- Improved automated compatibility tests: wait for game-mode changes, handle slower world loading, and fix Forge graphics setup on Linux CI.
- Gameplay and saved settings are unchanged from 1.2.1.

# 1.2.1-rc.1

- Restore the published 1.2.0 settings, preview, sound controls, absorption option, Creative option, and H shortcut to the available source.
- Preview unsaved settings without changing health or saved configuration; retain the draft when returning or resizing.
- Keep Done, Cancel, Escape, and Reset consistent. Show save failures and back up malformed configuration files.
- Accept both section-sign and ampersand formatting codes; fit long warning messages within the screen.
- Share five Fabric artifacts across all 23 published Fabric targets from 1.20 through 26.2, plus a Forge 1.8.9 artifact; gate every group on packaged client audits for every listed version.
- Restore the Forge Mods-menu Config entry and verify its button controls, input, preview, sound, and live warning behavior.
- Give 1.20/1.20.1 settings and previews a readable dim background.
- Add reproducible dependency pins, SHA-256 manifests, isolated runtime tests, screenshots, and a CI matrix.

Release candidate only; not published. All 24 published Minecraft/loader targets are covered. Multiplayer and arbitrary mod packs have not been separately certified.
