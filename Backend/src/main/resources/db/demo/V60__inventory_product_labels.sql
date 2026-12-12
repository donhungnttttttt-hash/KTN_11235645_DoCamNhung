-- Complete the current inventory labels from the local seed dataset.
-- The generated serial guard excludes independently entered device records.
UPDATE device_assets
SET notes = REPLACE(notes, 'Tester demo.', 'Tester SPP.'),
    lock_version = lock_version + 1
WHERE serial = CONCAT('SPP-SN-', id)
  AND notes LIKE '%Tester demo.%';
