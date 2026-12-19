package lewis.com.sign.ui.act;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;

import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.bean.ComResult;
import lewis.com.sign.bean.Login;
import lewis.com.sign.databinding.ActUserinfoBinding;
import lewis.com.sign.utils.Contance;
import lewis.com.sign.utils.HttpHelper;

// 个人信息
public class UserInfoAct extends BaseActivity<ActUserinfoBinding> {

    @NonNull
    @Override
    protected ActUserinfoBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActUserinfoBinding.inflate(inflater);
    }

    @Override
    public void initView() {
        binding.header.tvTitle.setText("个人信息");
        binding.header.tvRight.setText("修改");
        binding.header.ivBack.setVisibility(View.VISIBLE);
        binding.header.ivBack.setOnClickListener(v -> finish());

        binding.header.tvRight.setOnClickListener(v -> {
            if (TextUtils.isEmpty(binding.tvName.getText().toString())) {
                toast("请输入姓名");
                return;
            }
            if (TextUtils.isEmpty(binding.tvPwd.getText().toString())) {
                toast("请输入密码");
                return;
            }
            if (TextUtils.isEmpty(binding.tvPhone.getText().toString())) {
                toast("请输入电话号");
                return;
            }
            upInfo();
        });
    }

    @Override
    public void initData() {
        getInfo();
    }

    private void getInfo() {
        if (userbean == null) {
            return;
        }
        Map<String, String> params = new HashMap<>();
        params.put("id", String.valueOf(userbean.id));

        HttpHelper.postForm(Contance.getTeacherInfoUrl(), params, new HttpHelper.StringCallback() {
            @Override
            public void onSuccess(@NonNull String response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Login login = new Gson().fromJson(response, Login.class);
                if (login != null && login.data != null) {
                    Login.DataBean data = login.data;
                    binding.tvAccount.setText(data.account);
                    binding.tvName.setText(data.name);
                    binding.tvPhone.setText(data.phone);
                    binding.tvPwd.setText(data.pwd);
                }
            }

            @Override
            public void onError(@NonNull Exception e) {
                Log.e(TAG, "getInfo failed", e);
                toast("获取个人信息失败");
            }
        });
    }

    private void upInfo() {
        if (userbean == null) {
            return;
        }
        Map<String, String> params = new HashMap<>();
        params.put("id", String.valueOf(userbean.id));
        params.put("account", binding.tvAccount.getText().toString());
        params.put("name", binding.tvName.getText().toString());
        params.put("pwd", binding.tvPwd.getText().toString());
        params.put("phone", binding.tvPhone.getText().toString());

        HttpHelper.postForm(Contance.getUpTeacherUrl(), params, new HttpHelper.StringCallback() {
            @Override
            public void onSuccess(@NonNull String response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                ComResult comResult = new Gson().fromJson(response, ComResult.class);
                if (comResult != null) {
                    toast(comResult.msg);
                    finish();
                }
            }

            @Override
            public void onError(@NonNull Exception e) {
                Log.e(TAG, "upInfo failed", e);
                toast("修改失败");
            }
        });
    }
}
