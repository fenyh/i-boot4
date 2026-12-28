package com.i.boot.web.core.dto;

import cn.hutool.core.convert.Convert;
import com.mybatisflex.core.paginate.Page;
import lombok.Data;

import java.util.List;

/**
 * @author : hui
 * @date : Created in 2022/6/29 15:15
 * @description :
 */
@Data
public class PageResult<T> {

    private Integer pageIndex;
    private Integer pageSize;
    private Integer size;
    private Integer pages;
    private List<T> list;

    public PageResult() {
    }

    /**
     * 适配MP分页
     *
     * @param page
     */
   /* public UPageResult(IPage<T> page) {
        this.pageIndex = Convert.toInt(page.getCurrent());
        this.pageSize = Convert.toInt(page.getSize());
        this.size = Convert.toInt(page.getTotal());
        this.pages = Convert.toInt(page.getPages());
        this.list = page.getRecords();
    }*/

    /**
     * 适配mybatisflex分页
     *
     * @param page
     */
    public PageResult(Page<T> page) {
        this.pageIndex = Convert.toInt(page.getPageNumber());
        this.pageSize = Convert.toInt(page.getPageSize());
        this.size = Convert.toInt(page.getTotalRow());
        this.pages = Convert.toInt(page.getTotalPage());
        this.list = page.getRecords();
    }
}
