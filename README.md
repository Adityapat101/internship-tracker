# Internship Tracker

A Java program for tracking internship applications and important dates.

## The Problem

Job postings, application updates, and follow-up dates often live in different places. The tracker keeps those details together so you can check what comes next.

## How It Works

The terminal menu and command-line commands both use the same Java backend. Each entry has an ID, company, role, status, and optional link, deadline, follow-up date, and notes. The tracker saves entries to `data/internships.tsv` relative to the folder you run it from. Git ignores that folder.

The tracker uses Java's standard library and requires Java 21 or newer. An internet connection is needed only to look up live internships. No packages or API account are required.

[Design and planning diagram](docs/design.md)

## Run it

Open the `backend-reference` checkout in a terminal and run the following from the project folder.

```sh
mkdir -p out
javac -d out src/*.java
java -cp out Main
```

Choose 1 to add an internship, 2 to find live internships, 3 to exit, or 4 to view saved entries. Changes are saved immediately.

You can run actions directly from the terminal as well.

```sh
java -cp out Main add "Maple Robotics" "Software Intern"
java -cp out Main list
java -cp out Main update 1 status Applied
java -cp out Main update 1 notes "Ask about the next round"
java -cp out Main update 1 deadline 2027-12-15
java -cp out Main update 1 follow-up 2027-12-10
java -cp out Main upcoming
java -cp out Main search "robotics"
java -cp out Main search "" Applied
```

The add command prints `Added internship #1.` on the first run. Use the actual ID shown by your list when updating. Upcoming dates include today and are listed from earliest to latest. Search matches any part of the company or role and ignores capitalization. Add a status after the query to narrow the results, or use an empty query to filter by status alone.

Status can be Interested, Applied, Interviewing, Offer, or Rejected. Dates use `YYYY-MM-DD`. Use `""` to clear a link, date, or note. Tabs and line breaks are rejected in the text fields because they separate data in the TSV file.

## Find live internships

Choose **2** in the menu to see up to five postings. Type **N** and press Enter for the next five, or press Enter on its own to return to the menu.

You can also print the first page directly.

```sh
java -cp out Main find
```

The command reads Jobicy's public feed for remote internships. Jobicy filters the postings, and Java reads the title, company, location, and Jobicy link from each result. Open the listing to check where you are eligible to work. Results depend on what is currently posted.

To track a result, pass the company, title, and link to `Main add COMPANY ROLE LINK`. It will then appear in the tracker when you choose 4 or run `Main list`.

[Jobicy RSS feed documentation](https://jobicy.com/jobs-rss-feed#rss)

## Quick check

Add a sample internship with option **1**, then exit and reopen the tracker. Option **4** should show the saved entry. Choose **2** to check the live listings and **N** to see the next page.

## Roadmap

- [x] Add and view applications.
- [x] Update applications by ID.
- [x] Save and load entries.
- [x] Show upcoming deadlines and follow-ups.
- [x] Search by company or role and filter by status.
- [x] Find live remote internships from Jobicy.
- [ ] Export to CSV.
- [ ] Add reminders.

## Notes

- [Design](docs/design.md)
- [Feature matrix](docs/matrix.md)
- [Build plan](docs/plan.md)
- [Diagram draft](docs/diagram.png) / [draw.io source](docs/diagram.drawio)
