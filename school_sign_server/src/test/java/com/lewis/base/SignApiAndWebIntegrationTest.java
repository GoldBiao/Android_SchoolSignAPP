package com.lewis.base;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SignApiAndWebIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testAllStaticWebPagesAndCleanedAssets() throws Exception {
        String[] pages = {
                "/login.html", "/reg.html", "/index.html",
                "/studentmanger.html", "/addStudent.html",
                "/kcmanger.html", "/krecordmanger.html",
                "/srecordmanger.html", "/terinfo.html",
                "/contance.js", "/layui/layui.js"
        };
        for (String page : pages) {
            mockMvc.perform(get(page))
                    .andExpect(status().isOk());
        }

        String contanceJs = mockMvc.perform(get("/contance.js"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(contanceJs.contains("window.location.origin"));
        assertFalse(contanceJs.contains("192.168."));

        String addStudentHtml = mockMvc.perform(get("/addStudent.html"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertFalse(addStudentHtml.contains("adsbygoogle"));
        assertFalse(addStudentHtml.contains("t.cn/RCzsdCq"));

        String terinfoHtml = mockMvc.perform(get("/terinfo.html"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertFalse(terinfoHtml.contains("adsbygoogle"));
    }

    @Test
    public void testTeacherRegisterLoginAndProfileFlow() throws Exception {
        // 1. 注册新教师（BCrypt 加密存储，不回传 pwd）
        mockMvc.perform(post("/sign/addTercher")
                        .param("name", "李测试")
                        .param("account", "TH_TEST_01")
                        .param("pwd", "654321")
                        .param("phone", "13800138000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.data.pwd").doesNotExist());

        // 2. 正确密码登录（不回传 pwd）
        MvcResult loginRes = mockMvc.perform(post("/sign/login")
                        .param("account", "TH_TEST_01")
                        .param("pwd", "654321"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.data.name", is("李测试")))
                .andExpect(jsonPath("$.data.pwd").doesNotExist())
                .andReturn();

        JsonNode body = objectMapper.readTree(loginRes.getResponse().getContentAsString());
        Integer tid = body.path("data").path("id").asInt();
        assertTrue(tid > 0);

        // 3. 错误密码登录
        mockMvc.perform(post("/sign/login")
                        .param("account", "TH_TEST_01")
                        .param("pwd", "wrong_pwd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", nullValue()));

        // 4. 查询教师信息（不回传 pwd）
        mockMvc.perform(post("/sign/getTercherInfo")
                        .param("id", String.valueOf(tid)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.account", is("TH_TEST_01")))
                .andExpect(jsonPath("$.data.pwd").doesNotExist());

        // 5. 修改教师信息（含不存在 ID 的空指针防护）
        mockMvc.perform(post("/sign/upTercher")
                        .param("id", String.valueOf(tid))
                        .param("name", "李测试-已修改")
                        .param("account", "TH_TEST_01")
                        .param("pwd", "654321")
                        .param("phone", "13900139000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)));

        mockMvc.perform(post("/sign/upTercher")
                        .param("id", "999999")
                        .param("name", "不存在"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(1)));
    }

    @Test
    public void testFileUploadSecurityAndStudentCrudFlow() throws Exception {
        // 1a. 拦截非法 HTML 上传（防存储型 XSS）
        MockMultipartFile evilHtml = new MockMultipartFile(
                "file", "evil.html", "text/html",
                "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/upload").file(evilHtml))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(1)));

        // 1b. 拦截伪造扩展名的非图片内容
        MockMultipartFile fakeJpg = new MockMultipartFile(
                "file", "fake.jpg", "image/jpeg",
                "not-a-real-jpeg".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/upload").file(fakeJpg))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(1)));

        // 1c. 合法 JPEG 魔数上传成功并重命名为 UUID
        byte[] validJpegBytes = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10};
        MockMultipartFile validJpg = new MockMultipartFile(
                "file", "test_face.jpg", "image/jpeg", validJpegBytes);
        mockMvc.perform(multipart("/upload").file(validJpg))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.data", endsWith(".jpg")))
                .andExpect(jsonPath("$.data", not(is("test_face.jpg"))));

        // 2. 新增学生
        MvcResult addRes = mockMvc.perform(post("/sign/addStudent")
                        .param("name", "赵测试")
                        .param("account", "2026001")
                        .param("banji", "软件工程1班")
                        .param("phone", "13700001111")
                        .param("pic", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.data.name", is("赵测试")))
                .andReturn();

        Integer sid = objectMapper.readTree(addRes.getResponse().getContentAsString())
                .path("data").path("id").asInt();
        assertTrue(sid > 0);

        // 3. 查询所有学生
        mockMvc.perform(post("/sign/getAllStudent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.data", not(empty())));

        // 4. 修改学生信息
        mockMvc.perform(post("/sign/upStudent")
                        .param("id", String.valueOf(sid))
                        .param("name", "赵测试-已修改")
                        .param("account", "2026001")
                        .param("banji", "软件工程2班")
                        .param("phone", "13700002222")
                        .param("pic", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.banji", is("软件工程2班")));

        // 5. 删除学生
        mockMvc.perform(post("/sign/delStudent")
                        .param("id", String.valueOf(sid)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)));
    }

    @Test
    public void testCourseAndAttendanceRecordFlow() throws Exception {
        mockMvc.perform(post("/sign/addKecheng")
                        .param("name", "人工智能导论")
                        .param("address", "3B-101")
                        .param("time", "2026-12-21 10:00")
                        .param("tid", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)));

        mockMvc.perform(post("/sign/getAllKechengByTid")
                        .param("tid", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(2))));

        mockMvc.perform(post("/sign/addRecord")
                        .param("sid", "15")
                        .param("kid", "1")
                        .param("time", "2026-12-20 14:58"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.msg", is("请勿重复签到")));

        mockMvc.perform(post("/sign/addRecord")
                        .param("sid", "15")
                        .param("kid", "2")
                        .param("time", "2026-12-21 09:58"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.msg", is("签到成功")));

        mockMvc.perform(post("/sign/getRecordBySid").param("sid", "15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", not(empty())));

        mockMvc.perform(post("/sign/getRecordByKid").param("kid", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", not(empty())));

        mockMvc.perform(post("/sign/getAllStudentRecordBYKid").param("kid", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", not(empty())));

        mockMvc.perform(post("/sign/getAllStudentRecordBYKname")
                        .param("kname", "软件工程理论")
                        .param("tid", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", not(empty())));
    }

    @Test
    public void testIntegerComparisonAboveCacheBoundary128() throws Exception {
        // 回归测试：确保 tid/sid/kid >= 128 时 Objects.equals 正常工作（原 Integer == 会静默返回空）
        mockMvc.perform(post("/sign/addKecheng")
                        .param("name", "大ID回归课程")
                        .param("address", "5A-501")
                        .param("time", "2026-12-29 10:00")
                        .param("tid", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)));

        mockMvc.perform(post("/sign/getAllKechengByTid")
                        .param("tid", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(post("/sign/addRecord")
                        .param("sid", "200")
                        .param("kid", "200")
                        .param("time", "2026-12-29 10:01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg", is("签到成功")));

        mockMvc.perform(post("/sign/getRecordBySid").param("sid", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(post("/sign/getRecordByKid").param("kid", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    public void testRemovedDeadEndpointsReturn404() throws Exception {
        mockMvc.perform(post("/sign/getAllTercher")).andExpect(status().isNotFound());
        mockMvc.perform(post("/sign/delTercher").param("id", "1")).andExpect(status().isNotFound());
        mockMvc.perform(post("/sign/faceCheck").param("img", "a.jpg")).andExpect(status().isNotFound());
    }
}
