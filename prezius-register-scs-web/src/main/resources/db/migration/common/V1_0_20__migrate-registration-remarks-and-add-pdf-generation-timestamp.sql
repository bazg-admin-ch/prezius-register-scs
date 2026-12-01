ALTER TABLE registration ADD COLUMN IF NOT EXISTS last_generated_at TIMESTAMP;

INSERT INTO registration_comment (
    id,
    registration_id,
    comment,
    created_by_system,
    created_at
)
SELECT
    registration.id,
    registration.id,
    registration.remark,
    TRUE,
    CURRENT_TIMESTAMP
FROM registration
WHERE registration.remark IS NOT NULL
  AND TRIM(registration.remark) <> ''
  AND NOT EXISTS (
      SELECT 1
      FROM registration_comment
      WHERE registration_comment.registration_id = registration.id
        AND registration_comment.comment = registration.remark
  );