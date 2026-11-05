package com.office.entity;

import java.util.Date;

/**
 * 操作日志实体，对应表 t_operation_log
 * 记录操作人、所属模块、操作内容、IP 及时间
 */
public class OperationLog extends BaseEntity {

    /**
     * 操作人ID
     */
    private Integer userId;

    /**
     * 操作人姓名
     */
    private String userName;

    /**
     * 所属模块
     */
    private String module;

    /**
     * 操作内容
     */
    private String operation;

    /**
     * 操作IP
     */
    private String ip;

    public OperationLog() {
    }

    public OperationLog(Integer userId, String userName, String module, String operation, String ip) {
        this.userId = userId;
        this.userName = userName;
        this.module = module;
        this.operation = operation;
        this.ip = ip;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    @Override
    public Date getCreateTime() {
        return super.getCreateTime();
    }
}
