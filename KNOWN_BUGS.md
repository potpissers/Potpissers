# Known bugs

Recorded 2026-12-23 from the handoff and test notes for `main` at `26dbaa3`. None of these are fixed yet.

## Check before going live

- **Loot chests with a bad direction:** chests saved again before `a74f9dc` may hold a number as their direction. This can stop the server starting or later loot chests loading. The cause is fixed, but old rows are not. Find them in the real database with:

  ```sql
  SELECT * FROM server_loot_chests WHERE direction ~ '^[0-9]+$';
  ```

## Bugs

- **KOTH claims:** a player whose data has not loaded causes an error when placing some blocks (such as a cobweb), and the block stays permanently.
- **MCSG:** kill rewards are lost if the killer's inventory is full. Possible fix: drop them on the ground.
- **Subclaims, hanging signs:** they say "subclaim created" but protect nothing.
- **Subclaims, plain members:** a plain member can lock others out of an unprotected chest with their own sign.
- **Shulker boxes:** one placed by an outsider during a fight in a faction claim is removed after about a minute, along with its contents.
- **Faction deposit and withdraw:** a number that is too large causes a console error.
- **`/pay`:** extra arguments are ignored and the payment still goes through.
- **Shears:** they use the wrong cooldown timer (`LONG_LOGOUT_TIMER`).
- **Logger death message:** it leaves out the weapon.

## Suspected, not confirmed

- Warped arrow/trident crossbow setting.
- Spectral arrow null check.
- `MAGIC` harming does nothing.

## Left as is

The user decided on 2026-12-23 not to change these. In a faction claim that is not raidable, outsiders can still:

- move items or blocks across the border with hoppers, hopper minecarts and pistons
- break empty item frames and paintings, and rotate framed items
- take or change armor stand gear
- let water, lava, sand or gravel in from outside
