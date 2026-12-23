-- Removes expired punishments and deathbans from the "current" tables every minute.
CREATE EXTENSION IF NOT EXISTS pg_cron WITH SCHEMA pg_catalog;

SELECT cron.schedule('delete-expired', '* * * * *', $job$
    DELETE
    FROM user_current_punishments
    WHERE punishment_id NOT IN (SELECT id FROM user_punishments WHERE expiration > NOW());

    DELETE
    FROM current_deathbans
    WHERE deathban_id NOT IN (SELECT death_id FROM deathbans WHERE expiration > NOW());
$job$);
