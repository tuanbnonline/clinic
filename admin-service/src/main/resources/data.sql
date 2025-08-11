CREATE
OR REPLACE VIEW user_role_permission AS
SELECT s.id AS site_id,
       u.id AS user_id,
       r.id AS role_id,
       p.id AS permission_id
FROM sys_user u
         JOIN sys_user_role ur ON u.id = ur.user_id AND u.status = 'ACTIVE'::user_status
         JOIN sys_site s
ON ur.site_id = s.id AND s.is_active = true AND s.is_deleted = false
    JOIN sys_role r ON ur.role_id = r.id AND r.is_active = true AND r.is_deleted = false
    JOIN sys_role_permissions rp ON r.id = rp.role_id
    JOIN sys_permission p ON rp.permission_id = p.id AND p.is_active = true AND p.is_deleted = false;

CREATE
OR REPLACE VIEW user_menu_permission AS
SELECT urp.site_id,
       urp.user_id,
       urp.role_id,
       urp.permission_id,
       m.id        AS menu_id,
       m.name      AS menu_name,
       m.tree_path AS menu_path,
       a.code      AS action_code,
       r.code      AS resource_code
FROM user_role_permission urp
         JOIN sys_permission p ON urp.permission_id = p.id
         JOIN sys_menu m ON p.id = m.permission_id AND m.is_active = true AND m.is_deleted = false
         LEFT JOIN sys_action a ON p.action_id = a.id AND a.is_active = true AND a.is_deleted = false
         LEFT JOIN sys_resource r ON p.resource_id = r.id AND r.is_active = true AND r.is_deleted = false;