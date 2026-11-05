package com.office.entity;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 申请明细实体，对应表 t_apply_item
 */
public class ApplyItem implements Serializable {

    /**
     * 明细主键
     */
    private Integer id;

    /**
     * 申请单ID
     */
    private Integer applyId;

    /**
     * 物品ID
     */
    private Integer goodsId;

    /**
     * 物品名称（冗余）
     */
    private String goodsName;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 申请数量
     */
    private Integer num;

    /**
     * 小计金额
     */
    private BigDecimal amount;

    /**
     * 已归还数量（借用物品）
     */
    private Integer returnNum;

    // ---- 非表字段 ----
    /**
     * 计量单位
     */
    private String unit;

    /**
     * 是否贵重物品
     */
    private Integer isValuable;

    /**
     * 是否需要归还
     */
    private Integer needReturn;

    /**
     * 尚未归还数量
     */
    public int getUnreturnNum() {
        int total = num == null ? 0 : num;
        int back = returnNum == null ? 0 : returnNum;
        return Math.max(0, total - back);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getApplyId() {
        return applyId;
    }

    public void setApplyId(Integer applyId) {
        this.applyId = applyId;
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

    public Integer getReturnNum() {
        return returnNum;
    }

    public void setReturnNum(Integer returnNum) {
        this.returnNum = returnNum;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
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
}
