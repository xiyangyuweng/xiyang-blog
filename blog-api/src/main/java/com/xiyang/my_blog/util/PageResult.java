//这是博客项目里**统一分页返回对象**，专门给 Controller 返回分页数据给前端用的。


package com.xiyang.my_blog.util;


import java.util.List;
import lombok.Data;

//这里不适合使用@Data
@Data

//这里学着用了一下泛型，应该是防爆的
public final class PageResult<T> {

    //总记录数
    private final int totalCount;
    //每页记录数
    private final int pageSize;
    //总页数
    private final int totalPage;
    //当前页数
    private final int currPage;
    //列表数据,注意这里的T是通用的，所以，外面传入的T是传入到这里
    private final List<T> list;

    /*
     * 分页构造方法
     *
     * @param list       列表数据
     * @param totalCount 总记录数
     * @param pageSize   每页记录数
     * @param currPage   当前页数
     */
    public PageResult(List<T> list, int totalCount, int pageSize, int currPage) {
        this.list = list;
        this.totalCount = totalCount;
        this.pageSize = pageSize;
        this.currPage = currPage;
        this.totalPage = (int) Math.ceil((double) totalCount / pageSize);
    }
}
