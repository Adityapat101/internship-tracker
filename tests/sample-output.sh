#!/bin/sh
set -eu

cd "$(dirname "$0")/.."
test_output=$(mktemp -d)
trap 'rm -r "$test_output"' EXIT

javac --release 21 -d "$test_output" src/*.java
java -cp "$test_output" Main > "$test_output/actual.txt"

diff -u - "$test_output/actual.txt" <<'EXPECTED'
Internship Tracker
Sample internships

#1 Software Engineering Intern at Maple Robotics
  Status: Interested
  Link: https://example.com/robotics-internship
  Deadline: 2027-01-15
  Notes: Prepare a project summary.

#2 Data Engineering Intern at Harbor Analytics
  Status: Applied
  Follow-up: 2027-01-22
EXPECTED
