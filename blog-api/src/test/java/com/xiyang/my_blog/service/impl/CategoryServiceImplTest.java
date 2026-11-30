package com.xiyang.my_blog.service.impl;

import com.xiyang.my_blog.dao.BlogCategoryMapper;
import com.xiyang.my_blog.dao.BlogMapper;
import com.xiyang.my_blog.entity.BlogCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// 验证分类业务实现直接使用 Mapper 的全部查询。
@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private BlogCategoryMapper blogCategoryMapper;

    @Mock
    private BlogMapper blogMapper;

    @Test
    void getAllCategoriesDelegatesToMapper() {
        BlogCategory category = new BlogCategory();
        category.setCategoryId(1);
        category.setCategoryName("Java");

        when(blogCategoryMapper.selectAllCategories())
                .thenReturn(List.of(category));

        CategoryServiceImpl service =
                new CategoryServiceImpl(
                        blogCategoryMapper,
                        blogMapper
                );

        List<BlogCategory> result = service.getAllCategories();

        assertEquals(1, result.size());
        assertEquals("Java", result.getFirst().getCategoryName());
        verify(blogCategoryMapper).selectAllCategories();
    }
}
