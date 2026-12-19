package lewis.com.sign.ui.act;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lewis.com.sign.R;
import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.bean.KechengList;
import lewis.com.sign.databinding.ActListBinding;
import lewis.com.sign.utils.Contance;
import lewis.com.sign.utils.HttpHelper;
import lewis.com.sign.utils.SimpleAdapter;

public class RecordAct extends BaseActivity<ActListBinding> {

    private final List<KechengList.DataBean> beanList = new ArrayList<>();
    private SimpleAdapter<KechengList.DataBean> adapter;

    @NonNull
    @Override
    protected ActListBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActListBinding.inflate(inflater);
    }

    @Override
    public void initView() {
        binding.header.tvTitle.setText("课程记录");
        binding.header.ivBack.setVisibility(View.VISIBLE);
        binding.header.ivBack.setOnClickListener(v -> finish());

        binding.recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SimpleAdapter<>(R.layout.item_kc, beanList, (helper, dataBean) -> {
            helper.setText(R.id.tv_name, "课程名称：" + dataBean.name);
            helper.setText(R.id.tv_address, "上课地址：" + dataBean.address);
            helper.setText(R.id.tv_time, "上课时间:" + dataBean.time);
            helper.setText(R.id.tv_sign, "签到情况");
            helper.getView(R.id.tv_sign).setOnClickListener(view -> {
                Bundle bundle = new Bundle();
                bundle.putSerializable("bean", dataBean);
                jumpAct(SignRecordAct.class, bundle);
            });
        });
        binding.recycler.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(this::getdata);
    }

    @Override
    public void initData() {
        getdata();
    }

    private void updateEmptyState() {
        binding.tvEmpty.setVisibility(beanList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void getdata() {
        if (userbean == null) {
            binding.swipeRefresh.setRefreshing(false);
            updateEmptyState();
            return;
        }
        binding.swipeRefresh.setRefreshing(true);
        Map<String, String> params = new HashMap<>();
        params.put("tid", String.valueOf(userbean.id));
        HttpHelper.postForm(Contance.getAllKechengByTidUrl(), params, new HttpHelper.StringCallback() {
            @Override
            public void onSuccess(@NonNull String response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                binding.swipeRefresh.setRefreshing(false);
                beanList.clear();
                KechengList comResult = new Gson().fromJson(response, KechengList.class);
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
                toast("获取课程记录失败");
                updateEmptyState();
            }
        });
    }
}
