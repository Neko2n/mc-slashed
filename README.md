# Minecraft Mod - Slashed

A multiloader (Fabric + NeoForge) Minecraft mod that brings variety to vanilla's combat through various new weapon types.

## License

Slashed is **All Rights Reserved**, with some exceptions. See [LICENSE](LICENSE) for the full terms.

I'll generally allow derivative works (ports, modified jars for modpacks, etc.) if you just ask for and receive explicit permission. Contact me on Discord @<code>nekotune</code> or through email <code>nekotune2n@gmail.com</code>

## Overview

Slashed - Minecraft Mod

WIP

## DEV

### ~~Feature 1 - Crit Criteria~~

### ~~Feature 2 - Light Weapons 1.8 Combat~~

### Feature 3 - Dagger

Tasks
- Add a "Black Shard" item, found rarely in nether fortress chests
~~- Add a "Dagger" item, crafted from putting a Black Shard on top of a Blaze Rod~~
~~- Create datagen system for item models, tags, recipes, etc.~~
- Add a "Combo" enchantment for the Dagger, which increases your heat gain per hit and increases the damage scaling received from heat. Exclusive with blitz.
- Give the Dagger compatibility with sharpness, looting, unbreaking, smite, bane of arthropods, and fire aspect
- Add a "Blitz" enchantment for the Dagger, which gives you a movement speed and swing speed boost scaling with your heat. Exclusive with combo.

### ~~Feature 4 - Two-handed Items~~

### ~~Feature 5 - Blade Weapons~~

Tasks
- Remove the vanilla sweeping edge SFX and VFX to prevent overlap

### Feature 6 - Heavy Weapons

Tasks
- ~~When an item is marked as HEAVY, delay attack/destroy to mouseRelease~~
- ~~Make mouseDown begin charging, and stop charging on mouseRelease~~
- ~~Charge goes from 0% to 100% in the same time it would take for the item's attack cooldown to refill from empty~~
- ~~Charge goes from 100% to 200% slightly faster~~
- ~~Scale attack knockback with charge level, mapping to charge level identically to how it maps to attack cooldown for regular items.~~
- Being over 60% charge makes attacks spawn a vertical AoE, just like sweeping edge but without slash particles. The AoE gets wider horizontally as your charge increases.
- Swinging plays a deep, low-pitched swoosh noise that's louder and lower-pitched the more you charged up and combines with another "juicier" sound above 60% charge
- ~~Restrict critting with heavy weapons to require 200% charge~~
- Landing a crit with a heavy weapon plays a subtle "crunch" sound on top of the regular crit sound
- ~~Knockback is doubled when you crit~~
- Swinging spawns an "arc" particle that follows the intended arc of your swing. Swinging above the crit threshold uses a chunkier, more intense arc particle.

### ~~Feature 7 - Heavy Mining~~

### ~~Feature 8 - Dual Wielding~~

- Having two blockable weapons blocks with both at once, with halved block strength drain

### Feature 9 - HOLD-type Attacks

- Add an attack type which allows you to hold down click to continuously attack, playing a looping swing effect.
- Functionally identical to a SPAM-type attack that allows you to hold to automatically attack. Only difference is that the swing sounds work differently.

### Feature 10 - Chainsaw & Drill

- Add the drill; pickaxe + shovel item that mines like vanilla, and progressively mines in a larger area the longer you hold it down
- Add the chainsaw; axe item that mines like vanilla

### Feature 11 - Fist Weapon Type & Default Weapon Type

- Add a fist weapon type which uses spam attacks and punches as its animation
- Add a default weapon type setting to the config which allows you to assign a weapon type to all items that don't have a weapon type, including your empty hands

### Feature 12 - Resource-driven Poses

- Make poses registry-based
- Assign poses to weapon types through resource files

### Feature 13 - Animations

Tasks
- Unique first-person animation for holding two-handed items
- Unique first-person animation for swinging two-handed items
- Unique third-person animation for holding two-handed items
- Unique third-person animation for swinging two-handed items
- Unique third-person animation for blocking with BLADE-type items
- Unique third-person animation for blocking with two-handed BLADE-type items
- Unique first-person animation for charging HEAVY-type items
- Unique first-person animation for swinging HEAVY-type items
- Unique third-person animation for charging HEAVY-type items
- Unique third-person animation for swinging HEAVY-type items
- Unique first-person animation for charging two-handed HEAVY-type items
- Unique first-person animation for swinging two-handed HEAVY-type items
- Unique third-person animation for charging two-handed HEAVY-type items
- Unique third-person animation for swinging two-handed HEAVY-type items
- Unique first-person animation for swinging LIGHT-type items (slashes instead of smacking downward, and alternates directions if done in rapid succession)
- Unique third-person animation for swinging LIGHT-type items (slashes instead of smacking downward, and alternates directions if done in rapid succession)
- Unique first-person animation for holding BLADE-type items (tilted sideways)
- ~~Unique first-person animation for swinging BLADE-type items (slashes instead of smacking downward, and alternates directions if done in rapid succession)~~
- Unique third-person animation for swinging BLADE-type items (slashes instead of smacking downward, and alternates directions if done in rapid succession)
- ~~Unique first-person animation for swinging POLEARM-type items (stabs forward)~~
- Unique third-person animation for swinging POLEARM-type items (stabs forward)
- Unique first-person animation for swinging two-handed POLEARM-type items (stabs forward)
- Unique third-person animation for swinging two-handed POLEARM-type items (stabs forward)
- Client config toggles for custom third-person animations
- Client config toggles for custom first-person animations

### Compatibility
- Ensure compatibility with EMF/ETF
- Ensure compatibility with Sodium
- Ensure compatibility with Veil
- Ensure compatibility with PlayerAnimator
- Ensure compatibility with the FirstPersonAnimations mod
- Ensure compatibility with Create Aeronautics (Flywheel)
- Document Hold My Items (HMI) and Punchy! as incompatible in the README

### Polish

- Add arrows to the deflectable_projectiles entity tag
- Unique attack particle and animations for tridents
- ~~Unique "stab" attack particle for polearms~~
- ~~Remove the extra durability loss from attacking with digging tools~~

### Bugs

- Fix persistent destruction trapping you in the "ack" state when using destruction actions
- Give persistent destruction a little bit of leeway on the server for allowing you to break blocks to avoid small timing differences causing rollbacks
