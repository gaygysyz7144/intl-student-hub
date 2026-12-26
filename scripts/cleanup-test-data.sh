#!/bin/bash
# Removes the data that smoke-test.sh and the manual tests left in the LOCAL database.
# Only the three fake users anna_senior, ali_help, admin_test and what belongs to them are touched.
#   bash scripts/cleanup-test-data.sh          deletes their posts, messages and reports, keeps the three users (good before a demo)
#   bash scripts/cleanup-test-data.sh --all    deletes the three users too (all their data goes with them)
# Needs:  read -s MYSQL_PWD; export MYSQL_PWD      (type your MySQL password, nothing is shown)

DB=${DB:-intl_hub}
USERS="'anna_senior','ali_help','admin_test'"
IDS="SELECT id FROM (SELECT id FROM user WHERE username IN ($USERS)) AS t"
sql() { mysql -u root "$DB" -N -e "$1"; }

sql "SELECT 1" >/dev/null 2>&1 || { echo "No MySQL login. Run first:  read -s MYSQL_PWD; export MYSQL_PWD"; exit 1; }

echo "Database: $DB"
echo "Users in total:       $(sql "SELECT COUNT(*) FROM user")"
echo "Test users found:     $(sql "SELECT COUNT(*) FROM user WHERE username IN ($USERS)")"
echo "Their posts:          $(sql "SELECT COUNT(*) FROM post WHERE user_id IN ($IDS)")"
echo "Their messages:       $(sql "SELECT COUNT(*) FROM message WHERE sender_id IN ($IDS) OR receiver_id IN ($IDS)")"
echo "Reports by them:      $(sql "SELECT COUNT(*) FROM post_report WHERE reporter_id IN ($IDS)")"
if [ "$1" = "--all" ]; then
  echo "Mode: --all (the three users will be deleted as well)"
else
  echo "Mode: content only (the three users stay)"
fi
read -r -p "Type yes to delete this: " ANSWER
[ "$ANSWER" = "yes" ] || { echo "Nothing deleted."; exit 0; }

sql "DELETE FROM post_report WHERE reporter_id IN ($IDS)"
sql "DELETE FROM message WHERE sender_id IN ($IDS) OR receiver_id IN ($IDS)"
sql "DELETE FROM post WHERE user_id IN ($IDS)"
if [ "$1" = "--all" ]; then
  sql "DELETE FROM user WHERE username IN ($USERS)"
fi
echo "Done. Posts left in the database: $(sql "SELECT COUNT(*) FROM post"), users left: $(sql "SELECT COUNT(*) FROM user")"
