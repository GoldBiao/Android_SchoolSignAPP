package lewis.com.sign.ui.frg;

import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

import lewis.com.sign.base.BaseFragment;
import lewis.com.sign.bean.Login;
import lewis.com.sign.databinding.FrgMineBinding;
import lewis.com.sign.ui.act.LoginActivity;
import lewis.com.sign.ui.act.SetAct;
import lewis.com.sign.ui.act.UserInfoAct;
import lewis.com.sign.utils.SessionManager;
import lewis.com.sign.utils.Contance;
import lewis.com.sign.utils.HttpHelper;

public class MineFrg extends BaseFragment<FrgMineBinding> {

    @NonNull
    @Override
    protected FrgMineBinding inflateBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FrgMineBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        binding.tvUpPwd.setOnClickListener(v -> {
            if (mActivity != null) {
                startActivity(new Intent(mActivity, UserInfoAct.class));
            }
        });
        binding.tvSet.setOnClickListener(v -> jumpAct(SetAct.class));
        binding.tvExit.setOnClickListener(v -> {
            if (getActivity() != null) {
                SessionManager.clear(getActivity());
            }
            jumpAct(LoginActivity.class);
            if (mActivity != null) {
                mActivity.finish();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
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
                if (!isAdded() || binding == null) {
                    return;
                }
                Login login = new Gson().fromJson(response, Login.class);
                if (login != null && login.data != null) {
                    binding.tvAccount.setText(login.data.name);
                }
            }

            @Override
            public void onError(@NonNull Exception e) {
                Log.e("MineFrg", "getInfo failed", e);
            }
        });
    }
}
