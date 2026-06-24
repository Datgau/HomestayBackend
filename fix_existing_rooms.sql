-- Fix existing rooms by assigning them to branches
-- This script should be run after the application has started and created the branches table

-- First, insert a default branch if no branches exist
INSERT INTO branches (name, address, city, province, country, phone_number, email, description, is_active, manager_name, operating_hours)
SELECT 'Main Branch', '123 Default Street', 'Ho Chi Minh City', 'Ho Chi Minh', 'Vietnam', '+84-28-1234567', 'main@mushroom.com', 'Main branch location', TRUE, 'Default Manager', '24/7'
WHERE NOT EXISTS (SELECT 1 FROM branches);

-- Update existing rooms to assign them to the first available branch
UPDATE rooms 
SET branch_id = (SELECT id FROM branches ORDER BY id LIMIT 1)
WHERE branch_id IS NULL;

-- Now make branch_id NOT NULL (optional - uncomment if you want to enforce this)
-- ALTER TABLE rooms ALTER COLUMN branch_id SET NOT NULL;