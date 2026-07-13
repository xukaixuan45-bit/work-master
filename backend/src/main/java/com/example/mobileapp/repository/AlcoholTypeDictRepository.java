package com.example.mobileapp.repository;

import com.example.mobileapp.model.AlcoholTypeDict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlcoholTypeDictRepository extends JpaRepository<AlcoholTypeDict, Integer> {
    
    /**
     * 查找所有启用的酒类类型，按排序顺序排列
     */
    List<AlcoholTypeDict> findByIsActiveTrueOrderBySortOrder();
    
    /**
     * 根据类型名称查找
     */
    Optional<AlcoholTypeDict> findByTypeName(String typeName);
    
    /**
     * 根据类型分类查找
     */
    List<AlcoholTypeDict> findByTypeCategory(String typeCategory);
    
    /**
     * 检查类型名称是否已存在
     */
    boolean existsByTypeName(String typeName);
    
    /**
     * 查找所有启用的酒类类型名称
     */
    List<String> findTypeNameByIsActiveTrueOrderBySortOrder();
}