package com.huqing.common.base;

import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collections;
import java.util.List;

/**
 * 分页通用结结构
 */
@Schema(name = "PagingDto", description = "分页通用结结构")
public class PagingDto<T> {

    @Schema(name = "list", description = "具体的数据")
    private List<T> list;

    @Schema(name = "totalPage", description = "总共多少页")
    private int totalPage;

    @Schema(name = "totalSize", description = "总共多少条")
    private int totalSize;

    public <T> PagingDto(List list, int totalPage, int totalSize) {
        if (CollectionUtils.isEmpty(list)) {
            this.list = Collections.emptyList();
        } else {
            this.list = list;
        }
        this.totalPage = totalPage;
        this.totalSize = totalSize;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        if (CollectionUtils.isEmpty(list)) {
            this.list = Collections.emptyList();
        } else {
            this.list = list;
        }
    }

    public int getTotalPage() {
        return totalPage;
    }

    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }

    public int getTotalSize() {
        return totalSize;
    }

    public void setTotalSize(int totalSize) {
        this.totalSize = totalSize;
    }
}

