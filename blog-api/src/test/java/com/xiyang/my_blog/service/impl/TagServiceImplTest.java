package com.xiyang.my_blog.service.impl;

import com.xiyang.my_blog.dao.BlogTagMapper;
import com.xiyang.my_blog.dao.BlogTagRelationMapper;
import com.xiyang.my_blog.entity.BlogTagCount;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// 验证热门标签业务使用 Mapper 的统计查询。
@ExtendWith(MockitoExtension.class)
class TagServiceImplTest {

    @Mock
    private BlogTagMapper blogTagMapper;

    @Mock
    private BlogTagRelationMapper blogTagRelationMapper;

    @Test
    void getBlogTagCountForIndexDelegatesToMapper() {
        BlogTagCount count = new BlogTagCount();
        count.setTagId(1);
        count.setTagName("Java");
        count.setTagCount(3);

        when(blogTagMapper.getTagCount())
                .thenReturn(List.of(count));

        TagServiceImpl service =
                new TagServiceImpl(
                        blogTagMapper,
                        blogTagRelationMapper
                );

        List<BlogTagCount> result =
                service.getBlogTagCountForIndex();

        assertEquals(1, result.size());
        assertEquals(3, result.getFirst().getTagCount());
        verify(blogTagMapper).getTagCount();
    }
}
