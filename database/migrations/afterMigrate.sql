-- Runs after every migrate, even when nothing is pending.
WITH valid_punishments AS (SELECT id FROM user_punishments WHERE expiration > NOW()) -- TODO function
DELETE
FROM user_current_punishments
WHERE punishment_id NOT IN (SELECT id FROM valid_punishments);

WITH valid_deathbans AS (SELECT death_id FROM deathbans WHERE expiration > NOW()) -- TODO function
DELETE
FROM current_deathbans
WHERE deathban_id NOT IN (SELECT death_id FROM valid_deathbans);
