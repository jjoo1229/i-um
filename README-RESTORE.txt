I-UM local data backup
Created: 2026-06-23 17:20:58 +09:00

Included:
- database/ium_backup.sql: PostgreSQL plain SQL dump from ium-postgres / ium
- backend/uploads: cached artwork images and generated app audio files
- output/qwen_tts_cache: local Qwen TTS cache wav files
- output/*.wav: local TTS smoke/generated wav files, if present

Restore example:
1. Start Docker containers on the new PC:
   docker compose up -d

2. Restore DB from Git Bash or PowerShell:
   docker exec -i ium-postgres psql -U ium -d ium < database/ium_backup.sql

3. Copy files back to the repo root preserving paths:
   backend/uploads -> backend/uploads
   output/qwen_tts_cache -> output/qwen_tts_cache

Notes:
- Secret config files such as .env and local.properties are not included in this archive.
- Copy those separately if needed.
