package lewis.com.sign.ui.act;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.IntentCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import de.hdodenhof.circleimageview.CircleImageView;
import lewis.com.sign.R;
import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.bean.ComResult;
import lewis.com.sign.bean.KechengList;
import lewis.com.sign.bean.SrecordList;
import lewis.com.sign.databinding.ActListBinding;
import lewis.com.sign.utils.Contance;
import lewis.com.sign.utils.HttpHelper;
import lewis.com.sign.utils.SimpleAdapter;

public class SignRecordAct extends BaseActivity<ActListBinding> {

    private final List<SrecordList.DataBean> beanList = new ArrayList<>();
    private SimpleAdapter<SrecordList.DataBean> adapter;
    private KechengList.DataBean bean;

    @NonNull
    @Override
    protected ActListBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActListBinding.inflate(inflater);
    }

    @Override
    public void initView() {
        bean = IntentCompat.getSerializableExtra(getIntent(), "bean", KechengList.DataBean.class);
        binding.header.tvTitle.setText("签到情况");
        binding.header.ivBack.setVisibility(View.VISIBLE);
        binding.header.ivBack.setOnClickListener(v -> finish());

        binding.recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SimpleAdapter<>(R.layout.item_record, beanList, (helper, dataBean) -> {
            helper.setText(R.id.tv_account, "学号：" + dataBean.account);
            helper.setText(R.id.tv_name, "姓名：" + dataBean.name + "    班级：" + dataBean.banji);
            SrecordList.DataBean.SrecordBean srecord = dataBean.srecord;
            helper.setText(R.id.tv_time, "签到时间:" + (srecord == null ? "无" : srecord.time));
            CircleImageView iv = helper.getView(R.id.iv);
            Glide.with(SignRecordAct.this).load(dataBean.pic).into(iv);

            TextView tvSign = helper.getView(R.id.tv_sign);
            TextView tvStatus = helper.getView(R.id.tv_status);
            if (srecord == null) {
                tvSign.setVisibility(View.VISIBLE);
                tvStatus.setText("未到");
                tvSign.setOnClickListener(view -> showDialog(String.valueOf(dataBean.id)));
            } else {
                tvSign.setVisibility(View.GONE);
                try {
                    long rtime = Long.parseLong(getNumeric(srecord.time));
                    long ktime = Long.parseLong(getNumeric(bean != null ? bean.time : "0"));
                    tvStatus.setText(rtime > ktime ? "迟到" : "正常");
                } catch (NumberFormatException e) {
                    tvStatus.setText("正常");
                }
            }
        });
        binding.recycler.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(this::getdata);
    }

    public String getNumeric(String str) {
        if (str == null) {
            return "0";
        }
        Pattern p = Pattern.compile("[^0-9]");
        Matcher m = p.matcher(str);
        String result = m.replaceAll("").trim();
        return result.isEmpty() ? "0" : result;
    }

    @Override
    public void initData() {
        getdata();
    }

    private void updateEmptyState() {
        binding.tvEmpty.setVisibility(beanList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showDialog(final String sid) {
        new AlertDialog.Builder(this)
                .setTitle("确定补签吗？")
                .setPositiveButton("确定", (dialog, which) -> addRecord(sid))
                .setNegativeButton("取消", null)
                .show();
    }

    private void addRecord(String sid) {
        if (bean == null) {
            return;
        }
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(new Date());
        Map<String, String> params = new HashMap<>();
        params.put("time", now);
        params.put("kid", String.valueOf(bean.id));
        params.put("sid", sid);

        HttpHelper.postForm(Contance.getAddRecordUrl(), params, new HttpHelper.StringCallback() {
            @Override
            public void onSuccess(@NonNull String response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                ComResult result = new Gson().fromJson(response, ComResult.class);
                if (result != null) {
                    toast("补签成功");
                    getdata();
                }
            }

            @Override
            public void onError(@NonNull Exception e) {
                Log.e(TAG, "addRecord failed", e);
                toast("补签失败");
            }
        });
    }

    private void getdata() {
        if (bean == null) {
            binding.swipeRefresh.setRefreshing(false);
            updateEmptyState();
            return;
        }
        binding.swipeRefresh.setRefreshing(true);
        Map<String, String> params = new HashMap<>();
        params.put("kid", String.valueOf(bean.id));

        HttpHelper.postForm(Contance.getAllStudentRecordByKidUrl(), params, new HttpHelper.StringCallback() {
            @Override
            public void onSuccess(@NonNull String response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                binding.swipeRefresh.setRefreshing(false);
                beanList.clear();
                SrecordList comResult = new Gson().fromJson(response, SrecordList.class);
                if (comResult != null && comResult.data != null) {
                    beanList.addAll(comResult.data);
                }
                adapter.notifyDataSetChanged();
                updateEmptyState();
            }

            @Override
            public void onError(@NonNull Exception e) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                binding.swipeRefresh.setRefreshing(false);
                Log.e(TAG, "getdata failed", e);
                toast("获取签到记录失败");
                updateEmptyState();
            }
        });
    }
}
