package lewis.com.sign.base;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewbinding.ViewBinding;

import lewis.com.sign.bean.Login;
import lewis.com.sign.utils.ACache;

public abstract class BaseFragment<VB extends ViewBinding> extends Fragment {

    public Activity mActivity;
    protected VB binding;
    protected Login.DataBean userbean;
    protected boolean isCreated;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mActivity = getActivity();
        if (mActivity != null) {
            userbean = (Login.DataBean) ACache.get(mActivity).getAsObject("userbean");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = inflateBinding(inflater, container);
        isCreated = true;
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView();
        initData();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @NonNull
    protected abstract VB inflateBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container);

    protected void initView() {
    }

    public void initData() {
    }

    public void jumpAct(Class<?> cls) {
        if (mActivity != null) {
            startActivity(new Intent(mActivity, cls));
        }
    }

    public void jumpAct(Class<?> cls, Bundle bundle) {
        if (mActivity != null) {
            Intent intent = new Intent(mActivity, cls);
            intent.putExtras(bundle);
            startActivity(intent);
        }
    }

    public void toast(String msg) {
        if (getActivity() != null) {
            Toast.makeText(getActivity(), msg, Toast.LENGTH_SHORT).show();
        }
    }
}
