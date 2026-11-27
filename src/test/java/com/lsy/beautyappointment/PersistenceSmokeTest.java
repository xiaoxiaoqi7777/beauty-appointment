package com.lsy.beautyappointment;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lsy.beautyappointment.entity.Doctor;
import com.lsy.beautyappointment.entity.DoctorSchedule;
import com.lsy.beautyappointment.entity.PackageInfo;
import com.lsy.beautyappointment.entity.Project;
import com.lsy.beautyappointment.entity.Store;
import com.lsy.beautyappointment.entity.SysUser;
import com.lsy.beautyappointment.mapper.DoctorMapper;
import com.lsy.beautyappointment.mapper.DoctorScheduleMapper;
import com.lsy.beautyappointment.mapper.PackageInfoMapper;
import com.lsy.beautyappointment.mapper.ProjectMapper;
import com.lsy.beautyappointment.mapper.StoreMapper;
import com.lsy.beautyappointment.mapper.SysUserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 持久层冒烟测试。
 *
 * <p>验证两件事：15 个 Mapper 都被注册；演示数据能通过 MyBatis-Plus 查出来。
 * 运行前需要先执行 {@code src/main/resources/db/seed.sql}。</p>
 */
@SpringBootTest
class PersistenceSmokeTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private StoreMapper storeMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private DoctorScheduleMapper doctorScheduleMapper;

    @Autowired
    private PackageInfoMapper packageInfoMapper;

    @Test
    @DisplayName("15 个 Mapper 全部注册为 Bean")
    void allMappersRegistered() {
        Map<String, BaseMapper> mappers = context.getBeansOfType(BaseMapper.class);
        assertEquals(15, mappers.size(), "Mapper 数量应为 15，实际：" + mappers.keySet());
    }

    @Test
    @DisplayName("演示数据可查询")
    void demoDataQueryable() {
        assertTrue(storeMapper.selectCount(null) >= 2, "门店数量应不少于 2");
        assertTrue(sysUserMapper.selectCount(null) >= 3, "用户数量应不少于 3");
        assertTrue(projectMapper.selectCount(null) >= 8, "项目数量应不少于 8");
        assertTrue(doctorMapper.selectCount(null) >= 4, "医生数量应不少于 4");
        assertTrue(doctorScheduleMapper.selectCount(null) >= 24, "排班数量应不少于 24");
        assertTrue(packageInfoMapper.selectCount(null) >= 3, "套餐数量应不少于 3");

        List<Store> stores = storeMapper.selectList(null);
        assertFalse(stores.isEmpty());
        assertNotNull(stores.get(0).getStoreName());

        List<PackageInfo> packages = packageInfoMapper.selectList(null);
        assertTrue(packages.stream().anyMatch(p -> p.getValidityDays() == 90),
                "套餐有效期应为 90 天");

        List<Doctor> doctors = doctorMapper.selectList(null);
        assertTrue(doctors.stream().allMatch(d -> d.getStoreId() != null), "医生必须归属门店");

        List<DoctorSchedule> schedules = doctorScheduleMapper.selectList(null);
        assertTrue(schedules.stream().allMatch(s -> s.getMaxAppointments() != null));
    }

    @Test
    @DisplayName("驼峰与下划线映射生效")
    void camelCaseMappingWorks() {
        SysUser user = sysUserMapper.selectList(null).stream()
                .filter(u -> "customer01".equals(u.getUsername()))
                .findFirst()
                .orElseThrow();
        assertEquals("CUSTOMER", user.getRole());
        assertNotNull(user.getCreateTime(), "create_time 应映射到 createTime");
    }
}
