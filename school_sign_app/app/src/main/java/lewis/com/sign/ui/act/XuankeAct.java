package lewis.com.sign.ui.act;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.bean.ComResult;
import lewis.com.sign.databinding.ActXuankeBinding;
import lewis.com.sign.utils.BasisTimesUtils;
import lewis.com.sign.utils.Contance;
import lewis.com.sign.utils.HttpHelper;
import lewis.com.sign.utils.TypeDialog;

public class XuankeAct extends BaseActivity<ActXuankeBinding> {

    private TypeDialog typeDialog;
    private final List<String> types = new ArrayList<>();

    @NonNull
    @Override
    protected ActXuankeBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActXuankeBinding.inflate(inflater);
    }

    @Override
    public void initView() {
        binding.header.ivBack.setVisibility(View.VISIBLE);
        binding.header.tvTitle.setText("上课选课");

        types.add("计算机科学与技术");
        types.add("高数");
        types.add("大学英语");
        types.add("毛概");
        types.add("软件工程理论");
        types.add("软件理论");

        binding.header.ivBack.setOnClickListener(v -> finish());
        binding.tvName.setOnClickListener(v -> showkcList());
        binding.tvDate.setOnClickListener(v -> showYearMonthDayPicker());
        binding.tvTime.setOnClickListener(v -> showTimerPicker());
        binding.btOk.setOnClickListener(v -> validateAndSubmit());
    }

    @Override
    public void initData() {
    }

    private void showYearMonthDayPicker() {
        Calendar now = Calendar.getInstance();
        BasisTimesUtils.showDatePickerDialog(
                this,
                BasisTimesUtils.THEME_HOLO_DARK,
                "请选择年月日",
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH) + 1,
                now.get(Calendar.DAY_OF_MONTH),
                new BasisTimesUtils.OnDatePickerListener() {
                    @Override
                    public void onConfirm(int year, int month, int dayOfMonth) {
                        binding.tvDate.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month, dayOfMonth));
                    }

                    @Override
                    public void onCancel() {
                    }
                });
    }

    private void showTimerPicker() {
        Calendar now = Calendar.getInstance();
        BasisTimesUtils.showTimerPickerDialog(
                this,
                true,
                "请选择时间",
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                true,
                new BasisTimesUtils.OnTimerPickerListener() {
                    @Override
                    public void onConfirm(int hourOfDay, int minute) {
                        binding.tvTime.setText(String.format(Locale.US, "%02d:%02d", hourOfDay, minute));
                    }

                    @Override
                    public void onCancel() {
                    }
                });
    }

    private void validateAndSubmit() {
        if (TextUtils.isEmpty(binding.tvName.getText().toString())) {
            Toast.makeText(this, "请选择名称", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(binding.etAddress.getText().toString())) {
            Toast.makeText(this, "请输入地址", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(binding.tvDate.getText().toString())) {
            Toast.makeText(this, "请选择日期", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(binding.tvTime.getText().toString())) {
            Toast.makeText(this, "请选择时间", Toast.LENGTH_SHORT).show();
            return;
        }
        add();
    }

    private void add() {
        if (userbean == null) {
            return;
        }
        Map<String, String> params = new HashMap<>();
        params.put("name", binding.tvName.getText().toString());
        params.put("address", binding.etAddress.getText().toString());
        params.put("time", binding.tvDate.getText().toString() + " " + binding.tvTime.getText().toString());
        params.put("tid", String.valueOf(userbean.id));

        HttpHelper.postForm(Contance.getAddKechengUrl(), params, new HttpHelper.StringCallback() {
            @Override
            public void onSuccess(@NonNull String response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                ComResult result = new Gson().fromJson(response, ComResult.class);
                if (result != null) {
                    toast("添加成功");
                    finish();
                }
            }

            @Override
            public void onError(@NonNull Exception e) {
                Log.e(TAG, "add failed", e);
                toast("添加课程失败");
            }
        });
    }

    public void showkcList() {
        if (typeDialog == null) {
            typeDialog = new TypeDialog(this);
            typeDialog.setListener(model -> {
                binding.tvName.setText(model);
                typeDialog.dismiss();
            });
        }
        typeDialog.setContent("选择课程名称", types);
        typeDialog.show();
    }
}
