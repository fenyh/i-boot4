package com.i.boot.mybatis.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/3/13 11:53
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BaseAuditEntity extends BaseDelEntity {

    private Long createUserId;
    private Long updateUserId;
    private String createUserName;
    private String updateUserName;
}
