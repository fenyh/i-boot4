package com.i.boot.mybatis.pojo;

import com.mybatisflex.annotation.Column;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/3/13 14:35
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BaseDelEntity extends BaseUpdateTimeEntity {

    @Column(value = "is_deleted", isLogicDelete = true)
    private Long deleted;
}
