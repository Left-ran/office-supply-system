package com.office.entity;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 采购单明细实体，对应表 t_purchase_item
 */
public class PurchaseItem implements Serializable {

    /**
     * 明细主键
     */
    private Integer id;

    /**
     * 采购单ID
     */
    private Integer orderId;

    /**
     * 物品ID
     */
    private Integer goodsId;

    /**
     * 物品名称（冗余存储，便于历史单据展示）
     */
    private String goodsName;

    /**
     * 采购单价
     */
    private BigDecimal price;

    /**
     * 采购数量
     */
    private Integer num;

    /**
     * 小计金额
     */
    private BigDecimal amount;

    // ---- 非表字段 ----
    /**
     * 计量单位
     */
    private String unit;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Integer getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(Integer goodsId) {
        this.goodsId = goodsId;
    }

    public String getGoodsName() {
        return goodsName;
    }

    public void setGoodsName(String goodsName) {
        this.goodsName = goodsName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}
