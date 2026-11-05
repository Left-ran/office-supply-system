package com.office.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 采购单主表实体，对应表 t_purchase_order
 * 状态：0待审批 1审批通过 2审批驳回 3已入库
 */
public class PurchaseOrder extends BaseEntity {

    /**
     * 采购单号
     */
    private String orderNo;

    /**
     * 供应商ID
     */
    private Integer supplierId;

    /**
     * 制单人ID（采购管理员）
     */
    private Integer applyUserId;

    /**
     * 采购总金额
     */
    private BigDecimal totalAmount;

    /**
     * 状态 0待审批 1审批通过 2审批驳回 3已入库
     */
    private Integer status;

    /**
     * 审批人ID
     */
    private Integer auditUserId;

    /**
     * 审批时间
     */
    private Date auditTime;

    /**
     * 审批意见
     */
    private String auditRemark;

    /**
     * 入库时间
     */
    private Date inTime;

    /**
     * 备注
     */
    private String remark;

    // ---- 非表字段 ----
    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 制单人姓名
     */
    private String applyUserName;

    /**
     * 审批人姓名
     */
    private String auditUserName;

    /**
     * 采购明细列表
     */
    private List<PurchaseItem> itemList = new ArrayList<>();

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Integer supplierId) {
        this.supplierId = supplierId;
    }

    public Integer getApplyUserId() {
        return applyUserId;
    }

    public void setApplyUserId(Integer applyUserId) {
        this.applyUserId = applyUserId;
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

    public Integer getAuditUserId() {
        return auditUserId;
    }

    public void setAuditUserId(Integer auditUserId) {
        this.auditUserId = auditUserId;
    }

    public Date getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(Date auditTime) {
        this.auditTime = auditTime;
    }

    public String getAuditRemark() {
        return auditRemark;
    }

    public void setAuditRemark(String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public Date getInTime() {
        return inTime;
    }

    public void setInTime(Date inTime) {
        this.inTime = inTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getApplyUserName() {
        return applyUserName;
    }

    public void setApplyUserName(String applyUserName) {
        this.applyUserName = applyUserName;
    }

    public String getAuditUserName() {
        return auditUserName;
    }

    public void setAuditUserName(String auditUserName) {
        this.auditUserName = auditUserName;
    }

    public List<PurchaseItem> getItemList() {
        return itemList;
    }

    public void setItemList(List<PurchaseItem> itemList) {
        this.itemList = itemList == null ? new ArrayList<>() : itemList;
    }
}
