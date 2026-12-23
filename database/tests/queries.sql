-- Run against a migrated database: psql -v ON_ERROR_STOP=1 -f tests/queries.sql
-- Every test rolls back, so it leaves no data behind.
\set a '''00000000-0000-0000-0000-00000000000a'''
\set b '''00000000-0000-0000-0000-00000000000b'''

\echo purchase is recorded for the right mode
BEGIN;
CALL insert_successful_transaction('order-1', :a, 'hcf-life', 'Alice', 2, 800);
CALL insert_successful_transaction('order-2', :a, 'mz-life', 'Alice', 1, 400);
DO $$ BEGIN
    ASSERT (SELECT array_agg(line_item_id ORDER BY square_order_id) FROM successful_transactions
            WHERE square_order_id IN ('order-1', 'order-2')) = '{0,5}';
END $$;
ROLLBACK;

\echo donor gets the rank they paid for, in that mode only
BEGIN;
CALL insert_user_free_successful_transaction(:a, 'hcf', 'gold rank', 'Alice');
CALL insert_user_free_successful_transaction(:b, 'hcf', 'life', 'Bob');
DO $$ BEGIN
    ASSERT get_donation_rank('00000000-0000-0000-0000-00000000000a', 'hcf') = 'gold';
    ASSERT get_donation_rank('00000000-0000-0000-0000-00000000000a', 'mz') = 'default';
    ASSERT get_donation_rank('00000000-0000-0000-0000-00000000000b', 'hcf') = 'default';
END $$;
ROLLBACK;

\echo chat prefix changes for one player only
BEGIN;
INSERT INTO user_data (user_uuid, current_java_chat_prefix_id) VALUES (:a, NULL), (:b, 9);
INSERT INTO user_unlocked_chat_prefixes VALUES (7, :a);
DO $$
DECLARE a UUID := '00000000-0000-0000-0000-00000000000a'; b UUID := '00000000-0000-0000-0000-00000000000b';
BEGIN
    ASSERT toggle_chat_prefix_returning_is_null_if_successful(a, 7) = FALSE;
    ASSERT get_nullable_user_chat_prefix_id(a) = 7;
    ASSERT get_nullable_user_chat_prefix_id(b) = 9;
    ASSERT toggle_chat_prefix_returning_is_null_if_successful(a, 7) = TRUE;
    ASSERT toggle_chat_prefix_returning_is_null_if_successful(b, 7) IS NULL, 'not unlocked';
    ASSERT get_nullable_user_chat_prefix_id(b) = 9;
END $$;
ROLLBACK;

\echo newest players come first
BEGIN;
INSERT INTO user_referrals (user_uuid, timestamp)
SELECT gen_random_uuid(), '2100-01-01'::TIMESTAMPTZ + n * INTERVAL '1 day' FROM generate_series(1, 12) n;
DO $$ BEGIN
    ASSERT (SELECT array_agg("timestamp"::DATE) FROM get_10_newest_players()) =
           (SELECT array_agg('2100-01-01'::DATE + n ORDER BY n DESC) FROM generate_series(3, 12) n);
    ASSERT (SELECT MAX(row_number) FROM get_10_newest_players()) = (SELECT COUNT(*) FROM user_referrals);
END $$;
ROLLBACK;

\echo missed orders are found after a free item was given
BEGIN;
CALL insert_user_free_successful_transaction(:b, 'hcf', 'life', 'Bob');
INSERT INTO successful_transactions (square_order_id, user_uuid, line_item_id, line_item_player_name,
                                     line_item_quantity, amount_as_cents)
VALUES ('order-1', :a, 0, 'Alice', 1, 400);
DO $$ BEGIN
    ASSERT (SELECT array_agg(order_id) FROM get_unsuccessful_transactions('{order-1,order-2}')) = '{order-2}';
END $$;
ROLLBACK;

\echo unknown lookup ids are refused
BEGIN;
DO $$ BEGIN
    INSERT INTO current_parties_members VALUES (gen_random_uuid(), gen_random_uuid(), 99);
    RAISE EXCEPTION 'rank 99 was accepted';
EXCEPTION WHEN foreign_key_violation THEN NULL;
END $$;
ROLLBACK;
