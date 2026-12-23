CREATE OR REPLACE PROCEDURE delete_party_invite(user_uuid UUID, party_uuid UUID)
AS
$$
DELETE
FROM party_invites
WHERE party_invites.user_uuid = delete_party_invite.user_uuid
  AND party_invites.party_uuid = delete_party_invite.party_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_user_party_invite_rank_name(user_uuid UUID, party_uuid UUID)
    RETURNS TEXT AS
$$
SELECT name
FROM party_invites
         JOIN party_ranks ON party_invites.rank_id = party_ranks.id
WHERE party_invites.user_uuid = get_user_party_invite_rank_name.user_uuid
  AND party_invites.party_uuid = get_user_party_invite_rank_name.party_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE upsert_party_invite(user_uuid UUID, party_uuid UUID, inviter_uuid UUID, rank_name TEXT)
AS
$$
INSERT
INTO party_invites (user_uuid, party_uuid, inviter_uuid, rank_id)
VALUES (upsert_party_invite.user_uuid, upsert_party_invite.party_uuid, upsert_party_invite.inviter_uuid,
        (SELECT id FROM party_ranks WHERE name = rank_name))
ON CONFLICT (user_uuid, party_uuid) DO UPDATE SET rank_id      = EXCLUDED.rank_id,
                                                  inviter_uuid = EXCLUDED.inviter_uuid,
                                                  timestamp    = NOW()
    -- TODO -> make this return uuid if existed like ally etc
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_is_ally_invited(inviter_party_uuid UUID, invited_party_uuid UUID)
    RETURNS BOOLEAN AS
$$
SELECT EXISTS(SELECT *
              FROM ally_invites
              WHERE ally_invites.inviter_party_uuid = get_is_ally_invited.inviter_party_uuid
                AND ally_invites.invited_party_uuid = get_is_ally_invited.invited_party_uuid)
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION upsert_ally_invite_return_existed(inviter_party_uuid UUID, invited_party_uuid UUID,
                                                             inviter_user_uuid UUID)
    RETURNS BOOLEAN AS
$$
INSERT INTO ally_invites (inviter_party_uuid, invited_party_uuid, inviter_user_uuid)
VALUES (upsert_ally_invite_return_existed.inviter_party_uuid, upsert_ally_invite_return_existed.invited_party_uuid,
        upsert_ally_invite_return_existed.inviter_user_uuid)
ON CONFLICT (inviter_party_uuid, invited_party_uuid) DO UPDATE SET inviter_user_uuid = EXCLUDED.inviter_user_uuid,
                                                                   timestamp         = NOW()
RETURNING xmax <> 0 -- TODO -> make this return the uuid if it already existed
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE delete_ally_invite(party_uuid UUID, party_arg_uuid UUID)
AS
$$
DELETE
FROM ally_invites
WHERE inviter_party_uuid = party_uuid
  AND invited_party_uuid = party_arg_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_party_relations(party_uuid UUID)
    RETURNS TABLE
            (
                party_arg_uuid     UUID,
                is_ally_else_enemy BOOLEAN
            )
AS
$$
SELECT party_arg_uuid, is_ally_else_enemy
FROM current_parties_relations
WHERE current_parties_relations.party_uuid = get_party_relations.party_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE delete_party_relation(party_uuid UUID, party_arg_uuid UUID)
AS
$$
DELETE
FROM current_parties_relations
WHERE current_parties_relations.party_uuid = delete_party_relation.party_uuid
  AND current_parties_relations.party_arg_uuid = delete_party_relation.party_arg_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_party_relation_is_ally_else_enemy(party_uuid UUID, party_arg_uuid UUID)
    RETURNS BOOLEAN AS
$$
SELECT is_ally_else_enemy
FROM current_parties_relations
WHERE current_parties_relations.party_uuid = get_party_relation_is_ally_else_enemy.party_uuid
  AND current_parties_relations.party_arg_uuid = get_party_relation_is_ally_else_enemy.party_arg_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE insert_party_relation(party_uuid UUID, party_arg_uuid UUID, is_ally_else_enemy BOOLEAN)
AS
$$
INSERT INTO current_parties_relations (party_uuid, party_arg_uuid, is_ally_else_enemy)
VALUES (insert_party_relation.party_uuid, insert_party_relation.party_arg_uuid,
        insert_party_relation.is_ally_else_enemy)
$$ LANGUAGE sql;

