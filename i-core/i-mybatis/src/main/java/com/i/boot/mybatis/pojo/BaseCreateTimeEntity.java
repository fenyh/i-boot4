package com.i.boot.mybatis.pojo;

import com.mybatisflex.annotation.Column;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author : hui
 * @date : Created in 2024/3/13 11:53
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BaseCreateTimeEntity extends BaseIdEntity {

    @Column(onInsertValue = "now()")
    private Date createTime;
}
