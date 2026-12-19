package lewis.com.sign.ui.act;

import android.content.Intent;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;

import lewis.com.sign.MainActivity;
import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.bean.Login;
import lewis.com.sign.databinding.ActWelBinding;
import lewis.com.sign.utils.ACache;

// 欢迎页面
public class WelcomAct extends BaseActivity<ActWelBinding> {

    @Override
    protected boolean applySystemBarInsets() {
        return false;
    }

    @NonNull
    @Override
    protected ActWelBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActWelBinding.inflate(inflater);
    }

    @Override
    public void initView() {
        binding.getRoot().postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            Login.DataBean cachedUser = (Login.DataBean) ACache.get(WelcomAct.this).getAsObject("userbean");
            Class<?> target = (cachedUser == null) ? LoginActivity.class : MainActivity.class;
            startActivity(new Intent(WelcomAct.this, target));
            finish();
        }, 1500);
    }

    @Override
    public void initData() {
    }
}