-- party_ranks -> leader
CREATE OR REPLACE FUNCTION get_party_leader_uuid(party_uuid UUID)
    RETURNS UUID
AS
$$
SELECT user_uuid
FROM current_parties_members
         JOIN party_ranks on current_parties_members.rank_id = party_ranks.id
WHERE current_parties_members.party_uuid = get_party_leader_uuid.party_uuid
  AND name = 'leader'
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE handle_network_party_delete(party_uuid UUID)
AS
$$
WITH _ AS (DELETE FROM current_parties_relations WHERE party_arg_uuid = handle_network_party_delete.party_uuid OR
                                                       current_parties_relations.party_uuid =
                                                       handle_network_party_delete.party_uuid)
DELETE
FROM current_parties_members
WHERE current_parties_members.party_uuid = handle_network_party_delete.party_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_user_network_party_rank_name(user_uuid UUID)
    RETURNS TEXT AS
$$
SELECT name
FROM current_parties_members
         JOIN party_ranks ON current_parties_members.rank_id = party_ranks.id
WHERE current_parties_members.user_uuid = get_user_network_party_rank_name.user_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_user_is_in_party(user_uuid UUID, party_uuid UUID)
    RETURNS BOOLEAN AS
$$
SELECT EXISTS(SELECT *
              FROM current_parties_members
              WHERE current_parties_members.user_uuid = get_user_is_in_party.user_uuid
                AND current_parties_members.party_uuid = get_user_is_in_party.party_uuid)
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE delete_user_party(user_uuid UUID, party_uuid UUID)
AS
$$
DELETE
FROM current_parties_members
WHERE current_parties_members.user_uuid = delete_user_party.user_uuid
  AND current_parties_members.party_uuid = delete_user_party.party_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_user_party_uuid(user_uuid UUID)
    RETURNS UUID AS
$$
SELECT party_uuid
FROM current_parties_members
WHERE current_parties_members.user_uuid = get_user_party_uuid.user_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE FUNCTION get_party_members(party_uuid UUID)
    RETURNS TABLE
            (
                user_uuid UUID,
                name      TEXT
            )
AS
$$
SELECT user_uuid, name
FROM current_parties_members
         JOIN party_ranks ON id = rank_id
WHERE current_parties_members.party_uuid = get_party_members.party_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE insert_current_parties_members_user(user_uuid UUID, party_uuid UUID, party_rank_name TEXT)
AS
$$
INSERT INTO current_parties_members (user_uuid, party_uuid, rank_id)
VALUES (insert_current_parties_members_user.user_uuid, insert_current_parties_members_user.party_uuid,
        (SELECT id FROM party_ranks WHERE name = party_rank_name))
ON CONFLICT (user_uuid) DO UPDATE SET rank_id = EXCLUDED.rank_id
WHERE current_parties_members.party_uuid = EXCLUDED.party_uuid
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE handle_insert_party_member(user_uuid UUID, party_uuid UUID, rank_name TEXT)
AS
$$
WITH _ AS (DELETE FROM party_invites WHERE party_invites.user_uuid = handle_insert_party_member.user_uuid AND
                                           party_invites.party_uuid = handle_insert_party_member.party_uuid)
INSERT
INTO current_parties_members (user_uuid, party_uuid, rank_id)
VALUES (handle_insert_party_member.user_uuid, handle_insert_party_member.party_uuid,
        (SELECT id FROM party_ranks WHERE name = rank_name))
ON CONFLICT (user_uuid) DO UPDATE SET rank_id = CASE
                                                    WHEN current_parties_members.party_uuid = EXCLUDED.party_uuid
                                                        THEN EXCLUDED.rank_id
                                                    ELSE current_parties_members.rank_id END
$$ LANGUAGE sql;

CREATE OR REPLACE PROCEDURE handle_update_party_leader(party_uuid UUID, user_uuid UUID)
AS
$$
WITH _
         AS (UPDATE current_parties_members SET rank_id = (SELECT id FROM party_ranks WHERE name = 'co-leader') WHERE
        rank_id = (SELECT id FROM party_ranks WHERE name = 'leader') AND
        party_uuid = handle_update_party_leader.party_uuid)
UPDATE current_parties_members
SET rank_id = (SELECT id FROM party_ranks WHERE name = 'leader')
WHERE user_uuid = handle_update_party_leader.user_uuid
  AND party_uuid = handle_update_party_leader.party_uuid
$$ LANGUAGE sql;
