package com.lewis.base;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SignApiAndWebIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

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

        // 验证 contance.js 已移除硬编码 IP
        String contanceJs = mockMvc.perform(get("/contance.js"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(contanceJs.contains("window.location.origin"));
        assertFalse(contanceJs.contains("192.168."));

        // 验证广告代码和失效外链已清理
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
        // 1. 注册新教师
        mockMvc.perform(post("/sign/addTercher")
                        .param("name", "李测试")
                        .param("account", "TH_TEST_01")
                        .param("pwd", "654321")
                        .param("phone", "13800138000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)));

        // 2. 正确密码登录
        MvcResult loginRes = mockMvc.perform(post("/sign/login")
                        .param("account", "TH_TEST_01")
                        .param("pwd", "654321"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.data.name", is("李测试")))
                .andReturn();

        JSONObject body = JSON.parseObject(loginRes.getResponse().getContentAsString());
        Integer tid = body.getJSONObject("data").getInteger("id");
        assertNotNull(tid);

        // 3. 错误密码登录
        mockMvc.perform(post("/sign/login")
                        .param("account", "TH_TEST_01")
                        .param("pwd", "wrong_pwd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", nullValue()));

        // 4. 查询教师信息
        mockMvc.perform(post("/sign/getTercherInfo")
                        .param("id", String.valueOf(tid)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.account", is("TH_TEST_01")));

        // 5. 修改教师信息
        mockMvc.perform(post("/sign/upTercher")
                        .param("id", String.valueOf(tid))
                        .param("name", "李测试-已修改")
                        .param("account", "TH_TEST_01")
                        .param("pwd", "654321")
                        .param("phone", "13900139000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)));
    }

    @Test
    public void testFileUploadAndStudentCrudFlow() throws Exception {
        // 1. 测试文件上传到相对路径 uploads 目录
        MockMultipartFile file = new MockMultipartFile(
                "file", "test_face.jpg", "image/jpeg",
                "fake-jpeg-bytes".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.data", is("test_face.jpg")));

        // 2. 测试新增学生（空 pic 跳过百度云外部调用，纯测入库流程）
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

        Integer sid = JSON.parseObject(addRes.getResponse().getContentAsString())
                .getJSONObject("data").getInteger("id");
        assertNotNull(sid);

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
        // 1. 添加课程
        mockMvc.perform(post("/sign/addKecheng")
                        .param("name", "人工智能导论")
                        .param("address", "3B-101")
                        .param("time", "2026-12-21 10:00")
                        .param("tid", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)));

        // 2. 按教师查询课程
        mockMvc.perform(post("/sign/getAllKechengByTid")
                        .param("tid", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(2))));

        // 3a. 重复签到同一课程应被拦截，不产生脏数据
        mockMvc.perform(post("/sign/addRecord")
                        .param("sid", "15")
                        .param("kid", "1")
                        .param("time", "2026-12-20 14:58"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.msg", is("请勿重复签到")));

        // 3b. 对新课程 (kid=2) 正常签到
        mockMvc.perform(post("/sign/addRecord")
                        .param("sid", "15")
                        .param("kid", "2")
                        .param("time", "2026-12-21 09:58"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.msg", is("签到成功")));

        // 4. 按学生/按课程查签到记录及统计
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
    public void testRemovedDeadEndpointsReturn404() throws Exception {
        mockMvc.perform(post("/sign/getAllTercher")).andExpect(status().isNotFound());
        mockMvc.perform(post("/sign/delTercher").param("id", "1")).andExpect(status().isNotFound());
        mockMvc.perform(post("/sign/faceCheck").param("img", "a.jpg")).andExpect(status().isNotFound());
    }
}
