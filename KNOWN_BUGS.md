# Known bugs

Recorded 2026-12-23 from the handoff and test notes for `main` at `26dbaa3`. None of these are fixed yet.

## Check before going live

- **Loot chests with a bad direction:** chests saved again before `a74f9dc` may hold a number as their direction. This can stop the server starting or later loot chests loading. The cause is fixed, but old rows are not. Find them in the real database with:

  ```sql
  SELECT * FROM server_loot_chests WHERE direction ~ '^[0-9]+$';
  ```

## Bugs

- **KOTH claims:** a player whose data has not loaded causes an error when placing some blocks (such as a cobweb), and the block stays permanently.
- **Subclaims, hanging signs:** they say "subclaim created" but protect nothing.
- **Subclaims, plain members:** a plain member can lock others out of an unprotected chest with their own sign.
- **Shulker boxes:** one placed by an outsider during a fight in a faction claim is removed after about a minute, along with its contents.
- **GrimAC with ViaVersion:** on hub, cubecore and kollusion, GrimAC reports at startup that ViaVersion's `fix-1_21-placement-rotation` option (in `servers/shared/ViaVersions/config.yml`) can cause false positives and bypasses, and that ViaBackwards is unsupported on 1.21.2+.
- **Red shulker boxes:** unlike the other colours, they are not in the list of blocks that can be placed during an event (`DEFAULT_EVENT_PLACEABLE_BLOCKS`).
- **Faction deposit and withdraw:** a number that is too large causes a console error.
- **`/pay`:** extra arguments are ignored and the payment still goes through.
- **Shears:** they use the wrong cooldown timer (`LONG_LOGOUT_TIMER`).
- **Logger death message:** it leaves out the weapon.
- **Party duels and spawn:** a party's spawn check gives the opposite answer to a player's, so a party fully in spawn is treated as out of spawn (`AbstractPartyData.isInSpawn`). Found by reading the code, not tried.
- **Dequeue with several duel requests out:** only one of the players is told the request was revoked (`AbstractData.handleQueueCancel` empties the list while looping over it). Found by reading the code, not tried.

## Website live updates

Found while running the website locally.

- **Live chat messages** have no timestamp, and live deaths have none either.
- **New players** do not appear live: the game servers call `insert_user_referral`, which sends no notification.
- **Shop list:** the page throws one console error per item (`donate-username` in `index-content-side-title.gohtml`).

## Database and website

Found while moving the database to migrations. The first four were confirmed on a test database, the rest by reading the code.

- **Party leader transfer:** `handle_update_party_leader` fails with a duplicate leader error, so leadership is not passed on.
- **Buying a revive with lives:** `handle_insert_revive_return_result_in_cents_if_successful` fails when more than one server exists, because it does not filter by server. It also refuses a player with exactly enough lives.
- **KOTH active check:** `get_is_koth_active` says yes for every server when any server has an active KOTH, which halves the revive cost.
- **Faction leaders:** the `one_leader_per_faction` index checks rank 4, but leader is 3, so two leaders are allowed.
- **KOTH movement toggle:** `toggle_active_koth_is_movement_restricted_return_result` compares a KOTH's id with a server KOTH's id.
- **Website lists:** the newest KOTHs and supply drops are sorted oldest first, and `get_14_newest_network_koths` returns the world and cap message in each other's columns.
- **Bandit notifications:** `handle_insert_bandit` never sends its notification.
- **Payment webhook (`web/init-orders.go`):** it reads the item and player from `ItemType` instead of `Name`, reads the order from the wrong request, and accepts any request if `SQUARE_ACCESS_TOKEN` is empty. Do not take real payments until it is fixed and tested.

## Seen while smoke testing the package reorganization

Both also happen with the jars built from `main` before the reorganization.

- **Mobs targeting players:** on a second start of MineZ, `ClaimListeners.onMobSelect` threw a `NullPointerException` reading `currentClaim` when a mob targeted a player with no cached data.
- **`/mzspawn`:** on a second start of MineZ and Kollusion it threw "THE METHOD CLEARLY SAYS NON NULL!", because `get_random_kollusion_spawn` returned no row.

## Seen while moving the plugins to jOOQ

- **Party relations:** `get_party_relations` returns no name, so ally and enemy lists in `/p who` show "?'s party" and leave out parties with nobody online (`PartyWho`). Found by reading the code, not tried.
- **Arena claims:** `upsert_server_arena_return_id` fails with a duplicate key error when the arena is already claimed on that server. Seen on a test database.
- **Kit cooldowns:** `KitsCommands` reads the last use time as local time and then treats it as New York time, so the cooldown is off on a machine in another time zone. Found by reading the code, not tried.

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
