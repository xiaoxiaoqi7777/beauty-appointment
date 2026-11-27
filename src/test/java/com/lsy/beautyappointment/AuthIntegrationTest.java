package com.lsy.beautyappointment;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 认证与权限集成测试（M2 验收）。
 *
 * <p>覆盖：三角色登录、未登录拦截、角色越权、门店数据隔离、注册。</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthIntegrationTest {

    private static final String CUSTOMER = "customer01";
    private static final String STORE_ADMIN = "store01";
    private static final String HEAD_ADMIN = "admin";
    private static final String PASSWORD = "123456";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    /** 登录并返回令牌 */
    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", username, "password", password))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        String token = JsonPath.read(result.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.data.token");
        assertNotNull(token, "登录应返回令牌");
        return token;
    }

    @Test
    @DisplayName("顾客登录成功，返回角色与空门店")
    void customerLogin() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", CUSTOMER, "password", PASSWORD))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.user.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.data.user.roleName").value("普通顾客"))
                .andExpect(jsonPath("$.data.user.password").doesNotExist());
    }

    @Test
    @DisplayName("门店管理员登录带出门店ID")
    void storeAdminLogin() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", STORE_ADMIN, "password", PASSWORD))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.role").value("STORE_ADMIN"))
                .andExpect(jsonPath("$.data.user.storeId").value(1))
                .andExpect(jsonPath("$.data.user.storeName").value("厦门思明旗舰店"));
    }

    @Test
    @DisplayName("密码错误返回业务码 400")
    void wrongPassword() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", CUSTOMER, "password", "wrong-password"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("账号或密码错误"));
    }

    @Test
    @DisplayName("未携带令牌访问受保护接口返回 401")
    void accessWithoutToken() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @DisplayName("携带令牌可获取当前用户")
    void meWithToken() throws Exception {
        String token = login(CUSTOMER, PASSWORD);
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value(CUSTOMER));
    }

    @Test
    @DisplayName("门店管理员只能看到自己门店")
    void storeAdminSeesOwnStoreOnly() throws Exception {
        String token = login(STORE_ADMIN, PASSWORD);
        mockMvc.perform(get("/api/stores").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(1));
    }

    @Test
    @DisplayName("门店管理员查询其他门店被拒绝（403）")
    void storeAdminCannotQueryOtherStore() throws Exception {
        String token = login(STORE_ADMIN, PASSWORD);
        mockMvc.perform(get("/api/stores").param("storeId", "2")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("总部管理员可以看到全部门店")
    void headAdminSeesAllStores() throws Exception {
        String token = login(HEAD_ADMIN, PASSWORD);
        MvcResult result = mockMvc.perform(get("/api/stores").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        int size = JsonPath.read(result.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.data.length()");
        assertEquals(2, size, "演示数据应有 2 家门店");
    }

    @Test
    @DisplayName("顾客访问账号管理被拒绝（403）")
    void customerCannotListUsers() throws Exception {
        String token = login(CUSTOMER, PASSWORD);
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("门店管理员访问账号管理被拒绝（403）")
    void storeAdminCannotListUsers() throws Exception {
        String token = login(STORE_ADMIN, PASSWORD);
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("总部管理员可分页查询账号，且不返回密码")
    void headAdminListsUsers() throws Exception {
        String token = login(HEAD_ADMIN, PASSWORD);
        mockMvc.perform(get("/api/users").param("pageSize", "5")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(3))
                .andExpect(jsonPath("$.data.records[0].password").doesNotExist());
    }

    @Test
    @DisplayName("注册新账号固定为顾客角色，并可立即登录")
    void registerNewCustomer() throws Exception {
        String username = "it" + (System.currentTimeMillis() % 100_000_000L);
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("username", username, "password", "abc123456", "nickname", "集成测试用户"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.user.role").value("CUSTOMER"))
                .andReturn();

        String token = JsonPath.read(result.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.data.token");
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value(username));

        // 注册返回的令牌应能正常使用，且新账号可再次登录
        String secondToken = login(username, "abc123456");
        assertFalse(secondToken.isBlank());
    }

    @Test
    @DisplayName("重复账号注册失败")
    void registerDuplicateUsername() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("username", CUSTOMER, "password", "abc123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("账号已存在，请更换账号"));
    }

    @Test
    @DisplayName("注册参数不合法时返回校验提示")
    void registerValidation() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", "ab", "password", "123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }
}
