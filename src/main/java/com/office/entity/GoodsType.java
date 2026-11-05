package com.office.entity;

/**
 * 办公用品分类实体，对应表 t_goods_type
 */
public class GoodsType extends BaseEntity {

    /**
     * 分类名称
     */
    private String typeName;

    /**
     * 上级分类ID，0 表示顶级分类
     */
    private Integer parentId;

    /**
     * 排序号
     */
    private Integer sortNo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 状态 1启用 0禁用
     */
    private Integer status;

    // ---- 非表字段 ----
    /**
     * 上级分类名称
     */
    private String parentName;

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }
}
