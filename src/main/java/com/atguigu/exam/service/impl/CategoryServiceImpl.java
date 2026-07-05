package com.atguigu.exam.service.impl;


import com.atguigu.exam.entity.Category;
import com.atguigu.exam.entity.Question;
import com.atguigu.exam.mapper.CategoryMapper;
import com.atguigu.exam.mapper.QuestionMapper;
import com.atguigu.exam.service.CategoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Slf4j
@Service
@CrossOrigin
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
    /**
     *
     * @return
     */
    @Autowired
    private QuestionMapper questionMapper;
    @Override
    public List<Category> findCategoryList() {

        // 1 query all categories from the database
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Category::getSort);
        List<Category> categories = this.list(queryWrapper);
        log.info("find category list successfully, size: {}", categories.size());

        // 2 use QuestionMapper to group by category_id
        List<Map<String,Long>> mapList = questionMapper.selectCategoryQuestionCount();

        Map<Long,Long> countMap = mapList.stream().collect(Collectors.toMap(m->m.get("category_id"), m->m.get("question_count")));

        for (Category category : categories) {
            Long count = countMap.get(category.getId());
            category.setCount(count == null ? 0 : count);
        }
        return categories;
    }

    @Override
    public List<Category> findCategoryTree() {
        // 1 query all categories from the database
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Category::getSort);
        List<Category> categories = this.list(queryWrapper);
        log.info("find category tree successfully, size: {}", categories.size());
        // 2 use QuestionMapper to group by category_id
        List<Map<String,Long>> mapList = questionMapper.selectCategoryQuestionCount();
        Map<Long,Long> countMap = mapList.stream().collect(Collectors.toMap(m->m.get("category_id"), m->m.get("question_count")));
        // 3 assign question count to each category
        for (Category category : categories) {
            Long count = category.getId();
            category.setCount(countMap.getOrDefault(count,0L));
        }
        // 4group the categories by parentid
        Map<Long,List<Category>> categoryMap = categories.stream().collect(Collectors.groupingBy(Category::getParentId));

        //5 select the top-level category
        List<Category> parentCategoryList = categories.stream().filter(c -> c.getParentId() == 0).collect(Collectors.toList());

        // 6 assign children to each parent category
        for(Category parentCategory : parentCategoryList){
            List<Category> sonCategoryList= categoryMap.getOrDefault(parentCategory.getId(),new ArrayList<>());
            parentCategory.setChildren(sonCategoryList);
            //count
            Long sonCount = sonCategoryList.stream().collect(Collectors.summingLong(c -> c.getCount()));
            parentCategory.setCount(parentCategory.getCount() + sonCount);
        }
        return parentCategoryList;
    }

    @Override
    public void saveCategory(Category category) {
        //can not add category with same name
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getParentId,category.getParentId());
        queryWrapper.eq(Category::getName,category.getName());
        long count = count(queryWrapper);
        if(count>0){
            throw new RuntimeException("category name already exits");
        }
        save(category);
    }

    @Override
    public void updateCategory(Category category) {
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getParentId,category.getParentId());
        queryWrapper.eq(Category::getName,category.getName());
        queryWrapper.ne(Category::getId,category.getId());
        long count = count(queryWrapper);
        if(count>0){
            throw new RuntimeException("category name already exits");
        }
        updateById(category);
    }

    @Override
    public void removeCategory(Long id) {
        // if already been deleted
        Category category = getById(id);
        if(category == null){
            throw new RuntimeException("category not found");
        }
        //1 not allowed to delete top level category
        if(category.getParentId() == 0){
            throw new RuntimeException("can not delete top level category");
        }
        //2 judge exist question with this category
        LambdaQueryWrapper<Question> questionLambdaQueryWrapper = new LambdaQueryWrapper<>();
        questionLambdaQueryWrapper.eq(Question::getCategoryId,id);
        long count = questionMapper.selectCount(questionLambdaQueryWrapper);
        if (count > 0) {
            throw new RuntimeException("can not delete category with questions");
        }
        //3 delete category
        removeById(id);
    }
}