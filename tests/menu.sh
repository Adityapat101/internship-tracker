#!/bin/sh
set -eu

cd "$(dirname "$0")/.."
test_output=$(mktemp -d)
trap 'rm -r "$test_output"' EXIT

javac --release 21 -d "$test_output" src/*.java
cd "$test_output"
java -cp "$test_output" Main > "$test_output/actual.txt" <<'INPUT'
4
oops
1

Software Engineering Intern
1
  Maple Robotics
  Software Engineering Intern
1
Harbor Analytics
Data Engineering Intern
4
3
INPUT

grep -E '^(No internships yet\.|Choose 1|Company and role|Added internship|#[0-9]|  Status:|Goodbye!)' \
    "$test_output/actual.txt" > "$test_output/results.txt"
diff -u - "$test_output/results.txt" <<'EXPECTED'
No internships yet.
Choose 1, 2, 3, or 4.
Company and role are required.
Added internship #1.
Added internship #2.
#1 Software Engineering Intern at Maple Robotics
  Status: Interested
#2 Data Engineering Intern at Harbor Analytics
  Status: Interested
Goodbye!
EXPECTED

printf '1\nMaple Robotics\n' | java -cp "$test_output" Main > "$test_output/incomplete.txt"
printf 'Goodbye!\n' > "$test_output/goodbye.txt"
tail -n 1 "$test_output/incomplete.txt" | diff - "$test_output/goodbye.txt"

# A second run should show the records saved by the first one.
printf '4\n3\n' | java -cp "$test_output" Main > "$test_output/reopened.txt"
grep -Fx '#1 Software Engineering Intern at Maple Robotics' "$test_output/reopened.txt" > /dev/null
grep -Fx '#2 Data Engineering Intern at Harbor Analytics' "$test_output/reopened.txt" > /dev/null
