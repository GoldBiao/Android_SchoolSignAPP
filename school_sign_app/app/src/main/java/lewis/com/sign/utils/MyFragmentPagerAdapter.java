package lewis.com.sign.utils;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import java.util.List;

import lewis.com.sign.base.BaseFragment;

@SuppressWarnings("deprecation")
public class MyFragmentPagerAdapter extends FragmentPagerAdapter {

    private final List<BaseFragment<?>> list;
    private final List<String> titleList;

    public MyFragmentPagerAdapter(@NonNull FragmentManager fm, List<BaseFragment<?>> list, List<String> titleList) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        this.list = list;
        this.titleList = titleList;
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        return list.get(position);
    }

    @Override
    public CharSequence getPageTitle(int position) {
        return titleList.get(position);
    }
}
