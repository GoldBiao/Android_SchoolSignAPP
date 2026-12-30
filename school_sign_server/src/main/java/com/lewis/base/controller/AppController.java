package com.lewis.base.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lewis.base.config.Contance;
import com.lewis.base.entity.*;
import com.lewis.base.mapper.*;
import com.lewis.base.utils.AuthService;
import com.lewis.base.utils.Base64Util;
import com.lewis.base.utils.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

@RestController
@RequestMapping(value = "/sign")
public class AppController {
    private static final Pattern NON_DIGIT = Pattern.compile("[^0-9]");
    private static final DateTimeFormatter SIGN_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    TercherMapper tercherMapper;
    @Autowired
    KechengMapper kechengMapper;
    @Autowired
    StucentMapper stucentMapper;
    @Autowired
    SrecordMapper srecordMapper;

    // 用户信息
    @RequestMapping(value = "/getTercherInfo", method = RequestMethod.POST)
    public ComResult<Tercher> getTercherInfo(int id) {
        Tercher tercher = tercherMapper.selectByPrimaryKey(id);
        ComResult<Tercher> result = new ComResult<>();
        result.setCode(0);
        result.setData(tercher);
        result.setMsg("success");
        return result;
    }

    // 注册
    @RequestMapping(value = "/addTercher", method = RequestMethod.POST)
    public ComResult<Tercher> addTercher(String name, String account, String pwd, String phone) {
        ComResult<Tercher> result = new ComResult<>();
        if (account == null || account.trim().isEmpty() || pwd == null || pwd.trim().length() < 6) {
            result.setCode(1);
            result.setMsg("账号不能为空且密码至少6位");
            return result;
        }
        Tercher existing = tercherMapper.check(account);
        if (existing != null) {
            result.setMsg("账户已存在");
            result.setCode(0);
            return result;
        }
        Tercher tercher = new Tercher();
        tercher.setName(name);
        tercher.setPhone(phone);
        tercher.setAccount(account);
        tercher.setPwd(passwordEncoder.encode(pwd.trim()));

        int i = tercherMapper.insert(tercher);
        if (i == 1) {
            result.setMsg("注册成功");
            result.setData(tercher);
        } else {
            result.setMsg("faile");
        }
        result.setCode(0);
        return result;
    }

    // 登录
    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public ComResult<Tercher> login(String account, String pwd) {
        ComResult<Tercher> result = new ComResult<>();
        result.setCode(0);
        if (account == null || pwd == null) {
            result.setMsg("账号或密码错误");
            result.setData(null);
            return result;
        }
        Tercher dbUser = tercherMapper.check(account);
        if (dbUser == null || !matchesAndUpgradeIfLegacy(dbUser, pwd)) {
            result.setMsg("账号或密码错误");
            result.setData(null);
            return result;
        }
        result.setMsg("登录成功");
        result.setData(dbUser);
        return result;
    }

