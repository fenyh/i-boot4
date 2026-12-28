package com.i.boot.system.base.dto;

import com.mybatisflex.annotation.ColumnAlias;
import lombok.Data;

import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/4/1 18:47
 * @description :
 */
@Data
public class SysDicTypeEnumOutDto {

    public List<SysDicDataEnumOutDto> dicDataList;

    private Long id;
    /**
     * 字典编码 id,code,dic_name as name,
     */
    private String code;

    private String name;

    private String dicStatus;

    private String isSystem;

    @Data
    public static final class SysDicDataEnumOutDto {

        @ColumnAlias("sysDicDataId")
        private Long id;
        /**
         * 字典类型
         */
        private String dicTypeCode;

        /**
         * 字典显示名
         */
        private String dicName;
        /**
         * 字典值
         */
        private String dicValue;

        private String remark;
        @ColumnAlias("dicStatusId")
        private String dicStatus;

        private Integer firstSort;

    }
}
