package com.office.entity;

import java.util.Date;

/**
 * 借用归还登记实体，对应表 t_return_record
 */
public class ReturnRecord extends BaseEntity {

    /**
     * 归还单号
     */
    private String returnNo;

    /**
     * 关联申请单ID
     */
    private Integer applyId;

    /**
     * 物品ID
     */
    private Integer goodsId;

    /**
     * 物品名称
     */
    private String goodsName;

    /**
     * 归还数量
     */
    private Integer returnNum;

    /**
     * 归还登记人（仓库管理员）
     */
    private Integer returnUserId;

    /**
     * 归还时间
     */
    private Date returnTime;

    /**
     * 备注
     */
    private String remark;

    // ---- 非表字段 ----
    /**
     * 申请单号
     */
    private String applyNo;

    /**
     * 登记人姓名
     */
    private String returnUserName;

    /**
     * 申请人姓名
     */
    private String applyUserName;

    public String getReturnNo() {
        return returnNo;
    }

    public void setReturnNo(String returnNo) {
        this.returnNo = returnNo;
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

    public Integer getReturnNum() {
        return returnNum;
    }

    public void setReturnNum(Integer returnNum) {
        this.returnNum = returnNum;
    }

    public Integer getReturnUserId() {
        return returnUserId;
    }

    public void setReturnUserId(Integer returnUserId) {
        this.returnUserId = returnUserId;
    }

    public Date getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(Date returnTime) {
        this.returnTime = returnTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getApplyNo() {
        return applyNo;
    }

    public void setApplyNo(String applyNo) {
        this.applyNo = applyNo;
    }

    public String getReturnUserName() {
        return returnUserName;
    }

    public void setReturnUserName(String returnUserName) {
        this.returnUserName = returnUserName;
    }

    public String getApplyUserName() {
        return applyUserName;
    }

    public void setApplyUserName(String applyUserName) {
        this.applyUserName = applyUserName;
    }
}