    private boolean matchesAndUpgradeIfLegacy(Tercher dbUser, String rawPwd) {
        String stored = dbUser.getPwd();
        if (stored == null) {
            return false;
        }
        if (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPwd, stored);
        }
        if (stored.equals(rawPwd)) {
            dbUser.setPwd(passwordEncoder.encode(rawPwd));
            tercherMapper.updateByPrimaryKey(dbUser);
            return true;
        }
        return false;
    }

    // 修改教师信息
    @RequestMapping(value = "/upTercher", method = RequestMethod.POST)
    public ComResult<Tercher> upTercher(String name, String account, String pwd, String phone, Integer id) {
        ComResult<Tercher> result = new ComResult<>();
        if (id == null) {
            result.setCode(1);
            result.setMsg("教师ID不能为空");
            return result;
        }
        Tercher tercher = tercherMapper.selectByPrimaryKey(id);
        if (tercher == null) {
            result.setCode(1);
            result.setMsg("教师不存在");
            return result;
        }
        tercher.setName(name);
        tercher.setPhone(phone);
        tercher.setAccount(account);
        if (pwd != null && !pwd.trim().isEmpty()) {
            tercher.setPwd(passwordEncoder.encode(pwd.trim()));
        }
        int i = tercherMapper.updateByPrimaryKey(tercher);
        if (i == 1) {
            result.setMsg("修改成功");
        } else {
            result.setMsg("faile");
        }
        result.setCode(0);
        return result;
    }

    // 所有的学生
    @RequestMapping(value = "/getAllStudent", method = RequestMethod.POST)
    public ComResult<List<Stucent>> getAllStudent() {
        List<Stucent> stucents = stucentMapper.selectAll();
        ComResult<List<Stucent>> result = new ComResult<>();
        result.setCode(0);
        result.setCount(stucents.size());
        result.setData(stucents);
        result.setMsg("success");
        return result;
    }

    // 添加学生
    @RequestMapping(value = "/addStudent", method = RequestMethod.POST)
    public ComResult<Stucent> addStudent(String name, String account, String banji, String phone, String pic) throws Exception {
        ComResult<Stucent> result = new ComResult<>();
        Stucent stucent = new Stucent();
        stucent.setName(name);
        stucent.setPhone(phone);
        stucent.setAccount(account);
        stucent.setBanji(banji);
        stucent.setPic(pic);

        int i = stucentMapper.insert(stucent);
        if (i == 1) {
            result.setMsg("添加成功");
            if (pic != null && !pic.trim().isEmpty()) {
                String[] split = pic.split("/");
                String s = split[split.length - 1];
                java.io.File picFile = Contance.resolveUploadFile(s);
                if (picFile.exists()) {
                    byte[] bytes = FileUtil.readFileByBytes(picFile.getAbsolutePath());
                    String encode = Base64Util.encode(bytes);
                    AuthService.add(stucent.getId() + "", encode, name);
                }
            }
            result.setData(stucent);
        } else {
            result.setMsg("faile");
        }
        result.setCode(0);
        return result;
    }

    // 修改学生
    @RequestMapping(value = "/upStudent", method = RequestMethod.POST)
    public ComResult<Stucent> upStudent(String name, String account, String banji, String phone, String pic, Integer id) throws Exception {
        ComResult<Stucent> result = new ComResult<>();
        if (id == null) {
            result.setCode(1);
            result.setMsg("学生ID不能为空");
            return result;
        }
        Stucent stucent = stucentMapper.selectByPrimaryKey(id);
        if (stucent == null) {
            result.setCode(1);
            result.setMsg("学生不存在");
            return result;
        }
        stucent.setName(name);
        stucent.setPhone(phone);
        stucent.setAccount(account);
        stucent.setBanji(banji);
        stucent.setPic(pic);

        int i = stucentMapper.updateByPrimaryKey(stucent);
        if (i == 1) {
            result.setMsg("修改成功");
            result.setData(stucent);
            if (pic != null && !pic.trim().isEmpty()) {
                String[] split = pic.split("/");
                String s = split[split.length - 1];
                java.io.File picFile = Contance.resolveUploadFile(s);
                if (picFile.exists()) {
                    byte[] bytes = FileUtil.readFileByBytes(picFile.getAbsolutePath());
                    String encode = Base64Util.encode(bytes);
                    AuthService.faceUpdate(stucent.getId() + "", encode, name);
                }
            }
        } else {
            result.setMsg("faile");
        }
        result.setCode(0);
        return result;
    }

    // 删除学生
    @RequestMapping(value = "/delStudent", method = RequestMethod.POST)
    public ComResult<Void> delStudent(Integer id) {
        int i = stucentMapper.deleteByPrimaryKey(id);
        ComResult<Void> result = new ComResult<>();
        if (i == 1) {
            result.setMsg("success");
        } else {
            result.setMsg("faile");
        }
        result.setCode(0);
        return result;
    }

    // 添加课程
    @RequestMapping(value = "/addKecheng", method = RequestMethod.POST)
    public ComResult<Kecheng> addKecheng(String name, String address, String time, Integer tid) {
        ComResult<Kecheng> result = new ComResult<>();
        Kecheng kecheng = new Kecheng();
        kecheng.setName(name);
        kecheng.setAddress(address);
        kecheng.setTime(time);
        kecheng.setTid(tid);

        int i = kechengMapper.insert(kecheng);
        if (i == 1) {
            result.setMsg("添加成功");
            result.setData(kecheng);
        } else {
            result.setMsg("faile");
        }
        result.setCode(0);
        return result;
    }

    // 所有的课程
    @RequestMapping(value = "/getAllKecheng", method = RequestMethod.POST)
    public ComResult<List<Kecheng>> getAllKecheng() {
        List<Kecheng> kechengs = kechengMapper.selectAll();
        ComResult<List<Kecheng>> result = new ComResult<>();
        result.setCode(0);
        result.setCount(kechengs.size());
        result.setData(kechengs);
        result.setMsg("success");
        return result;
    }

    // 老师的发布课程
    @RequestMapping(value = "/getAllKechengByTid", method = RequestMethod.POST)
    public ComResult<List<Kecheng>> getAllKechengByTid(Integer tid) throws Exception {
        List<Kecheng> kechengs = kechengMapper.selectAll();
        List<Stucent> stucents = stucentMapper.selectAll();
        List<Kecheng> kechengList = new ArrayList<>();
        for (Kecheng kecheng : kechengs) {
            if (Objects.equals(kecheng.getTid(), tid)) {
                ComResult<List<Srecord>> srecordS = getRecordByKid(kecheng.getId());
                SignNum signNum = new SignNum();
                signNum.total = stucents.size();
                signNum.oknum = srecordS.getData().size();
                signNum.nonum = signNum.total - signNum.oknum;
                kecheng.setSignNum(signNum);
                kechengList.add(kecheng);
            }
        }
        ComResult<List<Kecheng>> result = new ComResult<>();
        result.setCode(0);
        result.setCount(kechengList.size());
        result.setData(kechengList);
        result.setMsg("success");
        return result;
    }

    // 所有的学生
    @RequestMapping(value = "/getAllStudentRecordBYKid", method = RequestMethod.POST)
    public ComResult<List<Stucent>> getAllStudentRecordBYKid(Integer kid) {
        List<Stucent> stucents = stucentMapper.selectAll();
        for (Stucent stucent : stucents) {
            Srecord srecord = new Srecord();
            srecord.setKid(kid);
            srecord.setSid(stucent.getId());
            Srecord srecord1 = srecordMapper.getRecord(srecord);
            stucent.setSrecord(srecord1);
        }
        ComResult<List<Stucent>> result = new ComResult<>();
        result.setCode(0);
        result.setCount(stucents.size());
        result.setData(stucents);
        result.setMsg("success");
        return result;
    }

    // 按课程名统计考勤
    @RequestMapping(value = "/getAllStudentRecordBYKname", method = RequestMethod.POST)
    public ComResult<List<TjBean>> getAllStudentRecordBYKname(String kname, Integer tid) {
        List<TjBean> tjBeans = new ArrayList<>();
        List<Stucent> stucents = stucentMapper.selectAll();
        Kecheng queryKc = new Kecheng();
        queryKc.setTid(tid);
        queryKc.setName(kname);
        List<Kecheng> kcList = kechengMapper.getKcList(queryKc);

        for (Stucent stucent : stucents) {
            TjBean tjBean = new TjBean();
            tjBean.setStucent(stucent);
            if (!kcList.isEmpty()) {
                tjBean.setTotal(kcList.size());
                int zcnum = 0;
                int cdnum = 0;
                int wdnum = 0;
                for (Kecheng kecheng1 : kcList) {
                    Srecord srecord = new Srecord();
                    srecord.setKid(kecheng1.getId());
                    srecord.setSid(stucent.getId());
                    Srecord srecord1 = srecordMapper.getRecord(srecord);
                    if (srecord1 == null) {
                        wdnum += 1;
                    } else {
                        zcnum += 1;
                        long rtime = parseTimeDigits(srecord1.getTime());
                        long ktime = parseTimeDigits(kecheng1.getTime());
                        if (rtime > ktime) {
                            cdnum += 1;
                        }
                    }
                }
                tjBean.setWdnum(wdnum);
                tjBean.setZcnum(zcnum);
                tjBean.setCdnum(cdnum);
            } else {
                tjBean.setTotal(0);
                tjBean.setWdnum(0);
                tjBean.setZcnum(0);
                tjBean.setCdnum(0);
            }
            tjBeans.add(tjBean);
        }
        ComResult<List<TjBean>> result = new ComResult<>();
        result.setCode(0);
        result.setCount(tjBeans.size());
        result.setData(tjBeans);
        result.setMsg("success");
        return result;
    }

    public String getNumeric(String str) {
        if (str == null) {
            return "";
        }
        return NON_DIGIT.matcher(str).replaceAll("").trim();
    }

    private long parseTimeDigits(String str) {
        String digits = getNumeric(str);
        return digits.isEmpty() ? 0L : Long.parseLong(digits);
    }

    // 添加签到（含防重复签到校验，避免 MyBatis getRecord 查出多条报错）
    @RequestMapping(value = "/addRecord", method = RequestMethod.POST)
    public ComResult<Void> addRecord(Integer sid, String time, Integer kid) {
        ComResult<Void> result = new ComResult<>();
        Srecord query = new Srecord();
        query.setSid(sid);
        query.setKid(kid);
        if (srecordMapper.getRecord(query) != null) {
            result.setCode(0);
            result.setMsg("请勿重复签到");
            return result;
        }

        Srecord srecord = new Srecord();
        String signTime = (time == null || time.trim().isEmpty())
                ? LocalDateTime.now().format(SIGN_TIME_FORMAT)
                : time;
        srecord.setTime(signTime);
        srecord.setSid(sid);
        srecord.setKid(kid);
        int i = srecordMapper.insert(srecord);
        if (i == 1) {
            result.setMsg("签到成功");
        } else {
            result.setMsg("faile");
        }
        result.setCode(0);
        return result;
    }

    // 获取学生的签到记录
    @RequestMapping(value = "/getRecordBySid", method = RequestMethod.POST)
    public ComResult<List<Srecord>> getRecordBySid(Integer sid) {
        List<Srecord> srecords = srecordMapper.selectAll();
        List<Srecord> srecordList = new ArrayList<>();
        for (Srecord srecord : srecords) {
            if (Objects.equals(srecord.getSid(), sid)) {
                srecord.setKecheng(kechengMapper.selectByPrimaryKey(srecord.getKid()));
                srecordList.add(srecord);
            }
        }
        ComResult<List<Srecord>> result = new ComResult<>();
        result.setData(srecordList);
        result.setCode(0);
        return result;
    }

    // 获取课程的签到记录
    @RequestMapping(value = "/getRecordByKid", method = RequestMethod.POST)
    public ComResult<List<Srecord>> getRecordByKid(Integer kid) {
        List<Srecord> srecords = srecordMapper.selectAll();
        List<Srecord> srecordList = new ArrayList<>();
        for (Srecord srecord : srecords) {
            if (Objects.equals(srecord.getKid(), kid)) {
                srecord.setStucent(stucentMapper.selectByPrimaryKey(srecord.getSid()));
                srecordList.add(srecord);
            }
        }
        ComResult<List<Srecord>> result = new ComResult<>();
        result.setData(srecordList);
        result.setCode(0);
        return result;
    }

    // 人脸检测（保留兼容旧客户端）
    @RequestMapping(value = "/faceCheckBase64", method = RequestMethod.POST)
    public ComResult<FaceResult> faceCheckBase64(String img) throws Exception {
        String ss = AuthService.faceSearch(img);
        FaceResult faceResult = (ss == null || ss.isEmpty()) ? null : objectMapper.readValue(ss, FaceResult.class);
        ComResult<FaceResult> result = new ComResult<>();
        result.setData(faceResult);
        result.setCode(0);
        return result;
    }

    // 服务端原子人脸签到（服务端校验分数并生成签到时间，防客户端绕过）
    @PostMapping("/faceSign")
    public ComResult<Srecord> faceSign(@RequestParam String img, @RequestParam Integer kid) throws Exception {
        ComResult<Srecord> result = new ComResult<>();
        String raw = AuthService.faceSearch(img);
        if (raw == null || raw.isEmpty()) {
            result.setCode(1);
            result.setMsg("人脸识别服务暂不可用");
            return result;
        }
        FaceResult faceResult = objectMapper.readValue(raw, FaceResult.class);
        if (faceResult == null || faceResult.getResult() == null
                || faceResult.getResult().getUser_list() == null
                || faceResult.getResult().getUser_list().isEmpty()) {
            result.setCode(1);
            result.setMsg("未识别到匹配人脸");
            return result;
        }
        FaceResult.ResultBean.UserListBean top = faceResult.getResult().getUser_list().get(0);
        if (top.getScore() == null || top.getScore() < 70.0) {
            result.setCode(1);
            result.setMsg("人脸匹配度不足");
            return result;
        }
        Integer sid = Integer.valueOf(top.getUser_id());
        Srecord query = new Srecord();
        query.setSid(sid);
        query.setKid(kid);
        if (srecordMapper.getRecord(query) != null) {
            result.setCode(0);
            result.setMsg("请勿重复签到");
            return result;
        }
        Srecord record = new Srecord();
        record.setSid(sid);
        record.setKid(kid);
        record.setTime(LocalDateTime.now().format(SIGN_TIME_FORMAT));
        srecordMapper.insert(record);
        result.setCode(0);
        result.setMsg("签到成功");
        result.setData(record);
        return result;
    }
}
