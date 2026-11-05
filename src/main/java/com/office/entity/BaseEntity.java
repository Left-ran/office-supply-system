package com.office.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 实体基类：所有表都包含主键 id 与创建时间 create_time
 * DBUtils 的 GenerousBeanProcessor 会自动把 create_time 映射到 createTime
 */
public class BaseEntity implements Serializable {

    /**
     * 主键
     */
    private Integer id;

    /**
     * 创建时间
     */
    private Date createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
