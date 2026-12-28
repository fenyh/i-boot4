package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BasePageDto;


import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/4/7 17:58
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysNoticePageDto extends BasePageDto {

    /**
     * 标题
     */
    private String title;
    /**
     * 公告类型key
     */
    private String dicNotice;
}
