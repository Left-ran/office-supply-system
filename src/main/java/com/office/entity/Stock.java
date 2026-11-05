package com.office.entity;

import java.util.Date;

/**
 * 库存台账实体，对应表 t_stock
 */
public class Stock extends BaseEntity {

    /**
     * 物品ID
     */
    private Integer goodsId;

    /**
     * 当前库存数量
     */
    private Integer stockNum;

    /**
     * 安全库存阈值
     */
    private Integer safeStock;

    /**
     * 最后更新时间
     */
    private Date updateTime;

    // ---- 非表字段（联表 t_goods / t_goods_type）----
    /**
     * 物品编号
     */
    private String goodsNo;

    /**
     * 物品名称
     */
    private String goodsName;

    /**
     * 计量单位
     */
    private String unit;

    /**
     * 物品单价
     */
    private java.math.BigDecimal price;

    /**
     * 分类名称
     */
    private String typeName;

    /**
     * 是否低于安全库存（页面标红预警）
     */
    public boolean isWarning() {
        return stockNum != null && safeStock != null && stockNum < safeStock;
    }

    public Integer getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(Integer goodsId) {
        this.goodsId = goodsId;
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

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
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

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public java.math.BigDecimal getPrice() {
        return price;
    }

    public void setPrice(java.math.BigDecimal price) {
        this.price = price;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
}
