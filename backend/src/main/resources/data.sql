-- Local demo accounts. Keep existing employees and their roles unchanged.
INSERT INTO employee (entraId, role)
SELECT demo.id, demo.user_role
FROM (VALUES
    ('demo-employee-1', 'EMPLOYEE'),
    ('demo-employee-2', 'EMPLOYEE'),
    ('demo-admin', 'ADMIN')
) AS demo(id, user_role)
WHERE NOT EXISTS (SELECT 1 FROM employee WHERE entraId = demo.id);
