# CLI Command Reference

The Student Management System exposes the following command groups. Each command may be executed in one-shot mode or inside the interactive REPL. Append `--json` to supported commands for machine-readable output.

| Command | Description | Example |
|---------|-------------|---------|
| `students add --roll <str> --name <str> --email <str> --dob <YYYY-MM-DD> [--status <STATUS>]` | Create a new student. Status defaults to `ENROLLED`. | `students add --roll 22CS3000 --name "Lee Chen" --email lee@example.com --dob 2005-04-01` |
| `students get (--id <uuid> \| --roll <str>)` | Retrieve a student as JSON. | `students get --roll 22CS1001` |
| `students list [--query <text>] [--json]` | List students filtered by substring matches on roll, name, or email. | `students list --query Chen` |
| `students update --id <uuid> [--name <str>] [--email <str>] [--status <STATUS>]` | Update mutable student fields. | `students update --id <uuid> --status GRADUATED` |
| `students delete --id <uuid>` | Delete a student. | `students delete --id <uuid>` |
| `courses add --code <ABC-123> --title <str> --credits <1..6> --instructor <str>` | Create a course. | `courses add --code CS-210 --title "Algorithms" --credits 4 --instructor "Dr. Rao"` |
| `courses get (--id <uuid> \| --code <str>)` | Retrieve a course as JSON. | `courses get --code CS-101` |
| `courses list [--query <text>] [--json]` | List courses filtered by code, title, or instructor. | `courses list --query Algorithms` |
| `courses update --id <uuid> [--title <str>] [--credits <1..6>] [--instructor <str>]` | Update a course. | `courses update --id <uuid> --instructor "Dr. Stone"` |
| `courses delete --id <uuid>` | Delete a course. | `courses delete --id <uuid>` |
| `enrollments add --student <uuid|roll> --course <uuid|code> --term <YYYY-Season>` | Enrol a student in a course for a term. | `enrollments add --student 22CS1001 --course CS-101 --term 2024-Spring` |
| `enrollments set-score --id <uuid> --score <0..100>` | Assign a numeric score; the letter grade is computed automatically. | `enrollments set-score --id <uuid> --score 88` |
| `enrollments get --id <uuid>` | Retrieve an enrollment as JSON. | `enrollments get --id <uuid>` |
| `enrollments list [--student <uuid|roll>] [--course <uuid|code>] [--term <YYYY-Season>] [--json]` | List enrollments with optional filters. | `enrollments list --student 22CS1001` |
| `reports gpa --student <uuid|roll>` | Display GPA using a 4.0 scale with two decimal places. | `reports gpa --student 22CS1001` |
| `reports transcript --student <uuid|roll> [--json]` | Produce a term-ordered transcript table or JSON. | `reports transcript --student 22CS1001 --json` |
| `help [command]` | Show usage help for the command or group. | `help students` |
| `exit` | Exit the application (interactive mode). | `exit` |

## Error Handling

- **Invalid input** raises an `InvalidDataException` and prints a friendly message such as `Email format is invalid.`
- **Missing resources** raise `ResourceNotFoundException`, returning messages like `Student not found: <id>`.
- **Conflicts** raise `ConflictException`, for example `Roll number already exists: 22CS1001`.
- In one-shot mode, failures return a non-zero process exit code.

## JSON Schema Notes

- Students: `id`, `rollNumber`, `fullName`, `email`, `dateOfBirth`, `status`, `createdAt`.
- Courses: `id`, `code`, `title`, `credits`, `instructor`, `createdAt`.
- Enrollments: `id`, `studentId`, `courseId`, `term`, `score`, `letterGrade`, `createdAt`.
- Transcript entries: `courseCode`, `courseTitle`, `term`, `credits`, `score`, `letterGrade`.

All timestamps use ISO-8601 formatting.
