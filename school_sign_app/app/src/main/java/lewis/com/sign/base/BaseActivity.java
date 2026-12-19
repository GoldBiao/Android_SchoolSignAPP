package lewis.com.sign.base;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewbinding.ViewBinding;

import lewis.com.sign.bean.Login;
import lewis.com.sign.utils.ACache;

public abstract class BaseActivity<VB extends ViewBinding> extends AppCompatActivity {

    protected final String TAG = this.getClass().getSimpleName();
    protected Login.DataBean userbean;
    protected VB binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        userbean = (Login.DataBean) ACache.get(this).getAsObject("userbean");
        binding = inflateBinding(getLayoutInflater());
        setContentView(binding.getRoot());

        if (applySystemBarInsets()) {
            ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
                Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return windowInsets;
            });
        }

        initView();
        initData();
    }

    /**
     * Subclasses such as full-screen splash screens can override this to return false.
     */
    protected boolean applySystemBarInsets() {
        return true;
    }

    @NonNull
    protected abstract VB inflateBinding(@NonNull LayoutInflater inflater);

    public abstract void initView();

    public abstract void initData();

    public void jumpAct(Class<?> cls) {
        startActivity(new Intent(this, cls));
    }

    public void jumpAct(Class<?> cls, Bundle bundle) {
        Intent intent = new Intent(this, cls);
        intent.putExtras(bundle);
        startActivity(intent);
    }

    public void toast(String msg) {
        if (!isFinishing() && !isDestroyed()) {
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        }
    }
}
