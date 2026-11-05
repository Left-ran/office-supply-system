package com.office.entity;

import java.util.Date;

/**
 * 物品报废登记实体，对应表 t_scrap
 */
public class Scrap extends BaseEntity {

    /**
     * 报废单号
     */
    private String scrapNo;

    /**
     * 物品ID
     */
    private Integer goodsId;

    /**
     * 物品名称
     */
    private String goodsName;

    /**
     * 报废数量
     */
    private Integer num;

    /**
     * 报废原因
     */
    private String reason;

    /**
     * 登记人（仓库管理员）
     */
    private Integer scrapUserId;

    /**
     * 报废时间
     */
    private Date scrapTime;

    // ---- 非表字段 ----
    /**
     * 登记人姓名
     */
    private String scrapUserName;

    public String getScrapNo() {
        return scrapNo;
    }

    public void setScrapNo(String scrapNo) {
        this.scrapNo = scrapNo;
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

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Integer getScrapUserId() {
        return scrapUserId;
    }

    public void setScrapUserId(Integer scrapUserId) {
        this.scrapUserId = scrapUserId;
    }

    public Date getScrapTime() {
        return scrapTime;
    }

    public void setScrapTime(Date scrapTime) {
        this.scrapTime = scrapTime;
    }

    public String getScrapUserName() {
        return scrapUserName;
    }

    public void setScrapUserName(String scrapUserName) {
        this.scrapUserName = scrapUserName;
    }
}
