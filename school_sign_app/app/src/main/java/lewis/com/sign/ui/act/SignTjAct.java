package lewis.com.sign.ui.act;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import lewis.com.sign.R;
import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.bean.TjBean;
import lewis.com.sign.databinding.ActListBinding;
import lewis.com.sign.utils.Contance;
import lewis.com.sign.utils.HttpHelper;
import lewis.com.sign.utils.SimpleAdapter;

public class SignTjAct extends BaseActivity<ActListBinding> {

    private final ArrayList<TjBean.DataBean> beanList = new ArrayList<>();
    private SimpleAdapter<TjBean.DataBean> adapter;
    private String kname;

    @NonNull
    @Override
    protected ActListBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActListBinding.inflate(inflater);
    }

    @Override
    public void initView() {
        kname = getIntent().getStringExtra("name");
        binding.header.tvTitle.setText("课程签到统计");
        binding.header.tvRight.setText("图表统计");
        binding.header.ivBack.setVisibility(View.VISIBLE);
        binding.header.ivBack.setOnClickListener(v -> finish());

        binding.recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SimpleAdapter<>(R.layout.item_tj, beanList, (helper, dataBean) -> {
            if (dataBean.stucent != null) {
                helper.setText(R.id.tv_account, "学号：" + dataBean.stucent.account);
                helper.setText(R.id.tv_name, "姓名：" + dataBean.stucent.name + "    班级：" + dataBean.stucent.banji);
                CircleImageView iv = helper.getView(R.id.iv);
                Glide.with(SignTjAct.this).load(dataBean.stucent.pic).into(iv);
            }
            helper.setText(R.id.tv_total, "应到次数：" + dataBean.total);
            helper.setText(R.id.tv_zcnum, "签到次数：" + dataBean.zcnum);
            helper.setText(R.id.tv_cdnum, "迟到次数：" + dataBean.cdnum);
            helper.setText(R.id.tv_wdnum, "未到次数：" + dataBean.wdnum);
        });
        binding.recycler.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(this::getdata);

        binding.header.tvRight.setOnClickListener(view -> {
            Bundle bundle = new Bundle();
            bundle.putSerializable("list", beanList);
            jumpAct(ChartAct.class, bundle);
        });
    }

    @Override
    public void initData() {
        getdata();
    }

    private void updateEmptyState() {
        binding.tvEmpty.setVisibility(beanList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void getdata() {
        if (userbean == null || kname == null) {
            binding.swipeRefresh.setRefreshing(false);
            updateEmptyState();
            return;
        }
        binding.swipeRefresh.setRefreshing(true);
        Map<String, String> params = new HashMap<>();
        params.put("tid", String.valueOf(userbean.id));
        params.put("kname", kname);

        HttpHelper.postForm(Contance.getAllStudentRecordByKnameUrl(), params, new HttpHelper.StringCallback() {
            @Override
            public void onSuccess(@NonNull String response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                binding.swipeRefresh.setRefreshing(false);
                beanList.clear();
                TjBean comResult = new Gson().fromJson(response, TjBean.class);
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
                toast("获取统计数据失败");
                updateEmptyState();
            }
        });
    }
}
