package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.UserCarInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserCarInfoMapper extends BaseMapper<UserCarInfo> {

    UserCarInfo selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    List<UserCarInfo> selectByUserId(@Param("userId") Long userId);

    List<UserCarInfo> selectPageByUserId(@Param("userId") Long userId, @Param("startIndex") Integer startIndex, @Param("pageSize") Integer pageSize);

    Integer selectNumByUserId(@Param("userId") Long userId);

    UserCarInfo selectByUserIdAndName(@Param("userId") Long userId, @Param("name") String name, @Param("excludeId") Long excludeId);

    UserCarInfo selectByUserIdAndLicensePlateNumber(@Param("userId") Long userId, @Param("licensePlateNumber") String licensePlateNumber, @Param("excludeId") Long excludeId);

    UserCarInfo selectDefaultByUserId(@Param("userId") Long userId);

    Integer clearDefaultByUserId(@Param("userId") Long userId);

    Integer updateIsDefault(@Param("id") Long id, @Param("isDefault") Integer isDefault);
}
