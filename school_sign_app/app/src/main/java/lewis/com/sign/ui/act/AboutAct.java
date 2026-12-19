package lewis.com.sign.ui.act;

import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;

import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.databinding.ActAboutBinding;

public class AboutAct extends BaseActivity<ActAboutBinding> {

    @NonNull
    @Override
    protected ActAboutBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActAboutBinding.inflate(inflater);
    }

    @Override
    public void initView() {
        binding.header.ivBack.setVisibility(View.VISIBLE);
        binding.header.ivBack.setOnClickListener(v -> finish());
        binding.header.tvTitle.setText("关于");
    }

    @Override
    public void initData() {
    }
}
