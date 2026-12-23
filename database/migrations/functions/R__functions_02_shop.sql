CREATE OR REPLACE FUNCTION get_line_items()
    RETURNS TABLE
            (
                game_mode_name TEXT,
                line_item_name TEXT,
                value_in_cents INTEGER,
                description    TEXT,
                is_plural      BOOLEAN
            )
AS
$$
SELECT game_mode_name, line_item_name, value_in_cents, description, is_plural
FROM line_items
ORDER BY id
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_donation_rank(user_uuid UUID, game_mode_name TEXT)
    RETURNS TEXT AS
$$
WITH cte AS (SELECT COALESCE(SUM(value_in_cents), 0) AS total_value_in_cents
             FROM successful_transactions
                      JOIN line_items ON successful_transactions.line_item_id = line_items.id
             WHERE successful_transactions.user_uuid = get_donation_rank.user_uuid
               AND chat_rank_id IS NOT NULL
               AND line_items.game_mode_name = get_donation_rank.game_mode_name)

SELECT COALESCE((SELECT name
                 FROM line_items
                          JOIN chat_ranks ON line_items.chat_rank_id = chat_ranks.id
                 WHERE user_uuid = get_donation_rank.user_uuid
                   AND value_in_cents <= (SELECT total_value_in_cents FROM cte)
                 ORDER BY value_in_cents DESC
                 LIMIT 1), 'default');
$$
    LANGUAGE sql;

CREATE OR REPLACE PROCEDURE insert_user_free_successful_transaction(user_uuid UUID, game_mode_name TEXT,
                                                                    line_item_name TEXT,
                                                                    user_name TEXT)
AS
$$
WITH cte AS (SELECT id
             FROM line_items
             WHERE line_items.game_mode_name = insert_user_free_successful_transaction.game_mode_name
               AND line_items.line_item_name = insert_user_free_successful_transaction.line_item_name)
INSERT
INTO successful_transactions (user_uuid, line_item_id, line_item_player_name,
                              line_item_quantity, amount_as_cents)
SELECT insert_user_free_successful_transaction.user_uuid,
       id,
       insert_user_free_successful_transaction.user_name,
       1,
       0
FROM cte
WHERE EXISTS(SELECT * FROM cte)
$$
    LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_unsuccessful_transactions(order_ids TEXT[])
    RETURNS TABLE
            (
                order_id TEXT
            )
AS
$$
SELECT order_id
FROM unnest(order_ids) AS order_id
WHERE NOT EXISTS(SELECT 1
                 FROM successful_transactions
                 WHERE square_order_id = order_id)
$$
    LANGUAGE sql;

-- line_item_name is the name the website sells the item under, such as 'hcf-life', because modes share item names.
CREATE OR REPLACE PROCEDURE insert_successful_transaction(order_id TEXT, user_uuid UUID, line_item_name TEXT,
                                                          line_item_player_name TEXT,
                                                          line_item_quantity INTEGER, amount_as_cents INTEGER)
AS
$$
INSERT INTO successful_transactions (square_order_id, user_uuid, line_item_id, line_item_player_name,
                                     line_item_quantity,
                                     amount_as_cents, referrer)
VALUES (order_id, insert_successful_transaction.user_uuid,
        (SELECT id
         FROM line_items
         WHERE line_items.game_mode_name || '-' || line_items.line_item_name =
               insert_successful_transaction.line_item_name),
        insert_successful_transaction.line_item_player_name,
        insert_successful_transaction.line_item_quantity, insert_successful_transaction.amount_as_cents,
        (SELECT referrer FROM user_referrals WHERE user_referrals.user_uuid = insert_successful_transaction.user_uuid))
$$
    LANGUAGE sql;
