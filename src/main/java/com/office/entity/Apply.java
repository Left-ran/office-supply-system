package com.office.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 领用/借用申请实体，对应表 t_apply
 * 状态流转：
 * 0 待部门主管审批
 * 1 待采购管理员审批（申请中包含贵重物品时，部门主管通过后进入）
 * 2 审批通过，待仓库管理员出库
 * 3 已驳回
 * 4 已出库
 * 5 已归还（借用物品全部归还）
 */
public class Apply extends BaseEntity {

    /**
     * 申请单号
     */
    private String applyNo;

    /**
     * 申请人ID
     */
    private Integer applyUserId;

    /**
     * 申请部门ID
     */
    private Integer deptId;

    /**
     * 申请类型 1领用 2借用
     */
    private Integer applyType;

    /**
     * 申请事由
     */
    private String reason;

    /**
     * 合计金额
     */
    private BigDecimal totalAmount;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 部门主管审批人ID
     */
    private Integer deptAuditId;

    /**
     * 部门主管审批时间
     */
    private Date deptAuditTime;

    /**
     * 部门主管审批意见
     */
    private String deptRemark;

    /**
     * 采购管理员审批人ID
     */
    private Integer purchAuditId;

    /**
     * 采购管理员审批时间
     */
    private Date purchAuditTime;

    /**
     * 采购管理员审批意见
     */
    private String purchRemark;

    /**
     * 出库操作人ID
     */
    private Integer outUserId;

    /**
     * 出库时间
     */
    private Date outTime;

    /**
     * 备注
     */
    private String remark;

    // ---- 非表字段 ----
    /**
     * 申请人姓名
     */
    private String applyUserName;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 部门主管姓名
     */
    private String deptAuditName;

    /**
     * 采购管理员姓名
     */
    private String purchAuditName;

    /**
     * 出库人姓名
     */
    private String outUserName;

    /**
     * 申请明细
     */
    private List<ApplyItem> itemList = new ArrayList<>();

    /**
     * 是否包含贵重物品（决定是否需要采购管理员二次审批）
     */
    private boolean hasValuable;

    public String getApplyNo() {
        return applyNo;
    }

    public void setApplyNo(String applyNo) {
        this.applyNo = applyNo;
    }

    public Integer getApplyUserId() {
        return applyUserId;
    }

    public void setApplyUserId(Integer applyUserId) {
        this.applyUserId = applyUserId;
    }

    public Integer getDeptId() {
        return deptId;
    }

    public void setDeptId(Integer deptId) {
        this.deptId = deptId;
    }

    public Integer getApplyType() {
        return applyType;
    }

    public void setApplyType(Integer applyType) {
        this.applyType = applyType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getDeptAuditId() {
        return deptAuditId;
    }

    public void setDeptAuditId(Integer deptAuditId) {
        this.deptAuditId = deptAuditId;
    }

    public Date getDeptAuditTime() {
        return deptAuditTime;
    }

    public void setDeptAuditTime(Date deptAuditTime) {
        this.deptAuditTime = deptAuditTime;
    }

    public String getDeptRemark() {
        return deptRemark;
    }

    public void setDeptRemark(String deptRemark) {
        this.deptRemark = deptRemark;
    }

    public Integer getPurchAuditId() {
        return purchAuditId;
    }

    public void setPurchAuditId(Integer purchAuditId) {
        this.purchAuditId = purchAuditId;
    }

    public Date getPurchAuditTime() {
        return purchAuditTime;
    }

    public void setPurchAuditTime(Date purchAuditTime) {
        this.purchAuditTime = purchAuditTime;
    }

    public String getPurchRemark() {
        return purchRemark;
    }

    public void setPurchRemark(String purchRemark) {
        this.purchRemark = purchRemark;
    }

    public Integer getOutUserId() {
        return outUserId;
    }

    public void setOutUserId(Integer outUserId) {
        this.outUserId = outUserId;
    }

    public Date getOutTime() {
        return outTime;
    }

    public void setOutTime(Date outTime) {
        this.outTime = outTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getApplyUserName() {
        return applyUserName;
    }

    public void setApplyUserName(String applyUserName) {
        this.applyUserName = applyUserName;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public String getDeptAuditName() {
        return deptAuditName;
    }

    public void setDeptAuditName(String deptAuditName) {
        this.deptAuditName = deptAuditName;
    }

    public String getPurchAuditName() {
        return purchAuditName;
    }

    public void setPurchAuditName(String purchAuditName) {
        this.purchAuditName = purchAuditName;
    }

    public String getOutUserName() {
        return outUserName;
    }

    public void setOutUserName(String outUserName) {
        this.outUserName = outUserName;
    }

    public List<ApplyItem> getItemList() {
        return itemList;
    }

    public void setItemList(List<ApplyItem> itemList) {
        this.itemList = itemList == null ? new ArrayList<>() : itemList;
    }

    public boolean isHasValuable() {
        return hasValuable;
    }

    public void setHasValuable(boolean hasValuable) {
        this.hasValuable = hasValuable;
    }
}
