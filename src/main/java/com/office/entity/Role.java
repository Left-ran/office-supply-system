package com.office.entity;

/**
 * 角色实体，对应表 t_role
 */
public class Role extends BaseEntity {

    /**
     * 角色编码：EMP/DEPT/PURCH/STOCK/ADMIN
     */
    private String roleCode;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色说明
     */
    private String description;

    /**
     * 状态 1启用 0禁用
     */
    private Integer status;

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
