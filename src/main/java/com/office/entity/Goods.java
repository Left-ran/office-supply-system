package com.office.entity;

import java.math.BigDecimal;

/**
 * 物品基础信息实体，对应表 t_goods
 * t_stock 中库存字段通过联表查询放在本实体的非表字段中（stockNum / safeStock）
 */
public class Goods extends BaseEntity {

    /**
     * 物品编号
     */
    private String goodsNo;

    /**
     * 物品名称
     */
    private String goodsName;

    /**
     * 所属分类ID
     */
    private Integer typeId;

    /**
     * 计量单位
     */
    private String unit;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 是否贵重物品 1是 0否
     */
    private Integer isValuable;

    /**
     * 是否需要归还 1是（借用） 0否（领用）
     */
    private Integer needReturn;

    /**
     * 备注
     */
    private String remark;

    /**
     * 状态 1启用 0停用
     */
    private Integer status;

    // ---- 非表字段（联表查询 t_goods_type / t_stock）----
    /**
     * 分类名称
     */
    private String typeName;

    /**
     * 当前库存数量
     */
    private Integer stockNum;

    /**
     * 安全库存阈值
     */
    private Integer safeStock;

    /**
     * 库存是否低于安全阈值（用于页面标红预警）
     */
    public boolean isWarning() {
        return stockNum != null && safeStock != null && stockNum < safeStock;
    }

    public String getGoodsNo() {
        return goodsNo;
    }

    public void setGoodsNo(String goodsNo) {
        this.goodsNo = goodsNo;
    }

    public String getGoodsName() {
        return goodsName;
    }

    public void setGoodsName(String goodsName) {
        this.goodsName = goodsName;
    }

    public Integer getTypeId() {
        return typeId;
    }

    public void setTypeId(Integer typeId) {
        this.typeId = typeId;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getIsValuable() {
        return isValuable;
    }

    public void setIsValuable(Integer isValuable) {
        this.isValuable = isValuable;
    }

    public Integer getNeedReturn() {
        return needReturn;
    }

    public void setNeedReturn(Integer needReturn) {
        this.needReturn = needReturn;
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

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public Integer getStockNum() {
        return stockNum;
    }

    public void setStockNum(Integer stockNum) {
        this.stockNum = stockNum;
    }

    public Integer getSafeStock() {
        return safeStock;
    }

    public void setSafeStock(Integer safeStock) {
        this.safeStock = safeStock;
    }
}
