# TetraXchange Database Setup

## Included Files

- schema.sql - Database structure (2 databases, 29 tables).
- seed.sql - Demonstration data.
- demo_media.zip - 255 demonstration images.

## Installation

1. Pull the latest project from GitHub.
2. Open MySQL Workbench.
3. Back up your existing databases and media.
4. Execute schema.sql.
5. Execute seed.sql.
6. Run the following PowerShell command from the project root:

    Expand-Archive -Path ".\database\demo_media.zip" -DestinationPath "$env:USERPROFILE\.tetraxchange"

7. Configure local database credentials.
8. Configure local authentication keys.
9. Start Nacos, Redis, backend services and frontend.

## Important Notes

- Import schema.sql before seed.sql.
- Use MySQL 8.0 or a compatible version.
- Do not rename media files.
- Never commit private keys or credentials.
