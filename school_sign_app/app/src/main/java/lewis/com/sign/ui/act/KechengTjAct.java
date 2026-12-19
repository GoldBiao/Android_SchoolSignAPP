package lewis.com.sign.ui.act;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import lewis.com.sign.R;
import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.databinding.ActListBinding;
import lewis.com.sign.utils.SimpleAdapter;

public class KechengTjAct extends BaseActivity<ActListBinding> {

    private final List<String> beanList = new ArrayList<>();
    private SimpleAdapter<String> adapter;

    @NonNull
    @Override
    protected ActListBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActListBinding.inflate(inflater);
    }

    @Override
    public void initView() {
        binding.header.tvTitle.setText("课程统计");
        binding.header.ivBack.setVisibility(View.VISIBLE);
        binding.header.ivBack.setOnClickListener(v -> finish());
        binding.swipeRefresh.setEnabled(false);

        binding.recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SimpleAdapter<>(R.layout.item_kecheng, beanList, (helper, dataBean) ->
                helper.setText(R.id.tv_name, dataBean));
        binding.recycler.setAdapter(adapter);
        adapter.setOnItemClickListener((view, position) -> {
            Bundle bundle = new Bundle();
            bundle.putString("name", beanList.get(position));
            jumpAct(SignTjAct.class, bundle);
        });
    }

    @Override
    public void initData() {
        beanList.add("计算机科学与技术");
        beanList.add("高数");
        beanList.add("大学英语");
        beanList.add("毛概");
        beanList.add("软件工程理论");
        beanList.add("软件理论");
        adapter.notifyDataSetChanged();
    }
}
