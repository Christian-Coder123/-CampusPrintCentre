#!/usr/bin/env bash
# Manual integration test scaffold. Requires seeded database and two test users/jobs.
set -euo pipefail
BASE_URL="${BASE_URL:-http://localhost/campusprintcentre/api}"
echo "Testing API at $BASE_URL"
curl -fsS "$BASE_URL/index.php"
echo
login=$(curl -sS -X POST "$BASE_URL/login.php" -H 'Content-Type: application/json' -d '{"username":"requester1","password":"password"}')
echo "$login" | grep -q 'success'
token=$(echo "$login" | php -r '$d=json_decode(stream_get_contents(STDIN),true);echo $d["data"]["token"]??"";')
test -n "$token"
curl -sS -o /dev/null -w 'requester status authorization: %{http_code}\n' -X POST "$BASE_URL/job_status.php" -H "Authorization: Bearer $token" -H 'Content-Type: application/json' -d '{"id":1,"status":"in_progress"}'
echo 'For full ownership, invalid PDF, transition, and soft-delete/file-retention checks, follow docs/README.md demo checklist with two created PDF fixtures.'
