
package com.tetraxchange.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tetraxchange.common.Identity;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface IdentityMapper extends BaseMapper<Identity> {

    // ========================================
    // LOCK IDENTITY DURING USERNAME CHANGE
    // ========================================

    @Select("""
            SELECT *
            FROM `identity`
            WHERE id = #{id}
            FOR UPDATE
            """)
    Identity lockIdentity(
            @Param("id") Integer id
    );

    // ========================================
    // CHECK USER PROFILE
    // ========================================

    @Select("""
            SELECT COUNT(*)
            FROM `user`
            WHERE identity_id = #{identityId}
            """)
    int countUserProfile(
            @Param("identityId") Integer identityId
    );

    // ========================================
    // UPDATE IDENTITY USERNAME
    // ========================================

    @Update("""
            UPDATE `identity`
            SET username = #{username}
            WHERE id = #{id}
              AND is_active = 1
            """)
    int updateIdentityUsername(
            @Param("id") Integer id,
            @Param("username") String username
    );

    // ========================================
    // SYNCHRONIZE PUBLIC PROFILE USERNAME
    // ========================================

    @Update("""
            UPDATE `user`
            SET username = #{username}
            WHERE identity_id = #{identityId}
            """)
    int updateProfileUsername(
            @Param("identityId") Integer identityId,
            @Param("username") String username
    );
}
