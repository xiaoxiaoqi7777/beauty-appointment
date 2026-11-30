package com.lsy.beautyappointment;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 阶段 3 集成测试：门店、分类、项目、医生、排班的 CRUD 与权限/门店隔离。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class Stage3CrudTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;
    private String storeToken;
    private String customerToken;

    @BeforeEach
    void login() throws Exception {
        adminToken = tokenOf("admin");
        storeToken = tokenOf("store01");
        customerToken = tokenOf("customer01");
    }

    private String tokenOf(String username) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", username, "password", "123456"))))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.data.token");
    }

    private String body(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private String auth(String token) {
        return "Bearer " + token;
    }

    // ------------------------------------------------------------------ 门店

    @Test
    @DisplayName("总部新增、修改、停业门店")
    void headAdminManagesStore() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/stores")
                        .header("Authorization", auth(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("storeName", "测试新增门店", "address", "测试地址 1 号",
                                "phone", "0592-9999999", "businessHours", "09:00-18:00"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value(1))
                .andReturn();
        Integer id = JsonPath.read(created.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.data.id");

        mockMvc.perform(put("/api/stores/" + id)
                        .header("Authorization", auth(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("storeName", "测试改名门店", "address", "测试地址 2 号"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.storeName").value("测试改名门店"));

        mockMvc.perform(patch("/api/stores/" + id + "/status")
                        .header("Authorization", auth(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("status", 0))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/stores/" + id).header("Authorization", auth(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value(0));
    }

    @Test
    @DisplayName("门店管理员不能新增或停业门店")
    void storeAdminCannotManageStore() throws Exception {
        mockMvc.perform(post("/api/stores")
                        .header("Authorization", auth(storeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("storeName", "越权门店", "address", "地址"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/stores/1/status")
                        .header("Authorization", auth(storeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("status", 0))))
                .andExpect(status().isForbidden());
    }

    // ------------------------------------------------------------------ 分类

    @Test
    @DisplayName("总部维护项目分类")
    void categoryCrud() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/project-categories")
                        .header("Authorization", auth(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("categoryName", "测试分类", "sort", 9))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value(1))
                .andReturn();
        Integer id = JsonPath.read(created.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.data.id");

        mockMvc.perform(put("/api/project-categories/" + id)
                        .header("Authorization", auth(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("categoryName", "测试分类改名", "sort", 8))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.categoryName").value("测试分类改名"));

        mockMvc.perform(get("/api/project-categories").header("Authorization", auth(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.id == " + id + ")]").exists());

        mockMvc.perform(patch("/api/project-categories/" + id + "/status")
                        .header("Authorization", auth(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("status", 0))))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("门店管理员不能维护分类")
    void storeAdminCannotManageCategory() throws Exception {
        mockMvc.perform(post("/api/project-categories")
                        .header("Authorization", auth(storeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("categoryName", "越权分类"))))
                .andExpect(status().isForbidden());
    }

    // ------------------------------------------------------------------ 项目

    @Test
    @DisplayName("项目新增后下架，顾客看不到、总部看得到")
    void projectCrudAndCustomerVisibility() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/projects")
                        .header("Authorization", auth(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("categoryId", 1, "projectName", "测试项目唯一名",
                                "price", 99.00, "duration", 30))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.categoryName").value("面部护理"))
                .andReturn();
        Integer id = JsonPath.read(created.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.data.id");

        mockMvc.perform(patch("/api/projects/" + id + "/status")
                        .header("Authorization", auth(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("status", 0))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/projects").param("keyword", "测试项目唯一名")
                        .header("Authorization", auth(customerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0));

        mockMvc.perform(get("/api/projects").param("keyword", "测试项目唯一名")
                        .header("Authorization", auth(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    @DisplayName("项目分类不存在时新增失败")
    void projectWithInvalidCategory() throws Exception {
        mockMvc.perform(post("/api/projects")
                        .header("Authorization", auth(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("categoryId", 99999, "projectName", "无分类项目", "price", 10))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("项目分类不存在"));
    }

    @Test
    @DisplayName("顾客不能维护项目")
    void customerCannotCreateProject() throws Exception {
        mockMvc.perform(post("/api/projects")
                        .header("Authorization", auth(customerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("categoryId", 1, "projectName", "越权项目", "price", 1))))
                .andExpect(status().isForbidden());
    }

    // ------------------------------------------------------------------ 医生

    @Test
    @DisplayName("门店管理员新增医生默认落在本店")
    void storeAdminCreatesDoctorInOwnStore() throws Exception {
        mockMvc.perform(post("/api/doctors")
                        .header("Authorization", auth(storeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("doctorName", "测试医生甲", "title", "主治医师"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.storeId").value(1))
                .andExpect(jsonPath("$.data.storeName").value("厦门思明旗舰店"))
                .andExpect(jsonPath("$.data.status").value(1));
    }

    @Test
    @DisplayName("门店管理员不能给其他门店新增医生")
    void storeAdminCannotCreateDoctorForOtherStore() throws Exception {
        mockMvc.perform(post("/api/doctors")
                        .header("Authorization", auth(storeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("doctorName", "越权医生", "storeId", 2))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("门店管理员看到的医生全部属于本店")
    void doctorListScopedForStoreAdmin() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/doctors").param("pageSize", "50")
                        .header("Authorization", auth(storeToken)))
                .andExpect(status().isOk())
                .andReturn();
        List<Integer> storeIds = JsonPath.read(
                result.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.data.records[*].storeId");
        assertTrue(storeIds.size() >= 2, "本店应至少有两名医生");
        assertTrue(storeIds.stream().allMatch(id -> id == 1), "不应出现其他门店的医生：" + storeIds);
    }

    @Test
    @DisplayName("总部可以跨门店查询医生")
    void headAdminSeesDoctorsOfAllStores() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/doctors").param("pageSize", "50")
                        .header("Authorization", auth(adminToken)))
                .andExpect(status().isOk())
                .andReturn();
        List<Integer> storeIds = JsonPath.read(
                result.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.data.records[*].storeId");
        assertTrue(storeIds.contains(1) && storeIds.contains(2), "总部应看到两家门店的医生：" + storeIds);
    }

    @Test
    @DisplayName("顾客不能新增医生")
    void customerCannotCreateDoctor() throws Exception {
        mockMvc.perform(post("/api/doctors")
                        .header("Authorization", auth(customerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("doctorName", "越权医生"))))
                .andExpect(status().isForbidden());
    }

    // ------------------------------------------------------------------ 排班

    @Test
    @DisplayName("批量设置排班，重复时段被拒绝")
    void scheduleBatchCreateAndConflict() throws Exception {
        Map<String, Object> form = Map.of(
                "doctorId", 1,
                "scheduleDate", "2026-12-20",
                "slots", List.of(
                        Map.of("startTime", "10:00:00", "endTime", "11:00:00", "maxAppointments", 2),
                        Map.of("startTime", "14:00:00", "endTime", "15:00:00", "maxAppointments", 3)));

        mockMvc.perform(post("/api/schedules/batch")
                        .header("Authorization", auth(storeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(form)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].doctorName").value("张雅琴"))
                .andExpect(jsonPath("$.data[0].storeName").value("厦门思明旗舰店"));

        // 再提交一次，10:00 时段已存在
        mockMvc.perform(post("/api/schedules/batch")
                        .header("Authorization", auth(storeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of(
                                "doctorId", 1,
                                "scheduleDate", "2026-12-20",
                                "slots", List.of(Map.of("startTime", "10:00:00",
                                        "endTime", "11:30:00", "maxAppointments", 2))))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("排班冲突：10:00 已有排班"));
    }

    @Test
    @DisplayName("结束时间早于开始时间被拒绝")
    void scheduleInvalidTimeRange() throws Exception {
        mockMvc.perform(post("/api/schedules/batch")
                        .header("Authorization", auth(storeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of(
                                "doctorId", 1,
                                "scheduleDate", "2026-12-21",
                                "slots", List.of(Map.of("startTime", "15:00:00",
                                        "endTime", "14:00:00", "maxAppointments", 2))))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("门店管理员不能给其他门店医生排班")
    void storeAdminCannotScheduleOtherStoreDoctor() throws Exception {
        mockMvc.perform(post("/api/schedules/batch")
                        .header("Authorization", auth(storeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of(
                                "doctorId", 3,
                                "scheduleDate", "2026-12-22",
                                "slots", List.of(Map.of("startTime", "09:00:00",
                                        "endTime", "10:00:00", "maxAppointments", 1))))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("顾客不能设置排班，但可以查询可约时段")
    void customerCanReadButNotWriteSchedule() throws Exception {
        mockMvc.perform(post("/api/schedules/batch")
                        .header("Authorization", auth(customerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("doctorId", 1, "scheduleDate", "2026-12-23",
                                "slots", List.of(Map.of("startTime", "09:00:00",
                                        "endTime", "10:00:00", "maxAppointments", 1))))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/schedules").param("doctorId", "1")
                        .header("Authorization", auth(customerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(org.hamcrest.Matchers.greaterThan(0)));
    }

    @Test
    @DisplayName("排班列表带出医生姓名与门店名称")
    void scheduleListEnriched() throws Exception {
        mockMvc.perform(get("/api/schedules").param("doctorId", "1").param("dateFrom", "2026-11-27")
                        .param("dateTo", "2026-12-31")
                        .header("Authorization", auth(managerTokenOrStore())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].doctorId").value(1))
                .andExpect(jsonPath("$.data[0].doctorName").value("张雅琴"))
                .andExpect(jsonPath("$.data[0].storeName").value("厦门思明旗舰店"));
    }

    private String managerTokenOrStore() {
        return storeToken;
    }
}
