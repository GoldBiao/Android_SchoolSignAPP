package lewis.com.sign.ui.act;

import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;

import java.util.Locale;

import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.databinding.ActSetBinding;
import lewis.com.sign.utils.GlideCacheUtil;

public class SetAct extends BaseActivity<ActSetBinding> {

    @NonNull
    @Override
    protected ActSetBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActSetBinding.inflate(inflater);
    }

    @Override
    public void initView() {
        binding.header.ivBack.setVisibility(View.VISIBLE);
        binding.header.ivBack.setOnClickListener(v -> finish());
        binding.header.tvTitle.setText("设置");

        binding.tvSet.setOnClickListener(v -> jumpAct(AboutAct.class));
        binding.tvBanben.setText("2.0");
        binding.llBan.setOnClickListener(v -> toast("已经是最新版"));

        String cacheSize = GlideCacheUtil.getInstance().getCacheSize(this);
        binding.tvHc.setText(cacheSize != null ? cacheSize : String.format(Locale.US, "%.1fM", 0.0));
        binding.llHuancun.setOnClickListener(v -> {
            GlideCacheUtil.getInstance().clearImageAllCache(this);
            toast("清除成功");
            binding.tvHc.setText("0M");
        });
    }

    @Override
    public void initData() {
    }
}
