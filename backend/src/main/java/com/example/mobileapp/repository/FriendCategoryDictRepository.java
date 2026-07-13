package com.example.mobileapp.repository;

import com.example.mobileapp.model.FriendCategoryDict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendCategoryDictRepository extends JpaRepository<FriendCategoryDict, Integer> {
    
    /**
     * 查找所有启用的朋友类别，按排序顺序排列
     */
    List<FriendCategoryDict> findByIsActiveTrueOrderBySortOrder();
    
    /**
     * 根据类别名称查找
     */
    Optional<FriendCategoryDict> findByCategoryName(String categoryName);
    
    /**
     * 检查类别名称是否已存在
     */
    boolean existsByCategoryName(String categoryName);
    
    /**
     * 查找所有启用的朋友类别名称
     */
    @Query("SELECT f.categoryName FROM FriendCategoryDict f WHERE f.isActive = true ORDER BY f.sortOrder")
    List<String> findCategoryNameByIsActiveTrueOrderBySortOrder();
}