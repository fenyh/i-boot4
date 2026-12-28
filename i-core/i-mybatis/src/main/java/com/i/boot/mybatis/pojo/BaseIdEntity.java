package com.i.boot.mybatis.pojo;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.core.keygen.KeyGenerators;
import lombok.Data;

/**
 * @author : hui
 * @date : Created in 2024/3/13 11:51
 * @description :
 */
@Data
public class BaseIdEntity {


    @Id(keyType = KeyType.Generator, value = KeyGenerators.snowFlakeId)
    protected Long id;
}
