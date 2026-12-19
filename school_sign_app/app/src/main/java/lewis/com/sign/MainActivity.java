package lewis.com.sign;

import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.databinding.ActivityMainBinding;
import lewis.com.sign.ui.frg.HomeFrg;
import lewis.com.sign.ui.frg.MineFrg;

// 系统主页
public class MainActivity extends BaseActivity<ActivityMainBinding> {

    private Fragment[] fragments;
    private int lastFragment = 0;

    @NonNull
    @Override
    protected ActivityMainBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityMainBinding.inflate(inflater);
    }

    @Override
    public void initView() {
        HomeFrg homeFrg = new HomeFrg();
        MineFrg mineFrg = new MineFrg();
        fragments = new Fragment[]{homeFrg, mineFrg};
        lastFragment = 0;

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.continer, homeFrg)
                .show(homeFrg)
                .commit();

        binding.bnvBottomActivity.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.home) {
                if (lastFragment != 0) {
                    switchFragment(lastFragment, 0);
                    lastFragment = 0;
                }
                return true;
            } else if (id == R.id.mine) {
                if (lastFragment != 1) {
                    switchFragment(lastFragment, 1);
                    lastFragment = 1;
                }
                return true;
            }
            return false;
        });
    }

    @Override
    public void initData() {
    }

    private void switchFragment(int lastIndex, int index) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.hide(fragments[lastIndex]);
        if (!fragments[index].isAdded()) {
            transaction.add(R.id.continer, fragments[index]);
        }
        transaction.show(fragments[index]).commitAllowingStateLoss();
    }
}
