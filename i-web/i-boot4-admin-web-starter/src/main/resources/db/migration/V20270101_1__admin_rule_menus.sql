DELETE FROM sys_role_menu WHERE menu_id IN (
    SELECT id FROM sys_menu WHERE permission_mark IN ('sys:rate:limit:refresh', 'sys:sentinel:refresh')
);
DELETE FROM sys_menu WHERE permission_mark IN ('sys:rate:limit:refresh', 'sys:sentinel:refresh');

UPDATE sys_menu SET p_id = 217157240978636800
WHERE permission_mark = 'sys:undisable:user' AND p_id = 1774989171070132225
  AND EXISTS (SELECT 1 FROM sys_menu WHERE id = 217157240978636800 AND permission_mark = 'sys:online:user:page');
