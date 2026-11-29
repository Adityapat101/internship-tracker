#!/bin/sh
set -eu

cd "$(dirname "$0")/.."
test_output=$(mktemp -d)
trap 'rm -r "$test_output"' EXIT

javac --release 21 -Xlint:all -d "$test_output" src/*.java tests/BackendTest.java
java -cp "$test_output" BackendTest "$test_output"

cd "$test_output"
java -cp . Main add "Maple Robotics" "Software Intern" > first.txt &
first=$!
java -cp . Main add "Harbor Analytics" "Data Intern" > second.txt &
second=$!
wait "$first"
wait "$second"

cat first.txt second.txt | sort > added.txt
diff -u - added.txt <<'EXPECTED'
Added internship #1.
Added internship #2.
EXPECTED

java -cp . Main update 1 status Applied
java -cp . Main update 1 notes "Ask about the next round"
java -cp . Main update 1 deadline 2099-04-01
java -cp . Main update 1 follow-up 2099-03-01
java -cp . Main list > list.txt
grep -F '  Status: Applied' list.txt > /dev/null
grep -F '  Notes: Ask about the next round' list.txt > /dev/null
java -cp . Main upcoming > upcoming.txt
printf '%s\n' '2099-03-01 Follow-up' '2099-04-01 Deadline' > upcoming-expected.txt
cut -d ' ' -f 1,2 upcoming.txt | diff -u - upcoming-expected.txt

if java -cp . Main update abc status Applied 2> error.txt; then
    echo "Expected the update to reject a nonnumeric ID." >&2
    exit 1
fi
grep -F 'The ID must be a positive number.' error.txt > /dev/null

java -cp . Main search '  ANALYTICS  ' > search.txt
grep -F 'Data Intern at Harbor Analytics' search.txt > /dev/null
if grep -F 'Maple Robotics' search.txt > /dev/null; then
    echo "Search returned an unrelated internship." >&2
    exit 1
fi
java -cp . Main search '' Applied > applied.txt
grep -F '#1 ' applied.txt > /dev/null
java -cp . Main search unmatched > none.txt
grep -Fx 'No matching internships.' none.txt > /dev/null
echo "Command-line tests passed."
