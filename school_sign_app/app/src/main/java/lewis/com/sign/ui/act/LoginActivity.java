package lewis.com.sign.ui.act;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

import lewis.com.sign.MainActivity;
import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.bean.Login;
import lewis.com.sign.databinding.ActLoginBinding;
import lewis.com.sign.utils.SessionManager;
import lewis.com.sign.utils.Contance;
import lewis.com.sign.utils.HttpHelper;

// 登录页面
public class LoginActivity extends BaseActivity<ActLoginBinding> {

    @NonNull
    @Override
    protected ActLoginBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActLoginBinding.inflate(inflater);
    }

    @Override
    public void initView() {
        binding.btLogin.setOnClickListener(v -> submit());
        binding.tvServerConfig.setOnClickListener(v -> showServerConfigDialog());
    }

    @Override
    public void initData() {
    }

    private void showServerConfigDialog() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(Contance.getBaseUrl());
        input.setHint("例如：http://192.168.1.100:8080/sign");

        new AlertDialog.Builder(this)
                .setTitle("服务器地址设置")
                .setMessage("请输入后端服务地址（需以 http:// 或 https:// 开头）")
                .setView(input)
                .setPositiveButton("保存", (dialog, which) -> {
                    String url = input.getText().toString().trim();
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        toast("地址需以 http:// 或 https:// 开头");
                        return;
                    }
                    Contance.setBaseUrl(url);
                    toast("服务器地址已更新");
                })
                .setNeutralButton("恢复默认", (dialog, which) -> {
                    Contance.setBaseUrl(Contance.DEFAULT_BASE_URL);
                    toast("已恢复默认地址");
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void submit() {
        String account = binding.etAccount.getText().toString().trim();
        if (TextUtils.isEmpty(account)) {
            Toast.makeText(this, "请输入用户名", Toast.LENGTH_SHORT).show();
            return;
        }
        String pwd = binding.etPwd.getText().toString().trim();
        if (TextUtils.isEmpty(pwd)) {
            Toast.makeText(this, "请输入密码", Toast.LENGTH_SHORT).show();
            return;
        }
        login(account, pwd);
    }

    private void login(String account, String pwd) {
        Map<String, String> params = new HashMap<>();
        params.put("account", account);
        params.put("pwd", pwd);

        HttpHelper.postForm(Contance.getLoginUrl(), params, new HttpHelper.StringCallback() {
            @Override
            public void onSuccess(@NonNull String response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Login login = new Gson().fromJson(response, Login.class);
                if (login != null && login.data != null) {
                    toast("登录成功");
                    SessionManager.saveUser(LoginActivity.this, login.data);
                    jumpAct(MainActivity.class);
                    finish();
                } else {
                    toast("账号或密码不正确");
                }
            }

            @Override
            public void onError(@NonNull Exception e) {
                Log.e(TAG, "login failed", e);
                toast("连接服务器失败，请检查服务器地址设置");
            }
        });
    }
}
